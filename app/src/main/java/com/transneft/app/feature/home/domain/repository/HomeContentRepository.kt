package com.transneft.app.feature.home.domain.repository

import com.transneft.app.core.common.AppResult
import com.transneft.app.feature.home.domain.model.AppealItem
import com.transneft.app.feature.home.domain.model.AppealType
import com.transneft.app.feature.home.domain.model.ActivityKnowledgeItem
import com.transneft.app.feature.home.domain.model.EventBookingConfirmation
import com.transneft.app.feature.home.domain.model.EventBookingOptions
import com.transneft.app.feature.home.domain.model.HomeEvent
import com.transneft.app.feature.home.domain.model.HomeNews
import com.transneft.app.feature.home.domain.model.HomeNewsDetails
import com.transneft.app.feature.home.domain.model.PersonalData
import com.transneft.app.feature.home.domain.model.PreferenceCategory
import com.transneft.app.feature.home.domain.model.PreferenceItem

interface HomeContentRepository {
    suspend fun getPersonalData(): AppResult<PersonalData>

    suspend fun getAppealTypes(): AppResult<List<AppealType>>

    suspend fun getAppeals(): AppResult<List<AppealItem>>

    suspend fun createAppeal(
        subject: String,
        type: String,
        message: String,
        isAnonymous: Boolean,
    ): AppResult<AppealItem>

    suspend fun getNews(isAuthorized: Boolean): AppResult<List<HomeNews>>

    suspend fun getNewsDetails(newsId: String): AppResult<HomeNewsDetails>

    suspend fun getKnowledgeBase(): AppResult<List<ActivityKnowledgeItem>>

    suspend fun getActivityItems(): AppResult<List<ActivityKnowledgeItem>>

    suspend fun getActivityDetails(activityId: String): AppResult<ActivityKnowledgeItem>

    suspend fun getEvents(): AppResult<List<HomeEvent>>

    suspend fun getEventBookingOptions(eventId: String): AppResult<EventBookingOptions>

    suspend fun createEventBooking(
        eventId: String,
        bookingType: String,
        seatKeys: List<String>,
    ): AppResult<EventBookingConfirmation>

    suspend fun reserveEventSeat(
        eventId: String,
        seatKey: String,
        release: Boolean,
    ): AppResult<EventBookingOptions>

    suspend fun cancelEventBooking(bookingId: String): AppResult<Unit>

    suspend fun getMyEventBookings(): AppResult<List<EventBookingConfirmation>>

    suspend fun getPreferenceCategories(): AppResult<List<PreferenceCategory>>

    suspend fun getPreferences(): AppResult<List<PreferenceItem>>
}
