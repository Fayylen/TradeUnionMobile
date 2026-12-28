package com.transneft.app.feature.home.domain.usecase

import com.transneft.app.feature.home.domain.repository.HomeContentRepository
import javax.inject.Inject

class CreateEventBookingUseCase @Inject constructor(
    private val repository: HomeContentRepository,
) {
    suspend operator fun invoke(
        eventId: String,
        bookingType: String,
        seatKeys: List<String>,
    ) = repository.createEventBooking(
        eventId = eventId,
        bookingType = bookingType,
        seatKeys = seatKeys
    )
}
