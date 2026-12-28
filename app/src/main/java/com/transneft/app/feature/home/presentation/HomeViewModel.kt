package com.transneft.app.feature.home.presentation

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.transneft.app.core.common.AppResult
import com.transneft.app.core.notifications.AppNotificationScheduler
import com.transneft.app.feature.auth.domain.repository.AuthRepository
import com.transneft.app.feature.home.domain.model.AppealItem
import com.transneft.app.feature.home.domain.model.AppealType
import com.transneft.app.feature.home.domain.model.ActivityKnowledgeItem
import com.transneft.app.feature.home.domain.model.HomeEvent
import com.transneft.app.feature.home.domain.model.HomeNews
import com.transneft.app.feature.home.domain.model.PersonalData
import com.transneft.app.feature.home.domain.model.PreferenceCategory
import com.transneft.app.feature.home.domain.model.PreferenceItem
import com.transneft.app.feature.home.domain.usecase.CreateAppealUseCase
import com.transneft.app.feature.home.domain.usecase.GetActivityItemsUseCase
import com.transneft.app.feature.home.domain.usecase.GetAppealTypesUseCase
import com.transneft.app.feature.home.domain.usecase.GetAppealsUseCase
import com.transneft.app.feature.home.domain.usecase.GetEventsUseCase
import com.transneft.app.feature.home.domain.usecase.GetKnowledgeBaseUseCase
import com.transneft.app.feature.home.domain.usecase.GetMyEventBookingsUseCase
import com.transneft.app.feature.home.domain.usecase.GetNewsUseCase
import com.transneft.app.feature.home.domain.usecase.GetPersonalDataUseCase
import com.transneft.app.feature.home.domain.usecase.GetPreferenceCategoriesUseCase
import com.transneft.app.feature.home.domain.usecase.GetPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

