package com.transneft.app.feature.home.presentation

import com.transneft.app.feature.home.domain.model.EventBookingConfirmation
import com.transneft.app.feature.home.domain.model.EventBookingOptions

data class EventBookingUiState(
    val eventId: String? = null,
    val stage: EventBookingStage = EventBookingStage.Overview,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isCancelling: Boolean = false,
    val errorMessage: String? = null,
    val bookingOptions: EventBookingOptions? = null,
    val selectedBookingOptionKey: String? = null,
    val selectedSeatKeys: List<String> = emptyList(),
    val bookingConfirmation: EventBookingConfirmation? = null,
)

enum class EventBookingStage {
    Overview,
    Booking,
    Ticket,
}
