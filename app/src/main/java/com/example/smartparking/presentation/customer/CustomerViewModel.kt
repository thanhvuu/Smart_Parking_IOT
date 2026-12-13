package com.example.smartparking.presentation.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartparking.core.common.Resource
import com.example.smartparking.core.util.AlertFeedbackHelper
import com.example.smartparking.domain.model.SlotStatus
import com.example.smartparking.domain.usecase.LookupVehicleByCardUseCase
import com.example.smartparking.domain.usecase.ManageSavedCardUseCase
import com.example.smartparking.domain.usecase.ObserveParkingSlotsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val lookupVehicleByCardUseCase: LookupVehicleByCardUseCase,
    private val manageSavedCardUseCase: ManageSavedCardUseCase,
    observeParkingSlotsUseCase: ObserveParkingSlotsUseCase,
    private val alertFeedbackHelper: AlertFeedbackHelper
) : ViewModel() {

    private data class LocalInputState(
        val cardInput: String = "",
        val activeLookupUid: String? = null,
        val isRefreshing: Boolean = false,
        val actionErrorMessage: String? = null
    )

    private val localState = MutableStateFlow(LocalInputState())
    private val _effect = Channel<CustomerEffect>(Channel.BUFFERED)
    val effect: Flow<CustomerEffect> = _effect.receiveAsFlow()

    private var hasAutoLoadedSavedCard = false
    private var lastAlertedWrongSlot: String? = null

    private val savedCardFlow = manageSavedCardUseCase.observeSavedCard()
        .onEach { savedUid ->
            if (!hasAutoLoadedSavedCard && !savedUid.isNullOrBlank()) {
                hasAutoLoadedSavedCard = true
                localState.update { current ->
                    if (current.activeLookupUid == null && current.cardInput.isBlank()) {
                        current.copy(
                            cardInput = savedUid,
                            activeLookupUid = savedUid
                        )
                    } else {
                        current
                    }
                }
            }
        }

    private val lookupResultFlow = localState
        .combine(savedCardFlow) { local, _ -> local.activeLookupUid }
        .distinctUntilChanged()
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) {
                flowOf<Resource<com.example.smartparking.domain.model.ParkingSession?>?>(null)
            } else {
                lookupVehicleByCardUseCase(uid)
            }
        }

    private val slotsFlow = observeParkingSlotsUseCase()

    val uiState: StateFlow<CustomerUiState> = combine(
        localState,
        savedCardFlow,
        lookupResultFlow,
        slotsFlow
    ) { local, savedUid, lookupRes, slotsRes ->
        val isSearching = lookupRes is Resource.Loading
        val hasSearched = !local.activeLookupUid.isNullOrBlank() && lookupRes != null && lookupRes !is Resource.Loading
        val session = (lookupRes as? Resource.Success)?.data

        val monitoredUid = savedUid?.takeIf { it.isNotBlank() } ?: local.activeLookupUid
        val wrongSlotFromSensors = if (monitoredUid != null && slotsRes is Resource.Success) {
            slotsRes.data.firstOrNull { slot ->
                slot.status == SlotStatus.WRONG_PARKING &&
                    slot.currentUid.equals(monitoredUid, ignoreCase = true)
            }?.slotId
        } else {
            null
        }

        val wrongSlotFromSession = if (session != null && session.isParkedInWrongSlot) {
            session.actualSlot
        } else {
            null
        }

        val detectedWrongSlot = wrongSlotFromSensors ?: wrongSlotFromSession
        if (detectedWrongSlot != null && detectedWrongSlot != lastAlertedWrongSlot) {
            lastAlertedWrongSlot = detectedWrongSlot
            alertFeedbackHelper.triggerWrongParkingAlert()
            _effect.trySend(CustomerEffect.WrongParkingWarning(detectedWrongSlot))
        } else if (detectedWrongSlot == null) {
            lastAlertedWrongSlot = null
        }

        val streamError = (lookupRes as? Resource.Error)?.message

        CustomerUiState(
            cardInput = local.cardInput,
            activeLookupUid = local.activeLookupUid,
            savedCardUid = savedUid,
            isSearching = isSearching,
            isRefreshing = local.isRefreshing,
            hasSearched = hasSearched,
            vehicleSession = session,
            savedCardWrongParkingSlot = detectedWrongSlot,
            errorMessage = local.actionErrorMessage ?: streamError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CustomerUiState()
    )

    fun onIntent(intent: CustomerIntent) {
        when (intent) {
            is CustomerIntent.CardInputChanged -> {
                localState.update {
                    it.copy(cardInput = intent.value, actionErrorMessage = null)
                }
            }

            CustomerIntent.SubmitLookup -> {
                val trimmed = localState.value.cardInput.trim()
                if (trimmed.isEmpty()) {
                    localState.update {
                        it.copy(actionErrorMessage = "Vui lòng nhập mã số thẻ trước khi tra cứu")
                    }
                    return
                }
                localState.update {
                    it.copy(
                        cardInput = trimmed,
                        activeLookupUid = trimmed,
                        actionErrorMessage = null
                    )
                }
            }

            CustomerIntent.LookupSavedCard -> {
                val savedUid = uiState.value.savedCardUid ?: return
                localState.update {
                    it.copy(
                        cardInput = savedUid,
                        activeLookupUid = savedUid,
                        actionErrorMessage = null
                    )
                }
            }

            CustomerIntent.SaveCurrentCard -> {
                val candidate = localState.value.cardInput.trim()
                viewModelScope.launch {
                    when (val result = manageSavedCardUseCase.saveCard(candidate)) {
                        is Resource.Success -> {
                            localState.update {
                                it.copy(
                                    cardInput = candidate,
                                    activeLookupUid = candidate,
                                    actionErrorMessage = null
                                )
                            }
                            _effect.send(CustomerEffect.ShowSnackbar("Đã lưu thẻ #$candidate làm thẻ cá nhân"))
                        }

                        is Resource.Error -> {
                            localState.update { it.copy(actionErrorMessage = result.message) }
                        }

                        Resource.Loading -> Unit
                    }
                }
            }

            CustomerIntent.ClearSavedCard -> {
                viewModelScope.launch {
                    when (val result = manageSavedCardUseCase.clearCard()) {
                        is Resource.Success -> {
                            _effect.send(CustomerEffect.ShowSnackbar("Đã xóa thẻ cá nhân đã lưu"))
                        }

                        is Resource.Error -> {
                            localState.update { it.copy(actionErrorMessage = result.message) }
                        }

                        Resource.Loading -> Unit
                    }
                }
            }

            CustomerIntent.Refresh -> {
                viewModelScope.launch {
                    localState.update { it.copy(isRefreshing = true, actionErrorMessage = null) }
                    kotlinx.coroutines.delay(500L)
                    localState.update { it.copy(isRefreshing = false) }
                }
            }

            CustomerIntent.DismissError -> {
                localState.update { it.copy(actionErrorMessage = null) }
            }
        }
    }
}
