package com.transneft.app.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.transneft.app.core.designsystem.theme.appCriticalContainer
import com.transneft.app.core.designsystem.theme.appCriticalText
import com.transneft.app.core.designsystem.theme.appDisabledFill
import com.transneft.app.core.designsystem.theme.appFieldContainer
import com.transneft.app.core.designsystem.theme.appMutedText
import com.transneft.app.core.designsystem.theme.appPageBackgroundBrush
import com.transneft.app.core.designsystem.theme.appSelectedSurface
import com.transneft.app.core.designsystem.theme.appSecondarySurface
import com.transneft.app.core.designsystem.theme.appSeatUnavailable
import com.transneft.app.core.designsystem.theme.appSoftText
import com.transneft.app.feature.home.domain.model.BookedSeat
import com.transneft.app.feature.home.domain.model.BookedTicket
import com.transneft.app.feature.home.domain.model.EventBookingConfirmation
import com.transneft.app.feature.home.domain.model.EventBookingOption
import com.transneft.app.feature.home.domain.model.EventSeatBlock
import com.transneft.app.feature.home.domain.model.EventSeatCell
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

@Composable
fun EventDetailsScreenContent(
    event: EventUi,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EventBookingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(event.id) {
        viewModel.prepare(event.id)
    }

    when (uiState.stage) {
        EventBookingStage.Overview -> EventOverviewPage(
            event = event,
            onBack = onBack,
            onOpenBooking = { viewModel.openBooking(event.id) },
            modifier = modifier
        )

        EventBookingStage.Booking -> EventBookingPage(
            fallbackEvent = event,
            uiState = uiState,
            onBack = { viewModel.backToOverview() },
            onSelectOption = viewModel::selectBookingOption,
            onToggleSeat = viewModel::toggleSeat,
            onRetry = viewModel::retryLoading,
            onSubmit = viewModel::submitBooking,
            modifier = modifier
        )

        EventBookingStage.Ticket -> EventTicketPage(
            confirmation = uiState.bookingConfirmation,
            onBack = { viewModel.backToOverview() },
            onCancelBooking = viewModel::cancelBooking,
            isCancelling = uiState.isCancelling,
            modifier = modifier
        )
    }
}

@Composable
private fun EventOverviewPage(
    event: EventUi,
    onBack: () -> Unit,
    onOpenBooking: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.appPageBackgroundBrush())
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { BackButton(onBack) }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EventImageCarousel(event.imageUrls, event.colors)

                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    CompactInfoPill(
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Event,
                        text = event.dateRange
                    )

                    LightBlock {
                        event.city?.let { MetaRow(Icons.Rounded.Place, it) }
                        event.detailsVenueLabel()?.let { MetaRow(Icons.Rounded.MeetingRoom, it) }
                        MetaRow(Icons.Rounded.Event, event.registrationStatusLabel)
                        event.capacityLabel?.let { MetaRow(Icons.Rounded.ConfirmationNumber, it) }
                    }

                    if (event.registrationStatus == "scheduled" && !event.publicBookingStartsAtLabel.isNullOrBlank()) {
                        LightBlock {
                            MetaRow(Icons.Rounded.Schedule, "Запись откроется ${event.publicBookingStartsAtLabel}")
                        }
                    }

                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.appMutedText
                    )

                    PrimaryButton(
                        title = event.actionLabel,
                        onClick = onOpenBooking,
                        enabled = event.registrationStatus == null || event.registrationStatus == "open"
                    )
                }
            }
        }
    }
}

