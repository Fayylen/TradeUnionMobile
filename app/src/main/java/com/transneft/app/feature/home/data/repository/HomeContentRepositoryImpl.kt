package com.transneft.app.feature.home.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.transneft.app.BuildConfig
import com.transneft.app.core.common.AppResult
import com.transneft.app.core.common.apiTextOr
import com.transneft.app.core.common.apiTextOrNull
import com.transneft.app.core.common.normalizeApiText
import com.transneft.app.feature.home.data.remote.HomeApi
import com.transneft.app.feature.home.data.remote.dto.AppealDto
import com.transneft.app.feature.home.data.remote.dto.AppealTypeDto
import com.transneft.app.feature.home.data.remote.dto.ActivityBlockDto
import com.transneft.app.feature.home.data.remote.dto.ActivityItemDto
import com.transneft.app.feature.home.data.remote.dto.AuthMeResponseDto
import com.transneft.app.feature.home.data.remote.dto.BookedSeatDto
import com.transneft.app.feature.home.data.remote.dto.BookedTicketDto
import com.transneft.app.feature.home.data.remote.dto.CreateAppealRequestDto
import com.transneft.app.feature.home.data.remote.dto.CreateEventBookingRequestDto
import com.transneft.app.feature.home.data.remote.dto.EventBookingDetailsDto
import com.transneft.app.feature.home.data.remote.dto.EventBookingEventDto
import com.transneft.app.feature.home.data.remote.dto.EventBookingInfoDto
import com.transneft.app.feature.home.data.remote.dto.EventBookingOptionDto
import com.transneft.app.feature.home.data.remote.dto.EventBookingOptionsDto
import com.transneft.app.feature.home.data.remote.dto.EventDto
import com.transneft.app.feature.home.data.remote.dto.EventSeatBlockDto
import com.transneft.app.feature.home.data.remote.dto.EventSeatCellDto
import com.transneft.app.feature.home.data.remote.dto.EventSeatMapDto
import com.transneft.app.feature.home.data.remote.dto.KnowledgeBaseBlockDto
import com.transneft.app.feature.home.data.remote.dto.KnowledgeBaseItemDto
import com.transneft.app.feature.home.data.remote.dto.KnowledgeBaseMediaDto
import com.transneft.app.feature.home.data.remote.dto.NewsDetailsDto
import com.transneft.app.feature.home.data.remote.dto.NewsDto
import com.transneft.app.feature.home.data.remote.dto.PersonalDataDto
import com.transneft.app.feature.home.data.remote.dto.PreferenceCategoryDto
import com.transneft.app.feature.home.data.remote.dto.PreferenceDto
import com.transneft.app.feature.home.data.remote.dto.ReserveEventSeatRequestDto
import com.transneft.app.feature.home.domain.model.ActivityKnowledgeBlock
import com.transneft.app.feature.home.domain.model.ActivityKnowledgeItem
import com.transneft.app.feature.home.domain.model.AppealItem
import com.transneft.app.feature.home.domain.model.AppealType
import com.transneft.app.feature.home.domain.model.BookedSeat
import com.transneft.app.feature.home.domain.model.BookedTicket
import com.transneft.app.feature.home.domain.model.EventBookingConfirmation
import com.transneft.app.feature.home.domain.model.EventBookingEvent
import com.transneft.app.feature.home.domain.model.EventBookingInfo
import com.transneft.app.feature.home.domain.model.EventBookingOption
import com.transneft.app.feature.home.domain.model.EventBookingOptions
import com.transneft.app.feature.home.domain.model.EventSeatBlock
import com.transneft.app.feature.home.domain.model.EventSeatCell
import com.transneft.app.feature.home.domain.model.EventSeatMap
import com.transneft.app.feature.home.domain.model.HomeEvent
import com.transneft.app.feature.home.domain.model.HomeNews
import com.transneft.app.feature.home.domain.model.HomeNewsDetails
import com.transneft.app.feature.home.domain.model.PersonalData
import com.transneft.app.feature.home.domain.model.PreferenceCategory
import com.transneft.app.feature.home.domain.model.PreferenceItem
import com.transneft.app.feature.home.domain.repository.HomeContentRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.URI
import javax.inject.Inject

