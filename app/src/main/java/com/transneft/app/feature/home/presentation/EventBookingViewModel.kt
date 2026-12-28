package com.transneft.app.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.transneft.app.core.common.AppResult
import com.transneft.app.feature.home.domain.model.EventBookingOptions
import com.transneft.app.feature.home.domain.usecase.CancelEventBookingUseCase
import com.transneft.app.feature.home.domain.usecase.CreateEventBookingUseCase
import com.transneft.app.feature.home.domain.usecase.GetEventBookingOptionsUseCase
import com.transneft.app.feature.home.domain.usecase.ReserveEventSeatUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class EventBookingViewModel @Inject constructor(
    private val getEventBookingOptionsUseCase: GetEventBookingOptionsUseCase,
    private val createEventBookingUseCase: CreateEventBookingUseCase,
    private val cancelEventBookingUseCase: CancelEventBookingUseCase,
    private val reserveEventSeatUseCase: ReserveEventSeatUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventBookingUiState())
    val uiState: StateFlow<EventBookingUiState> = _uiState.asStateFlow()

    fun prepare(eventId: String) {
        _uiState.update { state ->
            if (state.eventId == eventId) {
                state
            } else {
                EventBookingUiState(eventId = eventId)
            }
        }
    }

    fun openBooking(eventId: String) {
        prepare(eventId)
        val currentOptions = _uiState.value.bookingOptions
        if (currentOptions != null) {
            if (currentOptions.activeBooking != null) {
                _uiState.update {
                    it.copy(
                        stage = EventBookingStage.Ticket,
                        bookingConfirmation = currentOptions.activeBooking,
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update { it.copy(stage = EventBookingStage.Booking, errorMessage = null) }
            }
            return
        }

        _uiState.update { it.copy(stage = EventBookingStage.Booking, errorMessage = null) }
        loadBookingOptions(eventId)
    }

    fun retryLoading() {
        val eventId = _uiState.value.eventId ?: return
        loadBookingOptions(eventId)
    }

    fun backToOverview() {
        _uiState.update {
            it.copy(
                stage = EventBookingStage.Overview,
                errorMessage = null,
                bookingConfirmation = null,
                selectedSeatKeys = emptyList()
            )
        }
    }

    fun selectBookingOption(optionKey: String) {
        val currentState = _uiState.value
        val bookingOptions = currentState.bookingOptions ?: return
        val limit = bookingOptions.bookingOptions
            .firstOrNull { it.key == optionKey }
            ?.seatCount
            ?: return

        _uiState.update {
            it.copy(
                selectedBookingOptionKey = optionKey,
                selectedSeatKeys = it.selectedSeatKeys.take(limit),
                errorMessage = null
            )
        }
    }

    fun toggleSeat(seatKey: String) {
        val state = _uiState.value
        val eventId = state.eventId ?: return
        val bookingOptions = state.bookingOptions ?: return
        val selectedOption = bookingOptions.bookingOptions
            .firstOrNull { it.key == state.selectedBookingOptionKey }
            ?: return
        val cell = bookingOptions.seatMap?.cells?.firstOrNull { it.seatKey == seatKey } ?: return
        if (!cell.isSelectable) return

        viewModelScope.launch {
            val current = _uiState.value.selectedSeatKeys.toMutableList()
            val releaseKeys = mutableListOf<String>()
            val shouldRelease = current.contains(seatKey)
            if (shouldRelease) {
                current.remove(seatKey)
                releaseKeys.add(seatKey)
            } else {
                if (current.size >= selectedOption.seatCount) {
                    releaseKeys.add(current.removeFirst())
                }
                current.add(seatKey)
            }

            var latestOptions: EventBookingOptions? = null
            for (releaseKey in releaseKeys) {
                when (val result = reserveEventSeatUseCase(eventId, releaseKey, release = true)) {
                    is AppResult.Success -> latestOptions = result.data
                    is AppResult.Error -> {
                        refreshSeatsAfterReservationError(eventId, result.message)
                        return@launch
                    }
                }
            }

            if (!shouldRelease) {
                when (val result = reserveEventSeatUseCase(eventId, seatKey, release = false)) {
                    is AppResult.Success -> latestOptions = result.data
                    is AppResult.Error -> {
                        refreshSeatsAfterReservationError(eventId, result.message)
                        return@launch
                    }
                }
            }

            _uiState.update {
                it.copy(
                    bookingOptions = latestOptions ?: it.bookingOptions,
                    selectedSeatKeys = current,
                    errorMessage = null
                )
            }
        }
    }

    fun submitBooking() {
        val state = _uiState.value
        val eventId = state.eventId ?: return
        val bookingOptions = state.bookingOptions ?: return
        val selectedOption = bookingOptions.bookingOptions
            .firstOrNull { it.key == state.selectedBookingOptionKey }

        if (selectedOption == null) {
            _uiState.update { it.copy(errorMessage = "Выберите тип брони.") }
            return
        }

        val seatMap = bookingOptions.seatMap
        if (seatMap != null && state.selectedSeatKeys.size != selectedOption.seatCount) {
            _uiState.update {
                it.copy(
                    errorMessage = "Нужно выбрать мест: ${selectedOption.seatCount}."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (
                val result = createEventBookingUseCase(
                    eventId = eventId,
                    bookingType = selectedOption.key,
                    seatKeys = state.selectedSeatKeys
                )
            ) {
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }

                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            stage = EventBookingStage.Ticket,
                            bookingConfirmation = result.data,
                            errorMessage = null
                        )
                    }
                }
            }
        }
    }

    fun cancelBooking() {
        val bookingId = _uiState.value.bookingConfirmation?.booking?.id?.toString() ?: return
        val eventId = _uiState.value.eventId ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, errorMessage = null) }
            when (val result = cancelEventBookingUseCase(bookingId)) {
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCancelling = false,
                            errorMessage = result.message
                        )
                    }
                }

                is AppResult.Success -> {
                    _uiState.value = EventBookingUiState(
                        eventId = eventId,
                        stage = EventBookingStage.Booking
                    )
                    loadBookingOptions(eventId)
                }
            }
        }
    }

    private fun loadBookingOptions(eventId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }
            when (val result = getEventBookingOptionsUseCase(eventId)) {
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }

                is AppResult.Success -> {
                    _uiState.update {
                        it.copyWithLoadedBookingOptions(result.data)
                    }
                }
            }
        }
    }

    private fun refreshSeatsAfterReservationError(eventId: String, message: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = message, selectedSeatKeys = emptyList()) }
            loadBookingOptions(eventId)
        }
    }
}

private fun EventBookingUiState.copyWithLoadedBookingOptions(
    bookingOptions: EventBookingOptions,
): EventBookingUiState {
    val selectedOption = bookingOptions.bookingOptions.firstOrNull()
    val seatLimit = selectedOption?.seatCount ?: 0

    return copy(
        isLoading = false,
        isCancelling = false,
        errorMessage = null,
        stage = if (bookingOptions.activeBooking != null) EventBookingStage.Ticket else stage,
        bookingOptions = bookingOptions,
        selectedBookingOptionKey = selectedOption?.key,
        selectedSeatKeys = selectedSeatKeys.take(seatLimit),
        bookingConfirmation = bookingOptions.activeBooking,
    )
}