@Composable
private fun EventBookingPage(
    fallbackEvent: EventUi,
    uiState: EventBookingUiState,
    onBack: () -> Unit,
    onSelectOption: (String) -> Unit,
    onToggleSeat: (String) -> Unit,
    onRetry: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bookingOptions = uiState.bookingOptions
    val event = bookingOptions?.event
    val selectedOption = bookingOptions?.bookingOptions?.firstOrNull { it.key == uiState.selectedBookingOptionKey }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { BackButton(onBack) }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BookingTitleHeader(
                        title = event?.title ?: fallbackEvent.title,
                        date = (event?.date ?: fallbackEvent.date).formatBackendDateTime()
                    )

                    when {
                        uiState.isLoading && bookingOptions == null -> {
                            LoadingBlock("Загружаем схему зала и места.")
                        }

                        bookingOptions == null -> {
                            ErrorBlock(
                                message = uiState.errorMessage ?: "Не удалось получить данные записи.",
                                onRetry = onRetry
                            )
                        }

                        else -> {
                            BookingOptionsRow(
                                options = bookingOptions.bookingOptions,
                                selectedKey = uiState.selectedBookingOptionKey,
                                onSelect = onSelectOption
                            )

                            bookingOptions.seatMap?.let { seatMap ->
                                SelectionHintBlock(
                                    selectedCount = uiState.selectedSeatKeys.size,
                                    requiredCount = selectedOption?.seatCount ?: 0,
                                    selectedSeats = seatMap.cells.filter { uiState.selectedSeatKeys.contains(it.seatKey) }
                                )

                                SeatMapBlock(
                                    hallType = seatMap.hallType,
                                    screenLabel = seatMap.screenLabel,
                                    blocks = seatMap.blocks,
                                    cells = seatMap.cells,
                                    selectedSeatKeys = uiState.selectedSeatKeys.toSet(),
                                    onToggleSeat = onToggleSeat
                                )
                            }

                            if (!uiState.errorMessage.isNullOrBlank()) {
                                ErrorBanner(uiState.errorMessage)
                            }

                            if (bookingOptions.event.registrationStatus == "scheduled" &&
                                !bookingOptions.event.publicBookingStartsAt.isNullOrBlank()
                            ) {
                                LightBlock {
                                    MetaRow(
                                        Icons.Rounded.Schedule,
                                        "Запись откроется ${bookingOptions.event.publicBookingStartsAt.orEmpty().formatBackendDateTime()}"
                                    )
                                }
                            }

                            PrimaryButton(
                                title = if (uiState.isSubmitting) {
                                    if (bookingOptions.event.bookingMode == "application") "Отправляем заявку..."
                                    else "Оформляем запись..."
                                } else {
                                    bookingOptions.event.actionLabel ?: "Подтвердить запись"
                                },
                                enabled = !uiState.isSubmitting && (
                                    bookingOptions.seatMap == null ||
                                        uiState.selectedSeatKeys.size == (selectedOption?.seatCount ?: 0)
                                    ) && bookingOptions.event.registrationStatus != "scheduled",
                                onClick = onSubmit
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventTicketPage(
    confirmation: EventBookingConfirmation?,
    onBack: () -> Unit,
    onCancelBooking: () -> Unit,
    isCancelling: Boolean,
    modifier: Modifier = Modifier,
) {
    if (confirmation == null) {
        ErrorBlock(
            message = "Данные записи пока недоступны. Попробуйте оформить её ещё раз.",
            onRetry = onBack,
            modifier = modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { BackButton(onBack) }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = confirmation.event.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 26.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    CompactMetaBlock(
                        date = confirmation.event.date,
                        location = confirmation.event.place,
                        priceLabel = confirmation.booking.totalAmount.toRubles(),
                        bookingCode = confirmation.booking.code,
                        seatsSummary = confirmation.booking.seatSummary,
                        bookingStatus = confirmation.booking.status.toBookingStatusLabel(),
                        createdAt = confirmation.booking.createdAt?.formatBackendDateTime()
                    )

                    if (confirmation.tickets.isNotEmpty()) {
                        TicketListBlock(confirmation.tickets)
                    }

                    if (confirmation.seats.isNotEmpty()) {
                        BookedSeatsBlock(confirmation.seats)
                    }

                    PrimaryButton(
                        title = if (isCancelling) "Отменяем запись..." else "Отменить запись",
                        onClick = onCancelBooking,
                        enabled = !isCancelling
                    )
                }
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun CompactMetaBlock(
    date: String,
    location: String,
    priceLabel: String?,
    bookingCode: String? = null,
    seatsSummary: String? = null,
    bookingStatus: String? = null,
    createdAt: String? = null,
) {
    LightBlock {
        MetaRow(Icons.Rounded.Event, date)
        MetaRow(Icons.Rounded.LocationOn, location)
        priceLabel?.let { MetaRow(Icons.Rounded.ConfirmationNumber, it) }
        bookingCode?.let { MetaRow(Icons.Rounded.ConfirmationNumber, "Код записи: $it") }
        seatsSummary?.takeIf { it.isNotBlank() }?.let { MetaRow(Icons.Rounded.MeetingRoom, it) }
        bookingStatus?.let { MetaRow(Icons.Rounded.Schedule, it) }
        createdAt?.let { MetaRow(Icons.Rounded.Event, "Оформлено: $it") }
    }
}

@Composable
private fun SmallTag(text: String) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.appSelectedSurface
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
            color = colorScheme.primary
        )
    }
}

@Composable
private fun CompactInfoPill(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.appSecondarySurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorScheme.appSoftText,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 17.sp),
                color = colorScheme.appMutedText
            )
        }
    }
}

