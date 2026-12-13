package com.example.smartparking.presentation.customer

import com.example.smartparking.domain.model.ParkingSession

data class CustomerUiState(
    val cardInput: String = "",
    val activeLookupUid: String? = null,
    val savedCardUid: String? = null,
    val isSearching: Boolean = false,
    val isRefreshing: Boolean = false,
    val hasSearched: Boolean = false,
    val vehicleSession: ParkingSession? = null,
    val savedCardWrongParkingSlot: String? = null,
    val errorMessage: String? = null
)

sealed interface CustomerIntent {
    data class CardInputChanged(val value: String) : CustomerIntent
    data object SubmitLookup : CustomerIntent
    data object LookupSavedCard : CustomerIntent
    data object SaveCurrentCard : CustomerIntent
    data object ClearSavedCard : CustomerIntent
    data object Refresh : CustomerIntent
    data object DismissError : CustomerIntent
}

sealed interface CustomerEffect {
    data class ShowSnackbar(val message: String) : CustomerEffect
    data class WrongParkingWarning(val slotId: String) : CustomerEffect
}