class HomeContentRepositoryImpl @Inject constructor(
    private val homeApi: HomeApi,
    val gson: Gson,
    @ApplicationContext context: Context,
) : HomeContentRepository {
    val cache = context.getSharedPreferences("home_content_cache", Context.MODE_PRIVATE)

    override suspend fun getPersonalData(): AppResult<PersonalData> = runCatching {
        val response = homeApi.getPersonalData()
        response.toPersonalDataResult()
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить личные данные"))
    }

    override suspend fun getAppealTypes(): AppResult<List<AppealType>> = runCatching {
        val response = homeApi.getAppealTypes()
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить типы обращений"))
        }
        AppResult.Success(response.data.items.orEmpty().map { it.toDomain() })
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить типы обращений"))
    }

    override suspend fun getAppeals(): AppResult<List<AppealItem>> = runCatching {
        val response = homeApi.getAppeals()
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить обращения"))
        }
        AppResult.Success(response.data.items.orEmpty().map { it.toDomain() })
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить обращения"))
    }

    override suspend fun createAppeal(
        subject: String,
        type: String,
        message: String,
        isAnonymous: Boolean,
    ): AppResult<AppealItem> = runCatching {
        val response = homeApi.createAppeal(
            CreateAppealRequestDto(
                subject = subject,
                type = type,
                message = message,
                isAnonymous = isAnonymous,
            )
        )
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось отправить обращение"))
        }
        AppResult.Success(response.data.toDomain())
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось отправить обращение"))
    }

    override suspend fun getNews(isAuthorized: Boolean): AppResult<List<HomeNews>> = runCatching {
        val response = homeApi.getNews(perPage = 24)
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить новости"))
        }
        val allowedAudiences = if (isAuthorized) setOf("all", "auth") else setOf("all")
        val items = response.data.items.orEmpty()
            .map { it.toDomain() }
            .filter { news -> (news.audience ?: "all") in allowedAudiences }
        saveCache(CACHE_NEWS, items)
        AppResult.Success(items)
    }.getOrElse {
        cachedList<HomeNews>(CACHE_NEWS)?.let { AppResult.Success(it) }
            ?: AppResult.Error(it.message.apiTextOr("Не удалось загрузить новости"))
    }

    override suspend fun getNewsDetails(newsId: String): AppResult<HomeNewsDetails> = runCatching {
        val response = homeApi.getNewsDetails(newsId)
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить новость"))
        }
        AppResult.Success(response.data.toDetailsDomain())
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить новость"))
    }

    override suspend fun getKnowledgeBase(): AppResult<List<ActivityKnowledgeItem>> = runCatching {
        val response = homeApi.getKnowledgeBase()
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить материалы по деятельности"))
        }
        val items = response.data.items.orEmpty().map { it.toDomain() }
        saveCache(CACHE_KNOWLEDGE, items)
        AppResult.Success(items)
    }.getOrElse {
        cachedList<ActivityKnowledgeItem>(CACHE_KNOWLEDGE)?.let { AppResult.Success(it) }
            ?: AppResult.Error(it.message.apiTextOr("Не удалось загрузить материалы по деятельности"))
    }

    override suspend fun getActivityItems(): AppResult<List<ActivityKnowledgeItem>> = runCatching {
        val response = homeApi.getActivityItems()
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить направления деятельности"))
        }
        val items = response.data.items.orEmpty().map { it.toDomain() }
        saveCache(CACHE_ACTIVITY, items)
        AppResult.Success(items)
    }.getOrElse {
        cachedList<ActivityKnowledgeItem>(CACHE_ACTIVITY)?.let { AppResult.Success(it) }
            ?: AppResult.Error(it.message.apiTextOr("Не удалось загрузить направления деятельности"))
    }

    override suspend fun getActivityDetails(activityId: String): AppResult<ActivityKnowledgeItem> = runCatching {
        val response = homeApi.getActivityDetails(activityId)
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить направление деятельности"))
        }
        AppResult.Success(response.data.toDomain())
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить направление деятельности"))
    }

    override suspend fun getEvents(): AppResult<List<HomeEvent>> = runCatching {
        val response = homeApi.getEvents()
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить мероприятия"))
        }
        AppResult.Success(response.data.items.orEmpty().map { it.toDomain() })
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить мероприятия"))
    }

    override suspend fun getEventBookingOptions(eventId: String): AppResult<EventBookingOptions> = runCatching {
        val response = homeApi.getEventBookingOptions(eventId)
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить данные записи"))
        }
        AppResult.Success(response.data.toDomain())
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить данные записи"))
    }

    override suspend fun createEventBooking(
        eventId: String,
        bookingType: String,
        seatKeys: List<String>,
    ): AppResult<EventBookingConfirmation> = runCatching {
        val response = homeApi.createEventBooking(
            id = eventId,
            request = CreateEventBookingRequestDto(
                bookingType = bookingType,
                seatKeys = seatKeys,
            )
        )
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось оформить запись"))
        }
        AppResult.Success(response.data.toDomain())
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось оформить запись"))
    }

    override suspend fun reserveEventSeat(
        eventId: String,
        seatKey: String,
        release: Boolean,
    ): AppResult<EventBookingOptions> = runCatching {
        val response = homeApi.reserveEventSeat(
            id = eventId,
            request = ReserveEventSeatRequestDto(
                seatKey = seatKey,
                action = if (release) "release" else "reserve",
            )
        )
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Место уже занято. Обновляем схему."))
        }
        AppResult.Success(response.data.toDomain())
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Место уже занято. Обновляем схему."))
    }

    override suspend fun cancelEventBooking(bookingId: String): AppResult<Unit> = runCatching {
        val response = homeApi.cancelEventBooking(bookingId)
        if (!response.ok) {
            return AppResult.Error(response.error.apiTextOr("Не удалось отменить запись"))
        }
        AppResult.Success(Unit)
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось отменить запись"))
    }

    override suspend fun getMyEventBookings(): AppResult<List<EventBookingConfirmation>> = runCatching {
        val response = homeApi.getMyEventBookings()
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить ваши мероприятия"))
        }
        AppResult.Success(response.data.items.orEmpty().map { it.toDomain() })
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить ваши мероприятия"))
    }

    override suspend fun getPreferenceCategories(): AppResult<List<PreferenceCategory>> = runCatching {
        val response = homeApi.getPreferenceCategories()
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить категории преференций"))
        }
        AppResult.Success(response.data.items.orEmpty().map { it.toDomain() })
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить категории преференций"))
    }

    override suspend fun getPreferences(): AppResult<List<PreferenceItem>> = runCatching {
        val response = homeApi.getPreferences()
        if (!response.ok || response.data == null) {
            return AppResult.Error(response.error.apiTextOr("Не удалось загрузить преференции"))
        }
        AppResult.Success(response.data.items.orEmpty().map { it.toDomain() })
    }.getOrElse {
        AppResult.Error(it.message.apiTextOr("Не удалось загрузить преференции"))
    }
}