@Composable
private fun BookingOptionsRow(
    options: List<EventBookingOption>,
    selectedKey: String?,
    onSelect: (String) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { option ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selectedKey == option.key) colorScheme.primary else colorScheme.appSecondarySurface,
                modifier = Modifier.clickable { onSelect(option.key) }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                        color = if (selectedKey == option.key) colorScheme.onPrimary else colorScheme.primary
                    )
                    Text(
                        text = option.seatCount.seatCountLabel(),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = if (selectedKey == option.key) colorScheme.onPrimary.copy(alpha = 0.8f) else colorScheme.appMutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingTitleHeader(
    title: String,
    date: String,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.width(96.dp),
            shape = RoundedCornerShape(16.dp),
            color = colorScheme.appSelectedSurface,
        ) {
            Text(
                text = date,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = colorScheme.primary,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 25.sp),
            color = colorScheme.onSurface,
        )
    }
}

private fun Int.seatCountLabel(): String {
    val count = coerceAtLeast(1)
    val suffix = when {
        count % 10 == 1 && count % 100 != 11 -> "место"
        count % 10 in 2..4 && count % 100 !in 12..14 -> "места"
        else -> "мест"
    }
    return "$count $suffix"
}

@Composable
private fun SelectionHintBlock(
    selectedCount: Int,
    requiredCount: Int,
    selectedSeats: List<EventSeatCell>,
) {
    val colorScheme = MaterialTheme.colorScheme
    LightBlock {
        Text(
            text = if (selectedSeats.isEmpty()) {
                "Выбрано $selectedCount из $requiredCount. Нажмите на места на схеме."
            } else {
                "Выбрано $selectedCount из $requiredCount: " +
                    selectedSeats.joinToString(" • ") { it.compactSeatLabel() }
            },
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = colorScheme.appMutedText
        )
    }
}

