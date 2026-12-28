package com.transneft.app.feature.home.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AuthMeResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: PersonalDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class PersonalDataDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("login")
    val login: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("display_name")
    val displayName: String?,
    @SerializedName("full_name")
    val fullName: String?,
    @SerializedName("branch")
    val branch: String?,
    @SerializedName("employee_number")
    val employeeNumber: String?,
    @SerializedName("union_join_date")
    val unionJoinDate: String?,
    @SerializedName("avatar_url")
    val avatarUrl: String?,
)

data class AppealTypesResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: AppealTypesDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class AppealTypesDataDto(
    @SerializedName("items")
    val items: List<AppealTypeDto>?,
)

data class AppealTypeDto(
    @SerializedName("key")
    val key: String,
    @SerializedName("label")
    val label: String,
)

data class AppealListResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: AppealListDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class AppealListDataDto(
    @SerializedName("items")
    val items: List<AppealDto>?,
)

data class AppealDetailsResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: AppealDto?,
    @SerializedName("error")
    val error: String?,
)

data class CreateAppealRequestDto(
    @SerializedName("subject")
    val subject: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("is_anonymous")
    val isAnonymous: Boolean,
)

data class AppealDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("subject")
    val subject: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("type_label")
    val typeLabel: String?,
    @SerializedName("message")
    val message: String?,
    @SerializedName("status")
    val status: String?,
    @SerializedName("response")
    val response: String?,
    @SerializedName("response_date")
    val responseDate: String?,
    @SerializedName("expected_response_date")
    val expectedResponseDate: String?,
    @SerializedName("is_anonymous")
    val isAnonymous: Boolean?,
    @SerializedName("created_at")
    val createdAt: String?,
)

data class NewsListResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: NewsListDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class NewsListDataDto(
    @SerializedName("items")
    val items: List<NewsDto>?,
)

data class NewsDto(
    @SerializedName("ID_News")
    val id: Long,
    @SerializedName("Title")
    val title: String,
    @SerializedName("Text")
    val text: String?,
    @SerializedName("ExternalPhoto")
    val externalPhoto: String?,
    @SerializedName("CreatedAt")
    val createdAt: String?,
    @SerializedName("Status")
    val status: Int?,
    @SerializedName("Audience")
    val audience: String?,
)

data class NewsDetailsResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: NewsDetailsDto?,
    @SerializedName("error")
    val error: String?,
)

data class NewsDetailsDto(
    @SerializedName("ID_News")
    val id: Long,
    @SerializedName("Title")
    val title: String,
    @SerializedName("Text")
    val text: String?,
    @SerializedName("ExternalPhoto")
    val externalPhoto: String?,
    @SerializedName("CreatedAt")
    val createdAt: String?,
    @SerializedName("Status")
    val status: Int?,
    @SerializedName("Audience")
    val audience: String?,
    @SerializedName("photos")
    val photos: List<NewsPhotoDto>?,
)

data class NewsPhotoDto(
    @SerializedName("Id_photo")
    val id: Long,
    @SerializedName("Photo")
    val photo: String?,
)

data class ActivityListResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: ActivityListDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class ActivityListDataDto(
    @SerializedName("items")
    val items: List<ActivityItemDto>?,
)

data class ActivityDetailsResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: ActivityItemDto?,
    @SerializedName("error")
    val error: String?,
)

data class ActivityItemDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("title")
    val title: String,
    @SerializedName("slug")
    val slug: String?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("sort_order")
    val sortOrder: Int?,
    @SerializedName("created_at")
    val createdAt: String?,
    @SerializedName("updated_at")
    val updatedAt: String?,
    @SerializedName("blocks")
    val blocks: List<ActivityBlockDto>?,
)

data class ActivityBlockDto(
    @SerializedName("block_type")
    val type: String?,
    @SerializedName("title")
    val title: String?,
    @SerializedName("content")
    val content: String?,
    @SerializedName("media_url")
    val mediaUrl: String?,
    @SerializedName("media_file_name")
    val mediaFileName: String?,
)

data class KnowledgeBaseListResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: KnowledgeBaseListDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class KnowledgeBaseListDataDto(
    @SerializedName("items")
    val items: List<KnowledgeBaseItemDto>?,
)

data class KnowledgeBaseItemDto(
    @SerializedName("ID_KB")
    val id: Long,
    @SerializedName("Title")
    val title: String,
    @SerializedName("Text")
    val text: String?,
    @SerializedName("CreatedAt")
    val createdAt: String?,
    @SerializedName("ParentID")
    val parentId: Long?,
    @SerializedName(value = "Blocks", alternate = ["blocks"])
    val blocks: List<KnowledgeBaseBlockDto>?,
    @SerializedName(value = "Media", alternate = ["media"])
    val media: List<KnowledgeBaseMediaDto>?,
)