@HiltViewModel
class HomeViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val getPersonalDataUseCase: GetPersonalDataUseCase,
    private val getAppealTypesUseCase: GetAppealTypesUseCase,
    private val getAppealsUseCase: GetAppealsUseCase,
    private val createAppealUseCase: CreateAppealUseCase,
    private val getActivityItemsUseCase: GetActivityItemsUseCase,
    private val getNewsUseCase: GetNewsUseCase,
    private val getEventsUseCase: GetEventsUseCase,
    private val getKnowledgeBaseUseCase: GetKnowledgeBaseUseCase,
    private val getMyEventBookingsUseCase: GetMyEventBookingsUseCase,
    private val getPreferenceCategoriesUseCase: GetPreferenceCategoriesUseCase,
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val notificationScheduler: AppNotificationScheduler,
) : ViewModel() {

    private var isAuthorizedUser: Boolean = false
    private val _uiState = MutableStateFlow(ProfileContentUiState())
    val uiState: StateFlow<ProfileContentUiState> = _uiState.asStateFlow()

    init {
        authRepository.observeAuthorizationState()
            .onEach { isAuthorized ->
                isAuthorizedUser = isAuthorized
                refresh()
            }
            .launchIn(viewModelScope)
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    newsErrorMessage = null,
                    personalDataErrorMessage = null,
                    eventsErrorMessage = null,
                    preferencesErrorMessage = null,
                    knowledgeBaseErrorMessage = null,
                    activityErrorMessage = null,
                    appealsErrorMessage = null,
                )
            }

            val previousState = _uiState.value

            val personalResult = loadWithRetry("Не удалось загрузить личные данные") {
                getPersonalDataUseCase()
            }.takeIf { isAuthorizedUser }
            val appealTypesResult = loadWithRetry("Не удалось загрузить типы обращений") {
                getAppealTypesUseCase()
            }.takeIf { isAuthorizedUser }
            val appealsResult = loadWithRetry("Не удалось загрузить обращения") {
                getAppealsUseCase()
            }.takeIf { isAuthorizedUser }
            val newsResult = loadWithRetry("Не удалось загрузить новости") {
                getNewsUseCase(isAuthorizedUser)
            }
            val eventsResult = loadWithRetry("Не удалось загрузить мероприятия") {
                getEventsUseCase()
            }.takeIf { isAuthorizedUser }
            val myEventBookingsResult = loadWithRetry("Не удалось загрузить ваши мероприятия") {
                getMyEventBookingsUseCase()
            }.takeIf { isAuthorizedUser }
            val categoriesResult = loadWithRetry("Не удалось загрузить категории преференций") {
                getPreferenceCategoriesUseCase()
            }.takeIf { isAuthorizedUser }
            val preferencesResult = loadWithRetry("Не удалось загрузить преференции") {
                getPreferencesUseCase()
            }.takeIf { isAuthorizedUser }
            val knowledgeBaseResult = loadWithRetry("Не удалось загрузить базу знаний") {
                getKnowledgeBaseUseCase()
            }
            val activityResult = loadWithRetry("Не удалось загрузить направления деятельности") {
                getActivityItemsUseCase()
            }
            (eventsResult as? AppResult.Success)?.data?.let(notificationScheduler::scheduleEventReminders)
            (appealsResult as? AppResult.Success)?.data?.let(notificationScheduler::notifyNewAppealResponses)

            _uiState.value = ProfileContentUiState(
                hasAttemptedInitialLoad = true,
                isLoading = false,
                newsErrorMessage = (newsResult as? AppResult.Error)?.message,
                personalDataErrorMessage = (personalResult as? AppResult.Error)?.message,
                eventsErrorMessage = (eventsResult as? AppResult.Error)?.message,
                appealsErrorMessage = listOfNotNull(
                    (appealTypesResult as? AppResult.Error)?.message,
                    (appealsResult as? AppResult.Error)?.message,
                ).firstOrNull(),
                preferencesErrorMessage = listOfNotNull(
                    (categoriesResult as? AppResult.Error)?.message,
                    (preferencesResult as? AppResult.Error)?.message,
                ).firstOrNull(),
                knowledgeBaseErrorMessage = (knowledgeBaseResult as? AppResult.Error)?.message,
                activityErrorMessage = (activityResult as? AppResult.Error)?.message,
                news = (newsResult as? AppResult.Success)?.data?.mapIndexed { index, item ->
                    item.toUi(index)
                } ?: previousState.news,
                personalData = if (isAuthorizedUser) {
                    (personalResult as? AppResult.Success)?.data?.toUi() ?: previousState.personalData
                } else {
                    PersonalDataUi()
                },
                events = if (isAuthorizedUser) {
                    (eventsResult as? AppResult.Success)?.data?.mapIndexed { index, item ->
                        item.toUi(index)
                    } ?: previousState.events
                } else {
                    emptyList()
                },
                preferenceCategories = if (isAuthorizedUser) {
                    (categoriesResult as? AppResult.Success)?.data
                        ?.let(::buildPreferenceCategoryLabels)
                        ?: previousState.preferenceCategories
                } else {
                    emptyList()
                },
                preferences = if (isAuthorizedUser) {
                    (preferencesResult as? AppResult.Success)?.data?.mapIndexed { index, item ->
                        item.toUi(index)
                    } ?: previousState.preferences
                } else {
                    emptyList()
                },
                knowledgeItems = (knowledgeBaseResult as? AppResult.Success)?.data?.map { it.toUi() }
                    ?: previousState.knowledgeItems,
                activityItems = (activityResult as? AppResult.Success)?.data?.map { it.toUi() }
                    ?: previousState.activityItems,
                appealTypes = if (isAuthorizedUser) {
                    (appealTypesResult as? AppResult.Success)?.data?.map { it.toUi() }
                        ?: previousState.appealTypes
                } else {
                    emptyList()
                },
                appeals = if (isAuthorizedUser) {
                    (appealsResult as? AppResult.Success)?.data?.map { it.toUi() }
                        ?: previousState.appeals
                } else {
                    emptyList()
                },
                myEventBookings = if (isAuthorizedUser) {
                    (myEventBookingsResult as? AppResult.Success)?.data ?: previousState.myEventBookings
                } else {
                    emptyList()
                },
            )
        }
    }

    fun submitAppeal(
        subject: String,
        type: String,
        message: String,
        isAnonymous: Boolean,
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmittingAppeal = true,
                    appealSubmissionMessage = null,
                    appealsErrorMessage = null,
                )
            }

            when (
                val result = createAppealUseCase(
                    subject = subject,
                    type = type,
                    message = message,
                    isAnonymous = isAnonymous,
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingAppeal = false,
                            appealSubmissionMessage = "Обращение отправлено",
                            appeals = listOf(result.data.toUi()) + it.appeals,
                        )
                    }
                }

                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingAppeal = false,
                            appealsErrorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun clearAppealSubmissionMessage() {
        _uiState.update { it.copy(appealSubmissionMessage = null) }
    }
}

