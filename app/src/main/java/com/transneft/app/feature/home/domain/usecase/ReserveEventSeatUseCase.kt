package com.transneft.app.feature.home.domain.usecase

import com.transneft.app.feature.home.domain.repository.HomeContentRepository
import javax.inject.Inject

class ReserveEventSeatUseCase @Inject constructor(
    private val repository: HomeContentRepository,
) {
    suspend operator fun invoke(
        eventId: String,
        seatKey: String,
        release: Boolean = false,
    ) = repository.reserveEventSeat(
        eventId = eventId,
        seatKey = seatKey,
        release = release,
    )
}