private fun AuthMeResponseDto.toPersonalDataResult(): AppResult<PersonalData> {
    if (!ok || data == null) {
        return AppResult.Error(error.apiTextOr("Не удалось загрузить личные данные"))
    }
    return AppResult.Success(data.toDomain())
}

private fun PersonalDataDto.toDomain(): PersonalData = PersonalData(
    fullName = fullName.apiTextOrNull()
        ?: displayName.apiTextOrNull()
        ?: login,
    login = login,
    email = email,
    branch = branch.apiTextOrNull(),
    employeeNumber = employeeNumber?.takeIf { it.isNotBlank() },
    unionJoinDate = unionJoinDate?.takeIf { it.isNotBlank() },
    avatarUrl = avatarUrl?.takeIf { it.isNotBlank() }?.normalizeMediaUrl(),
)

private fun AppealTypeDto.toDomain(): AppealType = AppealType(
    key = key,
    label = label.normalizeApiText(),
)

private fun AppealDto.toDomain(): AppealItem = AppealItem(
    id = id,
    subject = subject.normalizeApiText(),
    type = type,
    typeLabel = typeLabel.apiTextOrNull() ?: type,
    message = message?.stripHtml().orEmpty(),
    status = status?.takeIf { it.isNotBlank() } ?: "new",
    response = response?.stripHtml()?.takeIf { it.isNotBlank() },
    responseDate = responseDate?.takeIf { it.isNotBlank() },
    expectedResponseDate = expectedResponseDate?.takeIf { it.isNotBlank() },
    isAnonymous = isAnonymous == true,
    createdAt = createdAt?.takeIf { it.isNotBlank() },
)