private suspend fun <T> loadWithTimeout(
    fallbackMessage: String,
    block: suspend () -> AppResult<T>,
): AppResult<T> = withTimeoutOrNull(REQUEST_TIMEOUT_MILLIS) {
    block()
} ?: AppResult.Error("$fallbackMessage: превышено время ожидания")

private suspend fun <T> loadWithRetry(
    fallbackMessage: String,
    block: suspend () -> AppResult<T>,
): AppResult<T> {
    val firstAttempt = loadWithTimeout(fallbackMessage, block)
    if (firstAttempt is AppResult.Success) return firstAttempt

    delay(RETRY_DELAY_MILLIS)
    return loadWithTimeout(fallbackMessage, block)
}

private fun buildPreferenceCategoryLabels(categories: List<PreferenceCategory>): List<String> = buildList {
    add("Все преференции")
    addAll(categories.sortedWith(compareBy<PreferenceCategory> { it.sortOrder ?: Int.MAX_VALUE }.thenBy { it.name }).map { it.name })
}

private fun PersonalData.toUi(): PersonalDataUi = PersonalDataUi(
    fullName = fullName,
    login = login,
    email = email,
    branch = branch ?: "Нет данных",
    employeeNumber = employeeNumber ?: "Нет данных",
    unionJoinDate = unionJoinDate?.formatDate() ?: "Нет данных",
    avatarUrl = avatarUrl,
)

private fun AppealType.toUi(): AppealTypeUi = AppealTypeUi(
    key = key,
    label = label,
)

private fun AppealItem.toUi(): AppealHistoryUi = AppealHistoryUi(
    id = id.toString(),
    date = createdAt?.formatDate() ?: "Дата уточняется",
    title = subject,
    description = message,
    typeLabel = typeLabel,
    answer = response ?: expectedResponseDate?.let { "Ответ ожидается до ${it.formatDate()}" },
    isPending = response.isNullOrBlank(),
)

private fun HomeNews.toUi(index: Int): NewsUi = NewsUi(
    id = id.toString(),
    title = title,
    date = createdAt?.formatDate() ?: "Дата уточняется",
    summary = summary ?: "Полное описание новости появится после открытия материала.",
    imageUrl = imageUrl,
    colors = newsGradients[index % newsGradients.size],
)

private fun HomeEvent.toUi(index: Int): EventUi {
    val cleanPlace = place.cleanEventText()
    val cleanVenueName = venueName.cleanEventText()
    val cleanVenueAddress = venueAddress.cleanEventText()
    val locationLabel = cleanPlace ?: cleanVenueName ?: cleanVenueAddress ?: "Место уточняется"

    return EventUi(
        id = id.toString(),
        title = title,
        type = categorySlug.toEventType(),
        date = date.formatDate(),
        dateRange = buildDateRange(date, endDate),
        location = locationLabel,
        city = city.cleanEventText(),
        venueName = cleanVenueName?.takeUnless { it == locationLabel },
        venueAddress = cleanVenueAddress?.takeUnless { it == locationLabel },
        meetingPoint = meetingPoint.cleanEventText(),
        description = fullDescription.cleanEventText() ?: shortDescription.cleanEventText() ?: "Описание мероприятия появится позже.",
        ticketPrice = ticketPrice,
        capacityLabel = capacity?.takeIf { it > 0 }?.let { "До $it участников" },
        bookingType = bookingType,
        hallId = hallId,
        bookingMode = bookingMode,
        actionLabel = actionLabel ?: bookingMode.toDefaultEventActionLabel(),
        registrationStatus = registrationStatus,
        registrationStatusLabel = registrationStatus.toRegistrationStatusLabel(),
        publicBookingStartsAtLabel = publicBookingStartsAt?.formatDateTime(),
        isFeatured = featured,
        imageUrls = images,
        colors = eventGradients[index % eventGradients.size],
    )
}