@Composable
private fun SeatMapBlock(
    hallType: String?,
    screenLabel: String,
    blocks: List<EventSeatBlock>,
    cells: List<EventSeatCell>,
    selectedSeatKeys: Set<String>,
    onToggleSeat: (String) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val blockDefinitions = blocks.ifEmpty {
        cells
            .groupBy { it.blockSlug }
            .map { (slug, blockCells) ->
                val first = blockCells.minWithOrNull(compareBy<EventSeatCell> { it.sortOrder }.thenBy { it.displayRowNo }.thenBy { it.displaySeatNo })
                EventSeatBlock(
                    title = first?.blockName ?: "Зал",
                    slug = slug,
                    blockType = first?.blockType,
                    placement = first?.placement,
                    rowsCount = blockCells.maxOfOrNull { it.displayRowNo } ?: 0,
                    seatsPerRow = blockCells.maxOfOrNull { it.displaySeatNo } ?: 0,
                    sortOrder = first?.sortOrder ?: 0,
                )
            }
    }.sortedWith(compareBy<EventSeatBlock> { it.sortOrder }.thenBy { it.slug })
    val isTheatre = hallType.equals("theatre", ignoreCase = true)

    LightBlock(framed = !isTheatre) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            shape = RoundedCornerShape(16.dp),
            color = colorScheme.appFieldContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = screenLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                    color = colorScheme.primary
                )
            }
        }

        if (isTheatre) {
            TheatreSeatMap(
                screenLabel = screenLabel,
                blocks = blockDefinitions,
                cells = cells,
                selectedSeatKeys = selectedSeatKeys,
                onToggleSeat = onToggleSeat,
            )
        } else {
            Column(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                blockDefinitions.forEach { block ->
                    SeatBlockCluster(
                        block = block,
                        blockCells = cells.filter { it.blockSlug == block.slug },
                        selectedSeatKeys = selectedSeatKeys,
                        onToggleSeat = onToggleSeat,
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SeatLegend("Свободно", colorScheme.appFieldContainer, colorScheme.primary.copy(alpha = 0.2f))
            SeatLegend("Выбрано", colorScheme.primary, colorScheme.primary)
            SeatLegend("Занято", colorScheme.appSeatUnavailable, Color.Transparent)
        }
    }
}

private data class TheatreZone(
    val key: String,
    val title: String,
    val placements: List<String>,
)

@Composable
private fun TheatreSeatMap(
    screenLabel: String,
    blocks: List<EventSeatBlock>,
    cells: List<EventSeatCell>,
    selectedSeatKeys: Set<String>,
    onToggleSeat: (String) -> Unit,
) {
    val theatreBlocksByPlacement = blocks
        .filter { block -> cells.any { it.blockSlug == block.slug } }
        .groupBy { it.placement.orEmpty() }

    Column(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .width(1180.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        TheatreStage(screenLabel)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            TheatrePlacementColumn(
                placements = listOf("front_left", "between_front_main_left"),
                width = 170.dp,
                blocksByPlacement = theatreBlocksByPlacement,
                cells = cells,
                selectedSeatKeys = selectedSeatKeys,
                onToggleSeat = onToggleSeat,
                compactRows = true,
            )

            Column(
                modifier = Modifier.width(760.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                TheatrePlacementRow(
                    placements = listOf("front_center"),
                    blocksByPlacement = theatreBlocksByPlacement,
                    cells = cells,
                    selectedSeatKeys = selectedSeatKeys,
                    onToggleSeat = onToggleSeat,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    TheatrePlacementColumn(
                        placements = listOf("main_center_left"),
                        width = 365.dp,
                        blocksByPlacement = theatreBlocksByPlacement,
                        cells = cells,
                        selectedSeatKeys = selectedSeatKeys,
                        onToggleSeat = onToggleSeat,
                    )
                    TheatrePlacementColumn(
                        placements = listOf("main_center_right"),
                        width = 365.dp,
                        blocksByPlacement = theatreBlocksByPlacement,
                        cells = cells,
                        selectedSeatKeys = selectedSeatKeys,
                        onToggleSeat = onToggleSeat,
                    )
                }
                TheatrePlacementColumn(
                    placements = listOf("rear_center"),
                    width = 760.dp,
                    blocksByPlacement = theatreBlocksByPlacement,
                    cells = cells,
                    selectedSeatKeys = selectedSeatKeys,
                    onToggleSeat = onToggleSeat,
                )
            }

            TheatrePlacementColumn(
                placements = listOf("front_right", "between_front_main_right"),
                width = 170.dp,
                blocksByPlacement = theatreBlocksByPlacement,
                cells = cells,
                selectedSeatKeys = selectedSeatKeys,
                onToggleSeat = onToggleSeat,
                compactRows = true,
            )
        }

        val knownPlacements = setOf(
            "front_left",
            "between_front_main_left",
            "front_center",
            "main_center_left",
            "main_center_right",
            "rear_center",
            "front_right",
            "between_front_main_right",
        )
        val placedSlugs = theatreBlocksByPlacement
            .filterKeys { it in knownPlacements }
            .values
            .flatten()
            .mapTo(mutableSetOf()) { it.slug }
        blocks
            .filter { it.slug !in placedSlugs && cells.any { cell -> cell.blockSlug == it.slug } }
            .forEach { block ->
                SeatBlockCluster(
                    block = block,
                    blockCells = cells.filter { it.blockSlug == block.slug },
                    selectedSeatKeys = selectedSeatKeys,
                    onToggleSeat = onToggleSeat,
                    denseSeats = true,
                )
            }
    }
    return

    val zones = remember(blocks) {
        listOf(
            TheatreZone("parter", "Партер", listOf("front_center")),
            TheatreZone("mezzanine", "Бельэтаж", listOf("front_left", "main_center_left", "main_center_right", "front_right")),
            TheatreZone("balcony", "Балкон", listOf("between_front_main_left", "rear_center", "between_front_main_right")),
        ).filter { zone ->
            blocks.any { block -> block.placement in zone.placements && cells.any { it.blockSlug == block.slug } }
        }
    }
    var selectedZoneKey by remember(zones) { mutableStateOf(zones.firstOrNull()?.key.orEmpty()) }
    val selectedZone = zones.firstOrNull { it.key == selectedZoneKey } ?: zones.firstOrNull()
    val blocksByPlacement = blocks
        .filter { block -> cells.any { it.blockSlug == block.slug } }
        .groupBy { it.placement.orEmpty() }
    val zonePlacements = selectedZone?.placements
        ?.filter { placement -> blocksByPlacement[placement].orEmpty().isNotEmpty() }
        .orEmpty()
    var selectedPlacement by remember(selectedZone?.key, zonePlacements) {
        mutableStateOf(zonePlacements.firstOrNull())
    }
    val visiblePlacements = when {
        selectedZone == null -> emptyList()
        selectedZone.key == "parter" -> zonePlacements
        else -> listOfNotNull(selectedPlacement)
    }

    if (zones.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            zones.forEach { zone ->
                TheatreZoneChip(
                    title = zone.title,
                    freeCount = zone.freeSeatCount(blocks, cells),
                    isSelected = zone.key == selectedZone?.key,
                    onClick = { selectedZoneKey = zone.key },
                )
            }
        }
        Text(
            text = "Выберите сектор, затем место на схеме. Так карта не перегружает экран.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = MaterialTheme.colorScheme.appMutedText,
        )
    }

    if (selectedZone?.key != "parter" && zonePlacements.size > 1) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            zonePlacements.forEach { placement ->
                TheatreSubZoneChip(
                    title = placement.theatrePlacementTitle(),
                    freeCount = placement.freeSeatCount(blocksByPlacement, cells),
                    isSelected = placement == selectedPlacement,
                    onClick = { selectedPlacement = placement },
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .width(selectedZone?.mapWidthDp(selectedPlacement) ?: 700.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (visiblePlacements.isNotEmpty()) {
            TheatrePlacementRow(
                placements = visiblePlacements,
                blocksByPlacement = blocksByPlacement,
                cells = cells,
                selectedSeatKeys = selectedSeatKeys,
                onToggleSeat = onToggleSeat,
            )
        }

        val placedSlugs = blocksByPlacement
            .filterKeys { it in zones.flatMap { zone -> zone.placements } }
            .values
            .flatten()
            .mapTo(mutableSetOf()) { it.slug }
        blocks
            .filter { it.slug !in placedSlugs && cells.any { cell -> cell.blockSlug == it.slug } }
            .forEach { block ->
                SeatBlockCluster(
                    block = block,
                    blockCells = cells.filter { it.blockSlug == block.slug },
                    selectedSeatKeys = selectedSeatKeys,
                    onToggleSeat = onToggleSeat,
                    denseSeats = true,
                )
            }
    }
}

@Composable
private fun TheatreStage(screenLabel: String) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(colorScheme.appFieldContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = screenLabel,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
            color = colorScheme.appMutedText,
        )
    }
}

@Composable
private fun TheatrePlacementColumn(
    placements: List<String>,
    width: androidx.compose.ui.unit.Dp,
    blocksByPlacement: Map<String, List<EventSeatBlock>>,
    cells: List<EventSeatCell>,
    selectedSeatKeys: Set<String>,
    onToggleSeat: (String) -> Unit,
    compactRows: Boolean = false,
) {
    Column(
        modifier = Modifier.width(width),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        TheatrePlacementRow(
            placements = placements,
            blocksByPlacement = blocksByPlacement,
            cells = cells,
            selectedSeatKeys = selectedSeatKeys,
            onToggleSeat = onToggleSeat,
            compactRows = compactRows,
        )
    }
}

@Composable
private fun TheatreZoneChip(
    title: String,
    freeCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = shape,
        color = if (isSelected) colorScheme.primary else colorScheme.appFieldContainer,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) colorScheme.primary else colorScheme.primary.copy(alpha = 0.18f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                color = if (isSelected) colorScheme.onPrimary else colorScheme.primary,
            )
            Text(
                text = "$freeCount свободно",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (isSelected) colorScheme.onPrimary.copy(alpha = 0.78f) else colorScheme.appMutedText,
            )
        }
    }
}