private fun NewsDto.toDomain(): HomeNews = HomeNews(
    id = id,
    title = title.normalizeApiText(),
    summary = text?.stripHtml()?.takeIf { it.isNotBlank() },
    content = text?.stripHtml()?.takeIf { it.isNotBlank() },
    createdAt = createdAt?.takeIf { it.isNotBlank() },
    imageUrl = externalPhoto?.takeIf { it.isNotBlank() }?.normalizeMediaUrl(),
    audience = audience?.lowercase()?.takeIf { it.isNotBlank() },
)

private fun NewsDetailsDto.toDetailsDomain(): HomeNewsDetails {
    val galleryImages = photos.orEmpty()
        .mapNotNull { photo -> photo.photo?.takeIf { it.isNotBlank() } }
        .map { it.normalizeMediaUrl() }
    val externalImage = externalPhoto?.takeIf { it.isNotBlank() }?.normalizeMediaUrl()

    return HomeNewsDetails(
        id = id,
        title = title.normalizeApiText(),
        content = text?.stripHtml()?.takeIf { it.isNotBlank() } ?: "Текст новости пока недоступен.",
        createdAt = createdAt?.takeIf { it.isNotBlank() },
        imageUrls = listOfNotNull(externalImage).plus(galleryImages).distinct(),
        audience = audience?.lowercase()?.takeIf { it.isNotBlank() },
    )
}

private fun KnowledgeBaseItemDto.toDomain(): ActivityKnowledgeItem = ActivityKnowledgeItem(
    id = id,
    title = title.normalizeApiText(),
    content = text?.stripHtml()?.takeIf { it.isNotBlank() },
    createdAt = createdAt?.takeIf { it.isNotBlank() },
    parentId = parentId?.takeIf { it > 0 },
    blocks = blocks.orEmpty().mapNotNull { it.toDomainBlock() }
        .ifEmpty { media.orEmpty().mapNotNull { it.toDomainBlock() } },
)

private fun ActivityItemDto.toDomain(): ActivityKnowledgeItem = ActivityKnowledgeItem(
    id = id,
    title = title.normalizeApiText(),
    content = description?.stripHtml()?.takeIf { it.isNotBlank() },
    createdAt = updatedAt?.takeIf { it.isNotBlank() } ?: createdAt?.takeIf { it.isNotBlank() },
    parentId = null,
    blocks = blocks.orEmpty().mapNotNull { it.toDomainBlock() },
)

private fun ActivityBlockDto.toDomainBlock(): ActivityKnowledgeBlock? {
    val normalizedType = type?.lowercase()?.takeIf { it.isNotBlank() } ?: "text"
    val cleanText = listOfNotNull(
        title.apiTextOrNull(),
        content?.stripHtml()?.takeIf { it.isNotBlank() },
    ).joinToString(separator = "\n").takeIf { it.isNotBlank() }
    val normalizedUrl = mediaUrl?.takeIf { it.isNotBlank() }?.normalizeMediaUrl()
    if (normalizedType == "text" && cleanText.isNullOrBlank()) return null
    if (normalizedType != "text" && normalizedUrl.isNullOrBlank() && cleanText.isNullOrBlank()) return null
    return ActivityKnowledgeBlock(
        type = normalizedType,
        text = cleanText,
        label = title.apiTextOrNull(),
        url = normalizedUrl,
        fileName = mediaFileName.apiTextOrNull(),
    )
}

