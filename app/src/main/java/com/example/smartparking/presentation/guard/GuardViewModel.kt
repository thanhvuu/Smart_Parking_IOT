package com.example.smartparking.presentation.guard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartparking.core.common.Resource
import com.example.smartparking.core.util.AlertFeedbackHelper
import com.example.smartparking.domain.model.GateDecision
import com.example.smartparking.domain.model.SlotStatus
import com.example.smartparking.domain.usecase.ObserveParkingSlotsUseCase
import com.example.smartparking.domain.usecase.ObservePendingExitUseCase
import com.example.smartparking.domain.usecase.ProcessGateDecisionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GuardViewModel @Inject constructor(
    observeParkingSlotsUseCase: ObserveParkingSlotsUseCase,
    observePendingExitUseCase: ObservePendingExitUseCase,
    private val processGateDecisionUseCase: ProcessGateDecisionUseCase,
    private val alertFeedbackHelper: AlertFeedbackHelper
) : ViewModel() {

    private data class LocalUiState(
        val isFineCollected: Boolean = false,
        val isProcessingDecision: Boolean = false,
        val isRefreshing: Boolean = false,
        val actionErrorMessage: String? = null
    )

    private val localState = MutableStateFlow(LocalUiState())
    private val _effect = Channel<GuardEffect>(Channel.BUFFERED)
    val effect: Flow<GuardEffect> = _effect.receiveAsFlow()

    private var previousWrongSlotIds: Set<String> = emptySet()
    private var previousPendingUid: String? = null

    private val slotsFlow = observeParkingSlotsUseCase()
        .onEach { resource ->
            if (resource is Resource.Success) {
                val currentWrongIds = resource.data
                    .filter { it.status == SlotStatus.WRONG_PARKING }
                    .map { it.slotId }
                    .toSet()

                val newlyTriggered = currentWrongIds - previousWrongSlotIds
                previousWrongSlotIds = currentWrongIds

                if (newlyTriggered.isNotEmpty()) {
                    alertFeedbackHelper.triggerWrongParkingAlert()
                    _effect.send(GuardEffect.WrongParkingAlert(newlyTriggered.sorted()))
                }
            }
        }

    private val pendingExitFlow = observePendingExitUseCase()
        .onEach { resource ->
            if (resource is Resource.Success) {
                val nextUid = resource.data?.uid
                if (nextUid != previousPendingUid) {
                    previousPendingUid = nextUid
                    localState.update { it.copy(isFineCollected = false) }
                }
            }
        }

    val uiState: StateFlow<GuardUiState> = combine(
        slotsFlow,
        pendingExitFlow,
        localState
    ) { slotsRes, pendingRes, local ->
        val slots = when (slotsRes) {
            is Resource.Success -> slotsRes.data
            else -> GuardUiState().slots
        }

        val pendingSession = when (pendingRes) {
            is Resource.Success -> pendingRes.data
            else -> null
        }

        val streamError = (slotsRes as? Resource.Error)?.message
            ?: (pendingRes as? Resource.Error)?.message

        GuardUiState(
            slots = slots,
            isSlotsLoading = slotsRes is Resource.Loading,
            pendingExitSession = pendingSession,
            isPendingExitLoading = pendingRes is Resource.Loading,
            isFineCollected = local.isFineCollected,
            isProcessingDecision = local.isProcessingDecision,
            isRefreshing = local.isRefreshing,
            errorMessage = local.actionErrorMessage ?: streamError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = GuardUiState()
    )

    fun onIntent(intent: GuardIntent) {
        when (intent) {
            is GuardIntent.ToggleFineCollected -> {
                localState.update { it.copy(isFineCollected = intent.collected) }
            }

            GuardIntent.ApproveOpenGate -> {
                submitGateDecision(GateDecision.APPROVE_OPEN)
            }

            GuardIntent.RejectKeepClosed -> {
                submitGateDecision(GateDecision.REJECT_KEEP_CLOSED)
            }

            GuardIntent.Refresh -> {
                viewModelScope.launch {
                    localState.update { it.copy(isRefreshing = true, actionErrorMessage = null) }
                    kotlinx.coroutines.delay(500L)
                    localState.update { it.copy(isRefreshing = false) }
                }
            }

            GuardIntent.DismissError -> {
                localState.update { it.copy(actionErrorMessage = null) }
            }
        }
    }

    private fun submitGateDecision(decision: GateDecision) {
        val currentState = uiState.value
        val session = currentState.pendingExitSession ?: return
        if (currentState.isProcessingDecision) return

        viewModelScope.launch {
            localState.update {
                it.copy(isProcessingDecision = true, actionErrorMessage = null)
            }

            val result = processGateDecisionUseCase(
                uid = session.uid,
                decision = decision,
                isFineCollected = currentState.isFineCollected
            )

            when (result) {
                is Resource.Success -> {
                    localState.update {
                        it.copy(
                            isProcessingDecision = false,
                            isFineCollected = false
                        )
                    }
                    val feedback = when (decision) {
                        GateDecision.APPROVE_OPEN -> if (session.hasViolations && currentState.isFineCollected) {
                            "Đã thu phạt, xóa vi phạm & mở cổng cho thẻ ${session.uid}"
                        } else if (session.hasViolations) {
                            "Đã mở cổng cho thẻ ${session.uid} (bảo lưu ${session.violations} lần phạt)"
                        } else {
                            "Đã xác nhận khớp & mở cổng cho thẻ ${session.uid}"
                        }

                        GateDecision.REJECT_KEEP_CLOSED ->
                            "Đã giữ cổng đóng cho thẻ ${session.uid} — Vui lòng kiểm tra trực tiếp"
                    }
                    _effect.send(GuardEffect.ShowSnackbar(feedback))
                }

                is Resource.Error -> {
                    localState.update {
                        it.copy(
                            isProcessingDecision = false,
                            actionErrorMessage = result.message
                        )
                    }
                }

                Resource.Loading -> Unit
            }
        }
    }
}