@Composable
private fun TheatreSubZoneChip(
    title: String,
    freeCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) colorScheme.primary.copy(alpha = 0.18f) else colorScheme.appFieldContainer,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) colorScheme.primary.copy(alpha = 0.55f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = colorScheme.primary,
            )
            Text(
                text = freeCount.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = colorScheme.appMutedText,
            )
        }
    }
}

private fun TheatreZone.freeSeatCount(
    blocks: List<EventSeatBlock>,
    cells: List<EventSeatCell>,
): Int {
    val slugs = blocks.filter { it.placement in placements }.mapTo(mutableSetOf()) { it.slug }
    return cells.count { it.blockSlug in slugs && it.status == "available" }
}

private fun String.freeSeatCount(
    blocksByPlacement: Map<String, List<EventSeatBlock>>,
    cells: List<EventSeatCell>,
): Int {
    val slugs = blocksByPlacement[this].orEmpty().mapTo(mutableSetOf()) { it.slug }
    return cells.count { it.blockSlug in slugs && it.status == "available" }
}

private fun String.theatrePlacementTitle(): String = when (this) {
    "front_left", "between_front_main_left" -> "Слева"
    "front_right", "between_front_main_right" -> "Справа"
    "main_center_left" -> "Центр слева"
    "main_center_right" -> "Центр справа"
    "rear_center", "front_center" -> "Центр"
    else -> "Сектор"
}