private fun KnowledgeBaseBlockDto.toDomainBlock(): ActivityKnowledgeBlock? {
    val normalizedType = type?.lowercase()?.takeIf { it.isNotBlank() } ?: "text"
    val cleanText = text?.stripHtml()?.takeIf { it.isNotBlank() }
    val normalizedUrl = url?.takeIf { it.isNotBlank() }?.normalizeMediaUrl()
    if (normalizedType == "text" && cleanText.isNullOrBlank()) return null
    if (normalizedType != "text" && normalizedUrl.isNullOrBlank()) return null
    return ActivityKnowledgeBlock(
        type = normalizedType,
        text = cleanText,
        label = label.apiTextOrNull(),
        url = normalizedUrl,
        fileName = fileName.apiTextOrNull(),
    )
}

private fun KnowledgeBaseMediaDto.toDomainBlock(): ActivityKnowledgeBlock? {
    val normalizedType = type?.lowercase()?.takeIf { it.isNotBlank() } ?: "file"
    val normalizedUrl = url?.takeIf { it.isNotBlank() }?.normalizeMediaUrl() ?: return null
    return ActivityKnowledgeBlock(
        type = normalizedType,
        label = label.apiTextOrNull(),
        url = normalizedUrl,
        fileName = fileName.apiTextOrNull(),
    )
}

private fun EventDto.toDomain(): HomeEvent = HomeEvent(
    id = id,
    title = name.normalizeApiText(),
    slug = slug?.takeIf { it.isNotBlank() },
    categorySlug = categorySlug?.takeIf { it.isNotBlank() },
    date = eventDate,
    endDate = endDate?.takeIf { it.isNotBlank() },
    place = place.apiTextOrNull().orEmpty(),
    city = city.apiTextOrNull(),
    venueName = venueName.apiTextOrNull(),
    venueAddress = venueAddress.apiTextOrNull(),
    meetingPoint = meetingPoint.apiTextOrNull(),
    shortDescription = shortDescription.apiTextOrNull(),
    fullDescription = fullDescription.apiTextOrNull(),
    images = images.orEmpty().filter { it.isNotBlank() }.map { it.normalizeMediaUrl() },
    ticketPrice = ticketPrice,
    capacity = capacity,
    bookingType = bookingType?.takeIf { it.isNotBlank() },
    hallId = hallId,
    featured = featured == 1,
    sortOrder = sortOrder,
    status = status,
    createdAt = createdAt?.takeIf { it.isNotBlank() },
    bookingMode = bookingMode?.takeIf { it.isNotBlank() },
    actionLabel = actionLabel.apiTextOrNull(),
    registrationStatus = registrationStatus?.takeIf { it.isNotBlank() },
    publicBookingStartsAt = publicBookingStartsAt?.takeIf { it.isNotBlank() },
)
 
private fun EventBookingOptionsDto.toDomain(): EventBookingOptions = EventBookingOptions(
    event = requireNotNull(event).toDomain(),
    bookingOptions = bookingOptions.orEmpty().map { it.toDomain() },
    seatMap = seatMap?.toDomain(),
    activeBooking = activeBooking?.toDomain(),
)

private fun EventBookingEventDto.toDomain(): EventBookingEvent = EventBookingEvent(
    id = id,
    title = title.normalizeApiText(),
    categorySlug = categorySlug?.takeIf { it.isNotBlank() },
    date = date,
    place = place.apiTextOrNull().orEmpty(),
    bookingType = bookingType?.takeIf { it.isNotBlank() },
    ticketPrice = ticketPrice,
    hallId = hallId,
    images = images.orEmpty().filter { it.isNotBlank() }.map { it.normalizeMediaUrl() },
    bookingMode = bookingMode?.takeIf { it.isNotBlank() },
    actionLabel = actionLabel.apiTextOrNull(),
    registrationStatus = registrationStatus?.takeIf { it.isNotBlank() },
    publicBookingStartsAt = publicBookingStartsAt?.takeIf { it.isNotBlank() },
)

