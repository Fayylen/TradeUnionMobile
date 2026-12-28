package com.transneft.app.feature.home.domain.model

data class PersonalData(
    val fullName: String,
    val login: String,
    val email: String,
    val branch: String?,
    val employeeNumber: String?,
    val unionJoinDate: String?,
    val avatarUrl: String?,
)

data class HomeNews(
    val id: Long,
    val title: String,
    val summary: String?,
    val content: String?,
    val createdAt: String?,
    val imageUrl: String?,
    val audience: String?,
)

data class HomeNewsDetails(
    val id: Long,
    val title: String,
    val content: String,
    val createdAt: String?,
    val imageUrls: List<String>,
    val audience: String?,
)

data class ActivityKnowledgeItem(
    val id: Long,
    val title: String,
    val content: String?,
    val createdAt: String?,
    val parentId: Long?,
    val blocks: List<ActivityKnowledgeBlock> = emptyList(),
)

data class ActivityKnowledgeBlock(
    val type: String,
    val text: String? = null,
    val label: String? = null,
    val url: String? = null,
    val fileName: String? = null,
)

data class HomeEvent(
    val id: Long,
    val title: String,
    val slug: String?,
    val categorySlug: String?,
    val date: String,
    val endDate: String?,
    val place: String,
    val city: String?,
    val venueName: String?,
    val venueAddress: String?,
    val meetingPoint: String?,
    val shortDescription: String?,
    val fullDescription: String?,
    val images: List<String>,
    val ticketPrice: Double?,
    val capacity: Int?,
    val bookingType: String?,
    val hallId: Long?,
    val featured: Boolean,
    val sortOrder: Int?,
    val status: Int?,
    val createdAt: String?,
    val bookingMode: String?,
    val actionLabel: String?,
    val registrationStatus: String?,
    val publicBookingStartsAt: String?,
)

data class EventBookingEvent(
    val id: Long,
    val title: String,
    val categorySlug: String?,
    val date: String,
    val place: String,
    val bookingType: String?,
    val ticketPrice: Double?,
    val hallId: Long?,
    val images: List<String>,
    val bookingMode: String?,
    val actionLabel: String?,
    val registrationStatus: String?,
    val publicBookingStartsAt: String?,
)

data class EventBookingOption(
    val key: String,
    val label: String,
    val seatCount: Int,
)

data class EventSeatCell(
    val id: Long?,
    val hallId: Long?,
    val blockSlug: String,
    val blockName: String,
    val blockType: String?,
    val placement: String?,
    val sortOrder: Int,
    val rowNo: Int,
    val displayRowNo: Int,
    val rowLabel: String,
    val seatNo: Int,
    val displaySeatNo: Int,
    val seatLabel: String,
    val seatKey: String,
    val seatType: String,
    val seatVariant: String,
    val seatGroup: String?,
    val status: String,
    val isSelectable: Boolean,
)

data class EventSeatBlock(
    val title: String,
    val slug: String,
    val blockType: String?,
    val placement: String?,
    val rowsCount: Int,
    val seatsPerRow: Int,
    val sortOrder: Int,
)

data class EventSeatMap(
    val id: Long,
    val name: String,
    val hallType: String?,
    val screenLabel: String,
    val rowsCount: Int,
    val seatsPerRow: Int,
    val blocks: List<EventSeatBlock>,
    val cells: List<EventSeatCell>,
)

data class EventBookingOptions(
    val event: EventBookingEvent,
    val bookingOptions: List<EventBookingOption>,
    val seatMap: EventSeatMap?,
    val activeBooking: EventBookingConfirmation?,
)

data class EventBookingInfo(
    val id: Long,
    val code: String,
    val status: String,
    val bookingType: String,
    val bookingTypeLabel: String,
    val seatSummary: String?,
    val totalAmount: Double,
    val createdAt: String?,
)

data class BookedSeat(
    val hallSeatId: Long?,
    val seatKey: String,
    val rowNo: Int?,
    val seatNo: Int?,
    val seatLabel: String?,
    val seatVariant: String?,
    val seatGroup: String?,
)

data class BookedTicket(
    val id: Long,
    val ticketCode: String,
    val qrPayload: String?,
    val label: String?,
    val status: Int?,
    val isUsed: Boolean,
    val usedAt: String?,
)

data class EventBookingConfirmation(
    val booking: EventBookingInfo,
    val event: EventBookingEvent,
    val seats: List<BookedSeat>,
    val tickets: List<BookedTicket>,
)

data class PreferenceCategory(
    val id: Long,
    val name: String,
    val slug: String,
    val sortOrder: Int?,
)

data class AppealType(
    val key: String,
    val label: String,
)

data class AppealItem(
    val id: Long,
    val subject: String,
    val type: String,
    val typeLabel: String,
    val message: String,
    val status: String,
    val response: String?,
    val responseDate: String?,
    val expectedResponseDate: String?,
    val isAnonymous: Boolean,
    val createdAt: String?,
)

data class PreferenceItem(
    val id: Long,
    val title: String,
    val description: String?,
    val categoryId: Long?,
    val categoryName: String?,
    val categorySlug: String?,
    val linkUrl: String?,
    val sortOrder: Int?,
    val createdAt: String?,
    val imageUrl: String?,
    val imageUrls: List<String>,
)