private fun TheatreZone.mapWidthDp(selectedPlacement: String?) = when (key) {
    "parter" -> 700.dp
    "mezzanine" -> selectedPlacement?.theatrePlacementWidthDp() ?: 430.dp
    "balcony" -> selectedPlacement?.theatrePlacementWidthDp() ?: 430.dp
    else -> 680.dp
}

private fun String.theatrePlacementWidthDp() = when (this) {
    "front_left", "front_right", "between_front_main_left", "between_front_main_right" -> 180.dp
    "main_center_left", "main_center_right", "rear_center" -> 430.dp
    else -> 430.dp
}

@Composable
private fun TheatrePlacementRow(
    placements: List<String>,
    blocksByPlacement: Map<String, List<EventSeatBlock>>,
    cells: List<EventSeatCell>,
    selectedSeatKeys: Set<String>,
    onToggleSeat: (String) -> Unit,
    compactRows: Boolean = false,
) {
    val rowBlocks = placements.flatMap { placement ->
        blocksByPlacement[placement].orEmpty().sortedWith(compareBy<EventSeatBlock> { it.sortOrder }.thenBy { it.slug })
    }
    if (rowBlocks.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        rowBlocks.forEach { block ->
            SeatBlockCluster(
                block = block,
                blockCells = cells.filter { it.blockSlug == block.slug },
                selectedSeatKeys = selectedSeatKeys,
                onToggleSeat = onToggleSeat,
                compactRows = compactRows || block.seatsPerRow <= 2,
                denseSeats = true,
                showRowLabels = block.shouldShowTheatreRowLabels(),
            )
        }
    }
}

@Composable
private fun SeatBlockCluster(
    block: EventSeatBlock,
    blockCells: List<EventSeatCell>,
    selectedSeatKeys: Set<String>,
    onToggleSeat: (String) -> Unit,
    compactRows: Boolean = false,
    denseSeats: Boolean = false,
    showRowLabels: Boolean = true,
) {
    if (blockCells.isEmpty()) return

    val colorScheme = MaterialTheme.colorScheme
    val rowGap = when {
        denseSeats -> 3.dp
        compactRows -> 4.dp
        else -> 6.dp
    }
    val titleWidth = when {
        compactRows -> 86.dp
        denseSeats -> 180.dp
        else -> 140.dp
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (denseSeats) 4.dp else 6.dp),
    ) {
        Text(
            text = block.title,
            modifier = Modifier.width(titleWidth),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = if (denseSeats) 10.sp else 12.sp),
            color = colorScheme.appMutedText,
            textAlign = TextAlign.Center,
        )
            blockCells
                .sortedWith(compareBy<EventSeatCell> { it.displayRowNo }.thenBy { it.displaySeatNo })
                .groupBy { it.displayRowNo }
                .toSortedMap()
                .filterValues { rowCells -> rowCells.any { it.status != "hidden" } }
                .forEach { (_, rowCells) ->
                    val rowLabel = rowCells.firstOrNull { it.status != "hidden" }?.rowLabel
                        ?: rowCells.firstOrNull()?.rowLabel.orEmpty()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(rowGap)
                ) {
                    if (showRowLabels) {
                        RowBadge(
                            label = rowLabel.compactTheatreRowLabel(block.title),
                            compact = denseSeats || compactRows,
                        )
                    }
                    rowCells.sortedBy { it.displaySeatNo }.forEach { cell ->
                        SeatChip(
                            cell = cell,
                            isSelected = selectedSeatKeys.contains(cell.seatKey),
                            onClick = { onToggleSeat(cell.seatKey) },
                            dense = denseSeats,
                        )
                    }
                    if (showRowLabels && !compactRows && !denseSeats) {
                        RowBadge(rowLabel.compactTheatreRowLabel(block.title))
                    }
                }
            }
    }
}