private fun EventBookingOptionDto.toDomain(): EventBookingOption = EventBookingOption(
    key = key,
    label = label.normalizeApiText(),
    seatCount = seatCount,
)

private fun EventSeatMapDto.toDomain(): EventSeatMap = EventSeatMap(
    id = id,
    name = name.normalizeApiText(),
    hallType = hallType.apiTextOrNull(),
    screenLabel = screenLabel.apiTextOrNull() ?: "Экран",
    rowsCount = rowsCount,
    seatsPerRow = seatsPerRow,
    blocks = blocks.orEmpty().map { it.toDomain() },
    cells = cells.orEmpty().map { it.toDomain() },
)

private fun EventSeatBlockDto.toDomain(): EventSeatBlock = EventSeatBlock(
    title = title.apiTextOrNull() ?: "Зал",
    slug = slug?.takeIf { it.isNotBlank() } ?: "main",
    blockType = blockType.apiTextOrNull(),
    placement = placement?.takeIf { it.isNotBlank() },
    rowsCount = rowsCount ?: 0,
    seatsPerRow = seatsPerRow ?: 0,
    sortOrder = sortOrder ?: 0,
)

private fun EventSeatCellDto.toDomain(): EventSeatCell = EventSeatCell(
    id = id,
    hallId = hallId,
    blockSlug = blockSlug?.takeIf { it.isNotBlank() } ?: seatKey.blockSlugFromSeatKey(),
    blockName = blockName.apiTextOrNull() ?: "Зал",
    blockType = blockType.apiTextOrNull(),
    placement = placement?.takeIf { it.isNotBlank() },
    sortOrder = sortOrder ?: 0,
    rowNo = rowNo,
    displayRowNo = displayRowNo?.takeIf { it > 0 } ?: rowNo,
    rowLabel = rowLabel.apiTextOrNull() ?: rowNo.toString(),
    seatNo = seatNo,
    displaySeatNo = displaySeatNo?.takeIf { it > 0 } ?: seatNo,
    seatLabel = seatLabel.apiTextOrNull() ?: seatNo.toString(),
    seatKey = seatKey,
    seatType = seatType?.takeIf { it.isNotBlank() } ?: "seat",
    seatVariant = seatVariant?.takeIf { it.isNotBlank() } ?: "seat",
    seatGroup = seatGroup.apiTextOrNull(),
    status = status?.takeIf { it.isNotBlank() } ?: "disabled",
    isSelectable = isSelectable == true,
)

private fun String.blockSlugFromSeatKey(): String {
    val marker = Regex("^(.+)-r\\d+-s\\d+$").find(this)?.groupValues?.getOrNull(1)
    return marker?.takeIf { it.isNotBlank() } ?: "main"
}

private fun EventBookingDetailsDto.toDomain(): EventBookingConfirmation = EventBookingConfirmation(
    booking = requireNotNull(booking).toDomain(),
    event = requireNotNull(event).toDomain(),
    seats = seats.orEmpty().map { it.toDomain() },
    tickets = tickets.orEmpty().map { it.toDomain() },
)

private fun EventBookingInfoDto.toDomain(): EventBookingInfo = EventBookingInfo(
    id = id,
    code = code,
    status = status,
    bookingType = bookingType,
    bookingTypeLabel = bookingTypeLabel.apiTextOrNull() ?: bookingType,
    seatSummary = seatSummary.apiTextOrNull(),
    totalAmount = totalAmount ?: 0.0,
    createdAt = createdAt?.takeIf { it.isNotBlank() },
)

private fun BookedSeatDto.toDomain(): BookedSeat = BookedSeat(
    hallSeatId = hallSeatId,
    seatKey = seatKey.orEmpty(),
    rowNo = rowNo,
    seatNo = seatNo,
    seatLabel = seatLabel.apiTextOrNull(),
    seatVariant = seatVariant?.takeIf { it.isNotBlank() },
    seatGroup = seatGroup.apiTextOrNull(),
)