data class KnowledgeBaseBlockDto(
    @SerializedName(value = "type", alternate = ["Type"])
    val type: String?,
    @SerializedName(value = "text", alternate = ["Text"])
    val text: String?,
    @SerializedName(value = "label", alternate = ["Label", "title", "Title"])
    val label: String?,
    @SerializedName(value = "url", alternate = ["Url", "URL"])
    val url: String?,
    @SerializedName(value = "file_name", alternate = ["FileName", "fileName"])
    val fileName: String?,
)

data class KnowledgeBaseMediaDto(
    @SerializedName(value = "type", alternate = ["Type"])
    val type: String?,
    @SerializedName(value = "label", alternate = ["Label", "title", "Title"])
    val label: String?,
    @SerializedName(value = "url", alternate = ["Url", "URL"])
    val url: String?,
    @SerializedName(value = "file_name", alternate = ["FileName", "fileName"])
    val fileName: String?,
)

data class EventListResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: EventListDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class EventListDataDto(
    @SerializedName("items")
    val items: List<EventDto>?,
)

data class EventDto(
    @SerializedName("ID_event")
    val id: Long,
    @SerializedName("Name")
    val name: String,
    @SerializedName("Slug")
    val slug: String?,
    @SerializedName("CategorySlug")
    val categorySlug: String?,
    @SerializedName("EventDate")
    val eventDate: String,
    @SerializedName("EndDate")
    val endDate: String?,
    @SerializedName("Place")
    val place: String?,
    @SerializedName("City")
    val city: String?,
    @SerializedName("VenueName")
    val venueName: String?,
    @SerializedName("VenueAddress")
    val venueAddress: String?,
    @SerializedName("MeetingPoint")
    val meetingPoint: String?,
    @SerializedName("ShortDescription")
    val shortDescription: String?,
    @SerializedName("FullDescription")
    val fullDescription: String?,
    @SerializedName("ExternalPhoto")
    val externalPhoto: String?,
    @SerializedName("TicketPrice")
    val ticketPrice: Double?,
    @SerializedName("Capacity")
    val capacity: Int?,
    @SerializedName("BookingType")
    val bookingType: String?,
    @SerializedName("HallID")
    val hallId: Long?,
    @SerializedName("Featured")
    val featured: Int?,
    @SerializedName("SortOrder")
    val sortOrder: Int?,
    @SerializedName("Status")
    val status: Int?,
    @SerializedName("CreatedAt")
    val createdAt: String?,
    @SerializedName("booking_mode")
    val bookingMode: String?,
    @SerializedName("action_label")
    val actionLabel: String?,
    @SerializedName("registration_status")
    val registrationStatus: String?,
    @SerializedName("public_booking_starts_at")
    val publicBookingStartsAt: String?,
    @SerializedName("images")
    val images: List<String>?,
)

data class EventBookingOptionsResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: EventBookingOptionsDto?,
    @SerializedName("error")
    val error: String?,
)

data class EventBookingOptionsDto(
    @SerializedName("event")
    val event: EventBookingEventDto?,
    @SerializedName("booking_options")
    val bookingOptions: List<EventBookingOptionDto>?,
    @SerializedName("seat_map")
    val seatMap: EventSeatMapDto?,
    @SerializedName("active_booking")
    val activeBooking: EventBookingDetailsDto?,
)

data class EventBookingEventDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("title")
    val title: String,
    @SerializedName("category_slug")
    val categorySlug: String?,
    @SerializedName("date")
    val date: String,
    @SerializedName("place")
    val place: String?,
    @SerializedName("booking_type")
    val bookingType: String?,
    @SerializedName("ticket_price")
    val ticketPrice: Double?,
    @SerializedName("hall_id")
    val hallId: Long?,
    @SerializedName("booking_mode")
    val bookingMode: String?,
    @SerializedName("action_label")
    val actionLabel: String?,
    @SerializedName("registration_status")
    val registrationStatus: String?,
    @SerializedName("public_booking_starts_at")
    val publicBookingStartsAt: String?,
    @SerializedName("images")
    val images: List<String>?,
)

data class EventBookingOptionDto(
    @SerializedName("key")
    val key: String,
    @SerializedName("label")
    val label: String,
    @SerializedName("seat_count")
    val seatCount: Int,
)

data class EventSeatMapDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("name")
    val name: String,
    @SerializedName("hall_type")
    val hallType: String?,
    @SerializedName("screen_label")
    val screenLabel: String?,
    @SerializedName("rows_count")
    val rowsCount: Int,
    @SerializedName("seats_per_row")
    val seatsPerRow: Int,
    @SerializedName("blocks")
    val blocks: List<EventSeatBlockDto>?,
    @SerializedName("cells")
    val cells: List<EventSeatCellDto>?,
)

data class EventSeatBlockDto(
    @SerializedName("title")
    val title: String?,
    @SerializedName("slug")
    val slug: String?,
    @SerializedName("block_type")
    val blockType: String?,
    @SerializedName("placement")
    val placement: String?,
    @SerializedName("rows_count")
    val rowsCount: Int?,
    @SerializedName("seats_per_row")
    val seatsPerRow: Int?,
    @SerializedName("sort_order")
    val sortOrder: Int?,
)