@Composable
private fun SeatChip(
    cell: EventSeatCell,
    isSelected: Boolean,
    onClick: () -> Unit,
    dense: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isSofa = cell.seatVariant.equals("sofa", true)
    val shape = RoundedCornerShape(
        when {
            dense && isSofa -> 8.dp
            dense -> 6.dp
            isSofa -> 10.dp
            else -> 7.dp
        }
    )
    val width = when {
        dense && isSofa -> 24.dp
        dense -> 17.dp
        isSofa -> 30.dp
        else -> 22.dp
    }
    val height = if (dense) 18.dp else 22.dp

    if (cell.status == "hidden") {
        Spacer(modifier = Modifier.size(width, height))
        return
    }

    val background = when {
        isSelected -> colorScheme.primary
        cell.status == "available" -> colorScheme.appFieldContainer
        else -> colorScheme.appSeatUnavailable
    }

    val borderColor = when {
        isSelected -> colorScheme.primary
        cell.status == "available" -> colorScheme.primary.copy(alpha = 0.2f)
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = cell.isSelectable, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = cell.seatLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (dense) 7.sp else 9.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = if (isSelected) colorScheme.onPrimary else colorScheme.primary,
            textAlign = TextAlign.Center
        )
    }
}

private fun String.compactTheatreRowLabel(blockTitle: String): String {
    val normalizedTitle = blockTitle.trim()
    val normalizedLabel = trim()
    val compact = when {
        normalizedTitle.isNotEmpty() && normalizedLabel.startsWith(normalizedTitle, ignoreCase = true) ->
            normalizedLabel.removePrefix(normalizedTitle).trim().ifBlank { normalizedLabel }
        normalizedLabel.startsWith("Балкон слева ", ignoreCase = true) ->
            normalizedLabel.removePrefix("Балкон слева ").trim()
        normalizedLabel.startsWith("Балкон справа ", ignoreCase = true) ->
            normalizedLabel.removePrefix("Балкон справа ").trim()
        normalizedLabel.startsWith("Бельэтаж-слева ", ignoreCase = true) ->
            normalizedLabel.removePrefix("Бельэтаж-слева ").trim()
        normalizedLabel.startsWith("Бельэтаж-справа ", ignoreCase = true) ->
            normalizedLabel.removePrefix("Бельэтаж-справа ").trim()
        else -> normalizedLabel
    }
    return if (compact.matches(Regex("\\d+"))) "$compact ряд" else compact
}

private fun EventSeatBlock.shouldShowTheatreRowLabels(): Boolean =
    !blockType.equals("mezzanine", ignoreCase = true) ||
        seatsPerRow <= 2 ||
        rowsCount > 8

@Composable
private fun TicketListBlock(
    tickets: List<BookedTicket>,
) {
    LightBlock {
        tickets.forEach { ticket ->
            CompactTicketRow(
                title = ticket.label ?: "Электронный билет",
                code = ticket.ticketCode,
                status = ticket.ticketStatusLabel(),
                qrPayload = ticket.qrPayload,
            )
        }
    }
}

@Composable
private fun BookedSeatsBlock(
    seats: List<BookedSeat>,
) {
    LightBlock {
        Text(
            text = "Выбранные места",
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
        seats.forEach { seat ->
            Text(
                text = seat.compactSeatLabel(),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.appMutedText
            )
        }
    }
}

@Composable
private fun CompactTicketRow(
    title: String,
    code: String,
    status: String,
    qrPayload: String?,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
            color = colorScheme.onSurface
        )
        Text(
            text = code,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = colorScheme.appMutedText
        )
        Text(
            text = status,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = colorScheme.appMutedText
        )
        qrPayload?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = "QR: $it",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = colorScheme.appSoftText
            )
        }
    }
}