private fun BookedTicketDto.toDomain(): BookedTicket = BookedTicket(
    id = id,
    ticketCode = ticketCode,
    qrPayload = qrPayload?.takeIf { it.isNotBlank() },
    label = label.apiTextOrNull(),
    status = status,
    isUsed = isUsed == true,
    usedAt = usedAt?.takeIf { it.isNotBlank() },
)

private fun PreferenceCategoryDto.toDomain(): PreferenceCategory = PreferenceCategory(
    id = id,
    name = name.normalizeApiText(),
    slug = slug,
    sortOrder = sortOrder,
)

private fun PreferenceDto.toDomain(): PreferenceItem = PreferenceItem(
    id = id,
    title = title.normalizeApiText(),
    description = description?.stripHtml()?.takeIf { it.isNotBlank() },
    categoryId = categoryId,
    categoryName = categoryName.apiTextOrNull(),
    categorySlug = categorySlug?.takeIf { it.isNotBlank() },
    linkUrl = linkUrl?.takeIf { it.isNotBlank() }?.normalizeContentUrl(),
    sortOrder = sortOrder,
    createdAt = createdAt?.takeIf { it.isNotBlank() },
    imageUrl = listOfNotNull(
        coverPhoto?.takeIf { it.isNotBlank() },
        photos.orEmpty().firstOrNull { it.isNotBlank() },
        externalPhoto?.takeIf { it.isNotBlank() },
    ).firstOrNull()?.normalizeMediaUrl(),
    imageUrls = buildList {
        coverPhoto?.takeIf { it.isNotBlank() }?.let { add(it.normalizeMediaUrl()) }
        photos.orEmpty().filter { it.isNotBlank() }.mapTo(this) { it.normalizeMediaUrl() }
        externalPhoto?.takeIf { it.isNotBlank() }?.normalizeMediaUrl()?.let { add(it) }
    }.distinct(),
)

private fun String.stripHtml(): String = normalizeApiText()
    .replace(Regex("<[^>]*>"), " ")
    .replace("&nbsp;", " ")
    .replace(Regex("\\s+"), " ")
    .trim()

private fun String.normalizeMediaUrl(): String {
    val value = trim()
    if (value.isBlank()) return value

    val proxyBase = BuildConfig.API_BASE_URL.removeSuffix("wp-json/").removeSuffix("/")
    val knownHosts = setOf("profuniontr.local", "transneft.local")

    return runCatching {
        val uri = URI(value)
        val host = uri.host?.lowercase()

        when {
            host in knownHosts -> "$proxyBase${uri.rawPath.orEmpty()}${uri.rawQuery?.let { "?$it" }.orEmpty()}"
            value.startsWith("/wp-content/", ignoreCase = true) -> "$proxyBase$value"
            else -> value
        }
    }.getOrElse {
        if (value.startsWith("/wp-content/", ignoreCase = true)) "$proxyBase$value" else value
    }
}

private fun String.normalizeContentUrl(): String {
    val value = trim()
    if (value.isBlank()) return value

    val proxyBase = BuildConfig.API_BASE_URL.removeSuffix("wp-json/").removeSuffix("/")
    return when {
        value.startsWith("http://", ignoreCase = true) || value.startsWith("https://", ignoreCase = true) -> value.normalizeMediaUrl()
        value.startsWith("/") -> "$proxyBase$value"
        else -> value
    }
}

private const val CACHE_NEWS = "news"
private const val CACHE_KNOWLEDGE = "knowledge"
private const val CACHE_ACTIVITY = "activity"

private inline fun <reified T> HomeContentRepositoryImpl.cachedList(key: String): List<T>? {
    val json = cache.getString(key, null) ?: return null
    return runCatching {
        val type = object : TypeToken<List<T>>() {}.type
        gson.fromJson<List<T>>(json, type)
    }.getOrNull()?.takeIf { it.isNotEmpty() }
}

private fun HomeContentRepositoryImpl.saveCache(key: String, value: Any) {
    cache.edit().putString(key, gson.toJson(value)).apply()
}
