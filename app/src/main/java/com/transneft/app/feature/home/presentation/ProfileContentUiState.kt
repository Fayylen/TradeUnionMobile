package com.transneft.app.feature.home.presentation

import androidx.compose.ui.graphics.Color
import com.transneft.app.feature.home.domain.model.ActivityKnowledgeBlock
import com.transneft.app.feature.home.domain.model.EventBookingConfirmation

data class ProfileContentUiState(
    val hasAttemptedInitialLoad: Boolean = false,
    val isLoading: Boolean = false,
    val newsErrorMessage: String? = null,
    val personalDataErrorMessage: String? = null,
    val eventsErrorMessage: String? = null,
    val preferencesErrorMessage: String? = null,
    val knowledgeBaseErrorMessage: String? = null,
    val activityErrorMessage: String? = null,
    val appealsErrorMessage: String? = null,
    val isSubmittingAppeal: Boolean = false,
    val appealSubmissionMessage: String? = null,
    val news: List<NewsUi> = emptyList(),
    val personalData: PersonalDataUi = PersonalDataUi(),
    val events: List<EventUi> = emptyList(),
    val preferenceCategories: List<String> = emptyList(),
    val preferences: List<PreferenceCardUi> = emptyList(),
    val knowledgeItems: List<KnowledgeCardUi> = emptyList(),
    val activityItems: List<KnowledgeCardUi> = emptyList(),
    val appealTypes: List<AppealTypeUi> = emptyList(),
    val appeals: List<AppealHistoryUi> = emptyList(),
    val myEventBookings: List<EventBookingConfirmation> = emptyList(),
)

data class KnowledgeCardUi(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: String?,
    val parentId: String?,
    val blocks: List<ActivityKnowledgeBlock> = emptyList(),
)

data class NewsUi(
    val id: String,
    val title: String,
    val date: String,
    val summary: String,
    val imageUrl: String?,
    val colors: List<Color> = listOf(Color(0xFFFFF4F6), Color(0xFFEAF4FF)),
)

data class PersonalDataUi(
    val fullName: String = "",
    val login: String = "",
    val email: String = "",
    val branch: String = "",
    val employeeNumber: String = "",
    val unionJoinDate: String = "",
    val avatarUrl: String? = null,
)

data class AppealTypeUi(
    val key: String,
    val label: String,
)

data class AppealHistoryUi(
    val id: String,
    val date: String,
    val title: String,
    val description: String,
    val typeLabel: String,
    val answer: String?,
    val isPending: Boolean,
)

data class PreferenceCardUi(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val linkUrl: String?,
    val createdAt: String?,
    val imageUrl: String?,
    val imageUrls: List<String> = emptyList(),
    val startColor: Color,
    val endColor: Color,
)

data class EventUi(
    val id: String,
    val title: String,
    val type: String,
    val date: String,
    val dateRange: String,
    val location: String,
    val city: String?,
    val venueName: String?,
    val venueAddress: String?,
    val meetingPoint: String?,
    val description: String,
    val ticketPrice: Double?,
    val capacityLabel: String?,
    val bookingType: String?,
    val hallId: Long?,
    val bookingMode: String?,
    val actionLabel: String,
    val registrationStatus: String?,
    val registrationStatusLabel: String,
    val publicBookingStartsAtLabel: String?,
    val isFeatured: Boolean,
    val imageUrls: List<String> = emptyList(),
    val colors: List<Color> = listOf(Color(0xFFFFF4F6), Color(0xFFEAF4FF)),
)