@Composable
private fun LightBlock(
    framed: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = if (framed) RoundedCornerShape(16.dp) else RoundedCornerShape(0.dp),
        color = if (framed) colorScheme.appSecondarySurface else Color.Transparent
    ) {
        Column(
            modifier = Modifier.padding(if (framed) 12.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun PrimaryButton(
    title: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (enabled) colorScheme.primary else colorScheme.appDisabledFill
    ) {
        Box(
            modifier = Modifier.padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = colorScheme.onPrimary
            )
        }
    }
}

private fun String.formatBackendDateTime(): String {
    val input = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    val output = DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale("ru"))
    return try {
        LocalDateTime.parse(this, input).format(output)
    } catch (_: DateTimeParseException) {
        this
    }
}

private fun String.toBookingStatusLabel(): String = when (lowercase()) {
    "confirmed" -> "Бронь подтверждена"
    "pending" -> "Заявка ожидает подтверждения"
    "cancelled" -> "Запись отменена"
    else -> "Статус записи: $this"
}

private fun EventUi.detailsVenueLabel(): String? {
    val genericLocation = "Место уточняется"
    return listOf(venueName, meetingPoint, location)
        .mapNotNull { it?.trim()?.takeIf { value -> value.isNotBlank() } }
        .firstOrNull { value ->
            !value.equals(genericLocation, ignoreCase = true) &&
                !value.equals(city.orEmpty(), ignoreCase = true)
        }
}

private fun BookedTicket.ticketStatusLabel(): String = when {
    isUsed -> usedAt?.formatBackendDateTime()?.let { "Билет использован: $it" } ?: "Билет использован"
    status == 1 -> "Билет активен"
    status == 0 -> "Билет неактивен"
    else -> "Статус билета уточняется"
}

private fun EventSeatCell.compactSeatLabel(): String =
    listOfNotNull(
        "ряд $rowLabel",
        "место $seatLabel",
        seatGroup?.takeIf { it.isNotBlank() }
    ).joinToString(", ")

private fun BookedSeat.compactSeatLabel(): String =
    listOfNotNull(
        rowNo?.let { "ряд $it" },
        seatLabel?.takeIf { it.isNotBlank() }?.let { "место $it" } ?: seatNo?.let { "место $it" },
        seatGroup?.takeIf { it.isNotBlank() }
    ).ifEmpty {
        listOf(seatKey)
    }.joinToString(", ")

@Composable
private fun MetaRow(icon: ImageVector, text: String) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colorScheme.appSoftText,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = colorScheme.appMutedText
        )
    }
}

@Composable
private fun EventImageCarousel(
    imageUrls: List<String>,
    fallbackColors: List<Color>,
) {
    val pagerImages = imageUrls.filter { it.isNotBlank() }
    val pagerState = rememberPagerState(pageCount = { maxOf(pagerImages.size, 1) })

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        if (pagerImages.isNotEmpty()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                EventImage(pagerImages[page], fallbackColors, Modifier.fillMaxSize())
            }
        } else {
            EventImage(null, fallbackColors, Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun EventImage(
    imageUrl: String?,
    fallbackColors: List<Color>,
    modifier: Modifier = Modifier,
) {
    if (imageUrl.isNullOrBlank()) {
        Box(modifier = modifier.background(Brush.linearGradient(fallbackColors)))
        return
    }

    AsyncImage(
        model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun RowBadge(
    label: String,
    compact: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(if (compact) 8.dp else 10.dp),
        color = colorScheme.appFieldContainer
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 8.dp,
                vertical = if (compact) 2.dp else 4.dp,
            ),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = if (compact) 8.sp else 11.sp),
            color = colorScheme.appMutedText
        )
    }
}

@Composable
private fun SeatLegend(
    title: String,
    fill: Color,
    border: Color,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(fill)
                .border(1.dp, border, RoundedCornerShape(6.dp))
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = colorScheme.appMutedText
        )
    }
}

@Composable
private fun LoadingBlock(message: String) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            strokeWidth = 2.5.dp,
            color = colorScheme.primary,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
            color = colorScheme.appMutedText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ErrorBlock(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(modifier = modifier) {
        LightBlock {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = colorScheme.appMutedText
            )
            PrimaryButton(
                title = "Повторить",
                onClick = onRetry
            )
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.appCriticalContainer
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = colorScheme.appCriticalText
        )
    }
}

private fun Double.toRubles(): String = String.format("%.0f ₽", this)