private fun String?.cleanEventText(): String? =
    this
        ?.trim()
        ?.takeIf { it.isNotBlank() }
        ?.takeUnless { it.equals("null", ignoreCase = true) || it.matches(Regex("0+")) }

private fun PreferenceItem.toUi(index: Int): PreferenceCardUi {
    val colors = preferenceGradients[index % preferenceGradients.size]
    return PreferenceCardUi(
        id = id.toString(),
        title = title,
        category = categoryName ?: "Без категории",
        description = description ?: "Описание преференции появится позже.",
        linkUrl = linkUrl,
        createdAt = createdAt?.formatDate(),
        imageUrl = imageUrl,
        imageUrls = imageUrls,
        startColor = colors.first,
        endColor = colors.second,
    )
}

private fun ActivityKnowledgeItem.toUi(): KnowledgeCardUi = KnowledgeCardUi(
    id = id.toString(),
    title = title,
    content = content.cleanEventText() ?: "",
    createdAt = createdAt?.formatDate(),
    parentId = parentId?.toString(),
    blocks = blocks ?: emptyList(),
)

private fun String?.toEventType(): String = when (this?.lowercase()) {
    "cinema" -> "Кино"
    "theatre" -> "Театры"
    "sport" -> "Спорт"
    "hiking" -> "Походы"
    else -> "Мероприятие"
}

private fun String?.toDefaultEventActionLabel(): String = when (this?.lowercase()) {
    "application" -> "Подать заявку"
    "seat" -> "Забронировать"
    else -> "Записаться"
}

private fun String?.toRegistrationStatusLabel(): String = when (this?.lowercase()) {
    "open" -> "Запись открыта"
    "scheduled" -> "Запись скоро откроется"
    "inactive" -> "Запись закрыта"
    else -> "Статус уточняется"
}

private fun buildDateRange(start: String, end: String?): String {
    val startLabel = start.formatDate()
    val endLabel = end?.formatDate()?.takeIf { it.isNotBlank() && it != startLabel }
    return if (startLabel.isBlank() || endLabel == null) startLabel else "$startLabel - $endLabel"
}

private fun String.formatDate(): String {
    val output = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
    return parseBackendDateTime()?.format(output).orEmpty()
}

private fun String.formatDateTime(): String {
    val output = DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale("ru"))
    return parseBackendDateTime()?.format(output).orEmpty()
}

private fun String.parseBackendDateTime(): LocalDateTime? {
    val value = trim()
    if (value.isBlank() || value.startsWith("0000-00-00")) return null
    val patterns = listOf(
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd"
    )
    return patterns.firstNotNullOfOrNull { pattern ->
        try {
            if (pattern == "yyyy-MM-dd") {
                java.time.LocalDate.parse(value, DateTimeFormatter.ofPattern(pattern)).atStartOfDay()
            } else {
                LocalDateTime.parse(value, DateTimeFormatter.ofPattern(pattern))
            }
        } catch (_: DateTimeParseException) {
            null
        }
    }
}

private val newsGradients = listOf(
    listOf(Color(0xFFFFF6F7), Color(0xFFE6F4FF)),
    listOf(Color(0xFFF8FBFF), Color(0xFFFFF4F6)),
    listOf(Color(0xFFF5F1FF), Color(0xFFEAF5FF)),
    listOf(Color(0xFFFFF7FA), Color(0xFFF2F8FF)),
)

private val preferenceGradients = listOf(
    Color(0xFFE8F4FF) to Color(0xFFB7D9FF),
    Color(0xFFFFF2F4) to Color(0xFFFFC8D2),
    Color(0xFFF5F1FF) to Color(0xFFD9CCFF),
    Color(0xFFF8F7F2) to Color(0xFFE8DEC6),
    Color(0xFFF3F8FF) to Color(0xFFC7DAFF),
)

private val eventGradients = listOf(
    listOf(Color(0xFFFFF4F6), Color(0xFFEAF4FF)),
    listOf(Color(0xFFF5F1FF), Color(0xFFE6F0FF)),
    listOf(Color(0xFFEFF8FF), Color(0xFFD8E8FF)),
    listOf(Color(0xFFFFF2F4), Color(0xFFEFEFFF)),
)

private const val REQUEST_TIMEOUT_MILLIS = 12_000L
private const val RETRY_DELAY_MILLIS = 300L