data class EventSeatCellDto(
    @SerializedName("id")
    val id: Long?,
    @SerializedName("hall_id")
    val hallId: Long?,
    @SerializedName("block_slug")
    val blockSlug: String?,
    @SerializedName("block_name")
    val blockName: String?,
    @SerializedName("block_type")
    val blockType: String?,
    @SerializedName("placement")
    val placement: String?,
    @SerializedName("sort_order")
    val sortOrder: Int?,
    @SerializedName("row_no")
    val rowNo: Int,
    @SerializedName("display_row_no")
    val displayRowNo: Int?,
    @SerializedName("row_label")
    val rowLabel: String?,
    @SerializedName("seat_no")
    val seatNo: Int,
    @SerializedName("display_seat_no")
    val displaySeatNo: Int?,
    @SerializedName("seat_label")
    val seatLabel: String?,
    @SerializedName("seat_key")
    val seatKey: String,
    @SerializedName("seat_type")
    val seatType: String?,
    @SerializedName("seat_variant")
    val seatVariant: String?,
    @SerializedName("seat_group")
    val seatGroup: String?,
    @SerializedName("status")
    val status: String?,
    @SerializedName("is_selectable")
    val isSelectable: Boolean?,
)

data class CreateEventBookingRequestDto(
    @SerializedName("booking_type")
    val bookingType: String,
    @SerializedName("seat_keys")
    val seatKeys: List<String>,
)

data class ReserveEventSeatRequestDto(
    @SerializedName("seat_key")
    val seatKey: String,
    @SerializedName("action")
    val action: String,
)

data class EventBookingDetailsResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: EventBookingDetailsDto?,
    @SerializedName("error")
    val error: String?,
)

data class EventBookingListResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: EventBookingListDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class EventBookingListDataDto(
    @SerializedName("items")
    val items: List<EventBookingDetailsDto>?,
)

data class BasicResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("error")
    val error: String?,
)

data class EventBookingDetailsDto(
    @SerializedName("booking")
    val booking: EventBookingInfoDto?,
    @SerializedName("event")
    val event: EventBookingEventDto?,
    @SerializedName("seats")
    val seats: List<BookedSeatDto>?,
    @SerializedName("tickets")
    val tickets: List<BookedTicketDto>?,
)

data class EventBookingInfoDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("code")
    val code: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("booking_type")
    val bookingType: String,
    @SerializedName("booking_type_label")
    val bookingTypeLabel: String?,
    @SerializedName("seat_summary")
    val seatSummary: String?,
    @SerializedName("total_amount")
    val totalAmount: Double?,
    @SerializedName("created_at")
    val createdAt: String?,
)

data class BookedSeatDto(
    @SerializedName("hall_seat_id")
    val hallSeatId: Long?,
    @SerializedName("seat_key")
    val seatKey: String?,
    @SerializedName("row_no")
    val rowNo: Int?,
    @SerializedName("seat_no")
    val seatNo: Int?,
    @SerializedName("seat_label")
    val seatLabel: String?,
    @SerializedName("seat_variant")
    val seatVariant: String?,
    @SerializedName("seat_group")
    val seatGroup: String?,
)

data class BookedTicketDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("ticket_code")
    val ticketCode: String,
    @SerializedName("qr_payload")
    val qrPayload: String?,
    @SerializedName("label")
    val label: String?,
    @SerializedName("status")
    val status: Int?,
    @SerializedName("is_used")
    val isUsed: Boolean?,
    @SerializedName("used_at")
    val usedAt: String?,
)

data class PreferenceCategoriesResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: PreferenceCategoriesDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class PreferenceCategoriesDataDto(
    @SerializedName("items")
    val items: List<PreferenceCategoryDto>?,
)

data class PreferenceCategoryDto(
    @SerializedName("ID_category")
    val id: Long,
    @SerializedName("Name")
    val name: String,
    @SerializedName("Slug")
    val slug: String,
    @SerializedName("SortOrder")
    val sortOrder: Int?,
)

data class PreferenceListResponseDto(
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("data")
    val data: PreferenceListDataDto?,
    @SerializedName("error")
    val error: String?,
)

data class PreferenceListDataDto(
    @SerializedName("items")
    val items: List<PreferenceDto>?,
)

data class PreferenceDto(
    @SerializedName("ID_preference")
    val id: Long,
    @SerializedName("Title")
    val title: String,
    @SerializedName("Description")
    val description: String?,
    @SerializedName("ExternalPhoto")
    val externalPhoto: String?,
    @SerializedName("LinkUrl")
    val linkUrl: String?,
    @SerializedName("SortOrder")
    val sortOrder: Int?,
    @SerializedName("CreatedAt")
    val createdAt: String?,
    @SerializedName("ID_category")
    val categoryId: Long?,
    @SerializedName("CategoryName")
    val categoryName: String?,
    @SerializedName("CategorySlug")
    val categorySlug: String?,
    @SerializedName("cover_photo")
    val coverPhoto: String?,
    @SerializedName("photos")
    val photos: List<String>?,
)
