package com.transneft.app.feature.home.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebChromeClient
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.transneft.app.BuildConfig
import com.transneft.app.R
import com.transneft.app.core.designsystem.theme.appChromeBorder
import com.transneft.app.core.designsystem.theme.appChromeBrush
import com.transneft.app.core.designsystem.theme.appCriticalContainer
import com.transneft.app.core.designsystem.theme.appCriticalText
import com.transneft.app.core.designsystem.theme.appDisabledFill
import com.transneft.app.core.designsystem.theme.appFieldContainer
import com.transneft.app.core.designsystem.theme.appLogoPlateBrush
import com.transneft.app.core.designsystem.theme.appMutedText
import com.transneft.app.core.designsystem.theme.appPageBackgroundBrush
import com.transneft.app.core.designsystem.theme.appSecondarySurface
import com.transneft.app.core.designsystem.theme.appSelectedChromeBrush
import com.transneft.app.core.designsystem.theme.appSelectedSurface
import com.transneft.app.core.designsystem.theme.appSoftText
import com.transneft.app.core.designsystem.theme.appSuccessContainer
import com.transneft.app.core.designsystem.theme.appSuccessText
import com.transneft.app.core.designsystem.theme.isDarkAppTheme
import com.transneft.app.feature.activity.presentation.ActivityTabContent
import com.transneft.app.feature.home.domain.model.ActivityKnowledgeBlock
import com.transneft.app.feature.home.domain.model.BookedSeat
import com.transneft.app.feature.home.domain.model.BookedTicket
import com.transneft.app.feature.home.domain.model.EventBookingConfirmation
import java.net.URI
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    isAuthorized: Boolean,
    profileContentUiState: ProfileContentUiState,
    onRetryProfileContent: () -> Unit,
    onSubmitAppeal: (String, String, String, Boolean) -> Unit,
    onDismissAppealMessage: () -> Unit,
    onLogout: () -> Unit,
    onOpenLogin: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenNews: (String) -> Unit,
    onOpenActivity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.News) }
    var profileExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedProfileSection by rememberSaveable { mutableStateOf<ProfileSection?>(null) }
    var selectedEventId by rememberSaveable { mutableStateOf<String?>(null) }
    val homeBackStack = remember { mutableStateListOf<HomeBackEntry>() }
    val dismissInteractionSource = MutableInteractionSource()

    fun currentBackEntry(): HomeBackEntry = HomeBackEntry(
        tab = selectedTab,
        profileSection = selectedProfileSection,
        eventId = selectedEventId,
    )

    fun navigateHome(
        tab: HomeTab,
        profileSection: ProfileSection? = null,
        eventId: String? = null,
    ) {
        val currentEntry = currentBackEntry()
        val nextEntry = HomeBackEntry(tab, profileSection, eventId)
        if (currentEntry != nextEntry) {
            homeBackStack.add(currentEntry)
        }
        profileExpanded = false
        selectedTab = tab
        selectedProfileSection = profileSection
        selectedEventId = eventId
    }

    fun restoreBackEntry(entry: HomeBackEntry) {
        profileExpanded = false
        selectedTab = entry.tab
        selectedProfileSection = entry.profileSection
        selectedEventId = entry.eventId
    }

    LaunchedEffect(isAuthorized) {
        homeBackStack.clear()
        if (!isAuthorized) {
            selectedTab = HomeTab.News
            profileExpanded = false
            selectedProfileSection = null
            selectedEventId = null
        }
    }

    BackHandler(enabled = profileExpanded || homeBackStack.isNotEmpty()) {
        if (profileExpanded) {
            profileExpanded = false
        } else {
            restoreBackEntry(homeBackStack.removeAt(homeBackStack.lastIndex))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.appPageBackgroundBrush())
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!(selectedTab == HomeTab.Profile && selectedProfileSection == ProfileSection.Events && selectedEventId != null)) {
                HomeTopHeader(
                    title = homeTitle(
                        tab = selectedTab,
                        profileSection = selectedProfileSection
                    )
                )
            }

            when (selectedTab) {
                HomeTab.News -> NewsTabContent(
                    isAuthorized = isAuthorized,
                    uiState = profileContentUiState,
                    onRetry = onRetryProfileContent,
                    onOpenNews = {
                        profileExpanded = false
                        onOpenNews(it)
                    },
                    modifier = Modifier.weight(1f)
                )
                HomeTab.Activity -> ActivityTabContent(
                    items = profileContentUiState.activityItems,
                    isLoading = profileContentUiState.isLoading,
                    errorMessage = profileContentUiState.activityErrorMessage,
                    onRetry = onRetryProfileContent,
                    onOpenActivity = {
                        profileExpanded = false
                        onOpenActivity(it)
                    },
                    modifier = Modifier.weight(1f)
                )
                HomeTab.About -> AboutTabContent(
                    uiState = profileContentUiState,
                    onSubmitAppeal = onSubmitAppeal,
                    onDismissMessage = onDismissAppealMessage,
                    modifier = Modifier.weight(1f)
                )
                HomeTab.Profile -> ProfileTabContent(
                    selectedSection = selectedProfileSection,
                    uiState = profileContentUiState,
                    onRetry = onRetryProfileContent,
                    onSubmitAppeal = onSubmitAppeal,
                    onDismissAppealMessage = onDismissAppealMessage,
                    onLogout = onLogout,
                    selectedEventId = selectedEventId,
                    onSelectedEventChange = { eventId ->
                        if (eventId == null) {
                            selectedEventId = null
                        } else {
                            navigateHome(
                                tab = HomeTab.Profile,
                                profileSection = ProfileSection.Events,
                                eventId = eventId
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (profileExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = dismissInteractionSource,
                        indication = null
                    ) { profileExpanded = false }
            )
        }

        BottomBar(
            selectedTab = selectedTab,
            profileExpanded = profileExpanded,
            onTabSelected = { tab ->
                if (tab == HomeTab.Profile) {
                    profileExpanded = !profileExpanded
                } else {
                    navigateHome(tab = tab)
                }
            },
            isAuthorized = isAuthorized,
            onLoginClick = {
                profileExpanded = false
                onOpenLogin()
            },
            onRegisterClick = {
                profileExpanded = false
                onOpenRegister()
            },
            onProfileSectionClick = { section ->
                navigateHome(
                    tab = HomeTab.Profile,
                    profileSection = section
                )
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun HomeTopHeader(title: String) {
    val colorScheme = MaterialTheme.colorScheme
    val currentDate = remember { LocalDate.now() }
    val titleFontSize = if (title.length > 14) 16.sp else 19.sp
    val titleLineHeight = if (title.length > 14) 19.sp else 23.sp
    val currentDateDay = remember(currentDate) { currentDate.format(DateTimeFormatter.ofPattern("d")) }
    val currentDateMonth = remember(currentDate) {
        currentDate.format(DateTimeFormatter.ofPattern("MMM", Locale("ru")))
            .replaceFirstChar { it.uppercase() }
            .take(3)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        tonalElevation = 6.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colorScheme.appChromeBrush())
                .border(1.dp, colorScheme.appChromeBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(width = 94.dp, height = 48.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                tonalElevation = 0.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colorScheme.appLogoPlateBrush())
                        .border(1.dp, colorScheme.appChromeBorder, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = titleFontSize,
                        lineHeight = titleLineHeight
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = colorScheme.appFieldContainer,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentDateDay,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 18.sp),
                        color = colorScheme.primary
                    )
                    Text(
                        text = currentDateMonth,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, lineHeight = 11.sp),
                        color = colorScheme.primary
                    )
                }
            }
        }
    }
}

private enum class EntranceVariant {
    Rise,
    SlideLeft,
    SlideRight,
    Pop,
    SoftLift,
}

private fun animatedShadow(@Suppress("UNUSED_PARAMETER") default: Dp): Dp = 0.dp

@Composable
private fun AnimatedEntrance(
    key: Any,
    index: Int = 0,
    variant: EntranceVariant = EntranceVariant.Rise,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var isVisible by remember(key, index) { mutableStateOf(false) }

    LaunchedEffect(key, index) {
        isVisible = false
        delay(50L + index * 65L)
        isVisible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = LinearEasing),
        label = "entranceAlpha"
    )

    val translationY by animateFloatAsState(
        targetValue = when {
            isVisible -> 0f
            variant == EntranceVariant.Rise -> 34f
            variant == EntranceVariant.SoftLift -> 22f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 320f),
        label = "entranceTranslationY"
    )

    val translationX by animateFloatAsState(
        targetValue = when {
            isVisible -> 0f
            variant == EntranceVariant.SlideLeft -> 42f
            variant == EntranceVariant.SlideRight -> -42f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 280f),
        label = "entranceTranslationX"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isVisible -> 1f
            variant == EntranceVariant.Pop -> 0.92f
            else -> 0.97f
        },
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 340f),
        label = "entranceScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                this.translationX = translationX
                this.translationY = translationY
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
                compositingStrategy = CompositingStrategy.ModulateAlpha
            }
    ) {
        content()
    }
}

@Composable
private fun InitialAppLoading(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier.background(colorScheme.appPageBackgroundBrush()),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = animatedShadow(6.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = colorScheme.primary)
                Text(
                    text = "Загружаем приложение",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    color = colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun NewsTabContent(
    isAuthorized: Boolean,
    uiState: ProfileContentUiState,
    onRetry: () -> Unit,
    onOpenNews: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.isLoading && uiState.news.isEmpty()) {
        DataStateCard(
            title = "Новости загружаются",
            message = "Получаем последние публикации.",
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    if (uiState.news.isEmpty() && uiState.newsErrorMessage != null) {
        DataStateCard(
            title = "Не удалось загрузить новости",
            message = uiState.newsErrorMessage,
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    val featuredNews = remember(uiState.news) { uiState.news.take(5) }
    val otherNews = remember(uiState.news) { uiState.news.drop(5) }
    if (featuredNews.isEmpty()) {
        DataStateCard(
            title = "Новостей пока нет",
            message = if (isAuthorized) {
                "Для авторизованных пользователей сервер пока не вернул ни одной новости."
            } else {
                "Для гостей сервер пока не вернул ни одной новости."
            },
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { featuredNews.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(10_000L)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % featuredNews.size)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnimatedEntrance(key = "news-title", variant = EntranceVariant.SoftLift) {
                Text(
                    text = "Последние новости",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 27.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        item {
            AnimatedEntrance(key = "news-featured", index = 1, variant = EntranceVariant.Pop) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        pageSpacing = 10.dp,
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) { page ->
                        Box(modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp)) {
                            FeaturedNewsCard(
                                news = featuredNews[page],
                                onClick = { onOpenNews(featuredNews[page].id) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(featuredNews.size) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(
                                            width = if (pagerState.currentPage == index) 22.dp else 8.dp,
                                            height = 8.dp
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            if (pagerState.currentPage == index) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
        if (otherNews.isNotEmpty()) {
            item {
                AnimatedEntrance(key = "news-secondary-title", index = 2, variant = EntranceVariant.SoftLift) {
                    Text(
                        text = "Другие новости",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 27.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            items(otherNews.chunked(2).size) { rowIndex ->
                val rowItems = otherNews.chunked(2)[rowIndex]
                AnimatedEntrance(
                    key = "news-row-$rowIndex",
                    index = rowIndex + 3,
                    variant = EntranceVariant.Rise
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowItems.forEach { item ->
                            SecondaryNewsCard(
                                news = item,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenNews(item.id) }
                            )
                        }
                        if (rowItems.size == 1) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedNewsCard(news: NewsUi, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(8.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(138.dp)
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            ) {
                RemoteImageSurface(
                    imageUrl = news.imageUrl,
                    fallbackColors = news.colors,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = news.date,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.appSoftText
                )
                Text(
                    text = news.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 25.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.appSecondarySurface) {
                    Text(
                        text = news.summary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.appMutedText,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SecondaryNewsCard(
    news: NewsUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(5.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                RemoteImageSurface(
                    imageUrl = news.imageUrl,
                    fallbackColors = news.colors,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = news.date,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.appSoftText
                )
                Text(
                    text = news.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.appSecondarySurface) {
                    Text(
                        text = news.summary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 9.sp, lineHeight = 12.sp),
                        color = MaterialTheme.colorScheme.appMutedText,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutTabContent(
    uiState: ProfileContentUiState,
    onSubmitAppeal: (String, String, String, Boolean) -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isDarkTheme = MaterialTheme.colorScheme.isDarkAppTheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnimatedEntrance(key = "about-intro", variant = EntranceVariant.SlideRight) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = animatedShadow(6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Первичная профсоюзная организация ООО «Транснефть – Дальний Восток» непосредственно входит в структуру Общероссийского профессионального союза работников нефтяной, газовой отраслей промышленности и строительства (Нефтегазстройпрофсоюз России)",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Image(
                            painter = painterResource(id = if (isDarkTheme) R.drawable.about_dark else R.drawable.about),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp)),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }
            }
        }
        item {
            AnimatedEntrance(key = "about-map", index = 1, variant = EntranceVariant.Rise) {
                MapCard(
                    address = "г. Хабаровск, улица Запарина, 1",
                    onClick = { openMapChooser(context) }
                )
            }
        }
        item {
            AnimatedEntrance(key = "about-contacts", index = 2, variant = EntranceVariant.SlideLeft) {
                ContactsPlaceholder()
            }
        }
        item {
            AnimatedEntrance(key = "about-feedback", index = 3, variant = EntranceVariant.Pop) {
                AboutFeedbackCard(
                    uiState = uiState,
                    onSubmitAppeal = onSubmitAppeal,
                    onDismissMessage = onDismissMessage,
                )
            }
        }
    }
}

@Composable
private fun AboutFeedbackCard(
    uiState: ProfileContentUiState,
    onSubmitAppeal: (String, String, String, Boolean) -> Unit,
    onDismissMessage: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    var email by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var captchaA by rememberSaveable { mutableStateOf(randomCaptchaNumber()) }
    var captchaB by rememberSaveable { mutableStateOf(randomCaptchaNumber()) }
    var captcha by rememberSaveable { mutableStateOf("") }
    val captchaOk = captcha.toIntOrNull() == captchaA + captchaB
    val canSubmit = email.isNotBlank() && message.isNotBlank() && captchaOk && !uiState.isSubmittingAppeal

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Обратная связь",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface
                )
                if (uiState.appealSubmissionMessage != null) {
                    Text(
                        text = uiState.appealSubmissionMessage,
                        modifier = Modifier.clickable(onClick = onDismissMessage),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = colorScheme.primary
                    )
                }
            }
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Почта") },
                singleLine = true,
                colors = appealTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Текст сообщения") },
                minLines = 4,
                colors = appealTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = captcha,
                onValueChange = { captcha = it.filter(Char::isDigit) },
                label = { Text("Решите: $captchaA + $captchaB") },
                singleLine = true,
                colors = appealTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            uiState.appealsErrorMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = colorScheme.error
                )
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = canSubmit) {
                        onSubmitAppeal(
                            "Обратная связь: $email",
                            "suggestion",
                            "Email: $email\n\n$message",
                            true
                        )
                        email = ""
                        message = ""
                        captcha = ""
                        captchaA = randomCaptchaNumber()
                        captchaB = randomCaptchaNumber()
                    },
                shape = RoundedCornerShape(16.dp),
                color = if (canSubmit) colorScheme.primary else colorScheme.appSecondarySurface
            ) {
                Text(
                    text = if (uiState.isSubmittingAppeal) "Отправляем..." else "Отправить",
                    modifier = Modifier.padding(vertical = 13.dp),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    color = if (canSubmit) colorScheme.onPrimary else colorScheme.appMutedText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun randomCaptchaNumber(): Int = (2..9).random()

@Composable
private fun MapCard(address: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(188.dp)
                .background(
                    Brush.linearGradient(
                        colors = if (MaterialTheme.colorScheme.isDarkAppTheme) {
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.background
                            )
                        } else {
                            listOf(Color(0xFFEAF4FF), Color(0xFFFFF4F6), Color(0xFFF4F8FD))
                        }
                    )
                )
        ) {
            repeat(5) { index ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth() 
                        .padding(top = (22 + index * 30).dp, start = 20.dp, end = 20.dp)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.6f))
                )
            }
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .padding(start = (44 + index * 72).dp, top = 18.dp, bottom = 18.dp)
                        .size(width = 1.dp, height = 152.dp)
                        .background(Color.White.copy(alpha = 0.55f))
                )
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.appSecondarySurface.copy(alpha = 0.92f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 17.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.appSecondarySurface.copy(alpha = 0.92f)
            ) {
                Text(
                    text = "Нажмите, чтобы открыть точку в 2ГИС или Яндекс Картах",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.appMutedText
                )
            }
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = CircleShape,
                color = Color(0xFFE53958),
                shadowElevation = 10.dp
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun ContactsPlaceholder() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Контакты",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 24.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            ContactPlaceholderRow(
                icon = Icons.Rounded.Phone,
                title = "Телефон",
                value = "Контактный номер будет добавлен позже"
            )
            ContactPlaceholderRow(
                icon = Icons.Rounded.NotificationsNone,
                title = "Электронная почта",
                value = "Адрес электронной почты появится позже"
            )
        }
    }
}

@Composable
private fun ContactPlaceholderRow(icon: ImageVector, title: String, value: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.appSecondarySurface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.appSelectedSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.appMutedText
                )
            }
        }
    }
}

@Composable
private fun ProfileTabContent(
    selectedSection: ProfileSection?,
    uiState: ProfileContentUiState,
    onRetry: () -> Unit,
    onSubmitAppeal: (String, String, String, Boolean) -> Unit,
    onDismissAppealMessage: () -> Unit,
    onLogout: () -> Unit,
    selectedEventId: String?,
    onSelectedEventChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val section = selectedSection

    if (section == null) {
        ProfileWelcomeContent(modifier = modifier)
        return
    }

    if (section == ProfileSection.Preferences) {
        PreferencesPlaceholderContent(
            uiState = uiState,
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    if (section == ProfileSection.PersonalData) {
        PersonalDataPlaceholderContent(
            uiState = uiState,
            onRetry = onRetry,
            onLogout = onLogout,
            modifier = modifier
        )
        return
    }

    if (section == ProfileSection.Events) {
        EventsPlaceholderContent(
            uiState = uiState,
            onRetry = onRetry,
            selectedEventId = selectedEventId,
            onSelectedEventChange = onSelectedEventChange,
            modifier = modifier
        )
        return
    }

    if (section == ProfileSection.Appeals) {
        AppealsPlaceholderContent(
            uiState = uiState,
            onRetry = onRetry,
            onSubmitAppeal = onSubmitAppeal,
            onDismissMessage = onDismissAppealMessage,
            modifier = modifier
        )
        return
    }

    if (section == ProfileSection.KnowledgeBase) {
        KnowledgeBasePlaceholderContent(
            uiState = uiState,
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    PlaceholderSectionContent(
        title = section.title,
        description = section.description,
        chips = section.highlights,
        modifier = modifier
    )
}

@Composable
private fun ProfileWelcomeContent(modifier: Modifier = Modifier) {
    PlaceholderSectionContent(
        title = "Профиль",
        description = "После входа здесь будут доступны персональные разделы, быстрые действия и внутренние сервисы для сотрудника.",
        chips = listOf("Личный кабинет", "Сервисы", "Уведомления"),
        modifier = modifier
    )
}

@Composable
private fun KnowledgeBasePlaceholderContent(
    uiState: ProfileContentUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val topics = remember(uiState.knowledgeItems) {
        uiState.knowledgeItems.toKnowledgeTopics().ifEmpty { defaultKnowledgeBaseTopics() }
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTopicTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSubtopicTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedArticleId by rememberSaveable { mutableStateOf<String?>(null) }
    val searchResults = remember(topics, searchQuery) {
        topics.searchKnowledgeArticles(searchQuery)
    }
    val selectedTopic = remember(topics, selectedTopicTitle) {
        topics.firstOrNull { it.title == selectedTopicTitle }
    }
    val selectedSubtopic = remember(selectedTopic, selectedSubtopicTitle) {
        selectedTopic?.children?.firstOrNull { it.title == selectedSubtopicTitle }
    }
    val selectedArticle = remember(topics, selectedArticleId) {
        topics
            .flatMap { topic ->
                listOfNotNull(topic.article) + topic.children.flatMap { subtopic ->
                    listOfNotNull(subtopic.article) + subtopic.articles
                }
            }
            .firstOrNull { it.id == selectedArticleId }
    }

    if (selectedArticle != null) {
        BackHandler {
            selectedArticleId = null
        }
        KnowledgeArticleDetails(
            article = selectedArticle,
            onBack = { selectedArticleId = null },
            modifier = modifier
        )
        return
    }

    if (uiState.isLoading && uiState.knowledgeItems.isEmpty()) {
        DataStateCard(
            title = "База знаний загружается",
            message = "Получаем материалы базы знаний.",
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    if (topics.isEmpty() && uiState.knowledgeBaseErrorMessage != null) {
        DataStateCard(
            title = "Не удалось загрузить базу знаний",
            message = uiState.knowledgeBaseErrorMessage,
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            KnowledgeBreadcrumbs(
                topicTitle = selectedTopic?.title,
                subtopicTitle = selectedSubtopic?.title,
                onRoot = {
                    selectedTopicTitle = null
                    selectedSubtopicTitle = null
                },
                onTopic = { selectedSubtopicTitle = null },
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    if (it.isNotBlank()) {
                        selectedTopicTitle = null
                        selectedSubtopicTitle = null
                        selectedArticleId = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                placeholder = {
                    Text("Поиск по базе знаний")
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.appChromeBorder,
                )
            )
        }

        when {
            searchQuery.isNotBlank() -> {
                if (searchResults.isEmpty()) {
                    item {
                        DataStateCard(
                            title = "Ничего не найдено",
                            message = "Попробуйте изменить запрос.",
                            onRetry = onRetry,
                        )
                    }
                } else {
                    items(searchResults.chunked(2), key = { row -> row.joinToString { it.id } }) { row ->
                        KnowledgeTileRow {
                            row.forEach { article ->
                                KnowledgeArticleTile(
                                    article = article,
                                    modifier = Modifier.weight(1f),
                                    onClick = { selectedArticleId = article.id }
                                )
                            }
                            if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            selectedTopic == null -> {
                items(topics.chunked(2), key = { row -> row.joinToString { it.title } }) { row ->
                    KnowledgeTileRow {
                        row.forEach { topic ->
                            KnowledgeHeaderTile(
                                topic = topic,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val directArticle = topic.article
                                    if (topic.children.isEmpty() && directArticle != null) {
                                        selectedArticleId = directArticle.id
                                    } else {
                                        selectedTopicTitle = topic.title
                                        selectedSubtopicTitle = null
                                    }
                                }
                            )
                        }
                        if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            selectedSubtopic == null -> {
                selectedTopic.article?.let { topicArticle ->
                    item {
                        KnowledgeArticleTile(
                            article = topicArticle,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { selectedArticleId = topicArticle.id }
                        )
                    }
                }
                items(selectedTopic.children.chunked(2), key = { row -> row.joinToString { it.title } }) { row ->
                    KnowledgeTileRow {
                        row.forEach { subtopic ->
                            KnowledgeSubtopicTile(
                                topic = subtopic,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val directArticle = subtopic.primaryArticle()
                                    if (subtopic.articles.isEmpty() && directArticle != null) {
                                        selectedArticleId = directArticle.id
                                    } else {
                                        selectedSubtopicTitle = subtopic.title
                                    }
                                }
                            )
                        }
                        if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            else -> {
                val subtopicArticles = listOfNotNull(selectedSubtopic.article) + selectedSubtopic.articles
                items(subtopicArticles.chunked(2), key = { row -> row.joinToString { it.id } }) { row ->
                    KnowledgeTileRow {
                        row.forEach { article ->
                            KnowledgeArticleTile(
                                article = article,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedArticleId = article.id }
                            )
                        }
                        if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeBreadcrumbs(
    topicTitle: String?,
    subtopicTitle: String?,
    onRoot: () -> Unit,
    onTopic: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KnowledgeCrumb("База знаний", onRoot)
        topicTitle?.let {
            Text(">", color = MaterialTheme.colorScheme.appMutedText)
            KnowledgeCrumb(it, onTopic)
        }
        subtopicTitle?.let {
            Text(">", color = MaterialTheme.colorScheme.appMutedText)
            KnowledgeCrumb(it, {})
        }
    }
}

@Composable
private fun KnowledgeCrumb(
    title: String,
    onClick: () -> Unit,
) {
    Text(
        text = title,
        modifier = Modifier.clickable(onClick = onClick),
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun KnowledgeTileRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

@Composable
private fun KnowledgeHeaderTile(
    topic: KnowledgeTopicUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    KnowledgeBaseTile(
        modifier = modifier,
        title = topic.title,
        subtitle = topic.visibleMaterialCount().formatKnowledgeMaterialCount(),
        icon = topic.icon,
        container = MaterialTheme.colorScheme.surface,
        accent = Color(0xFF4EC7B8),
        onClick = onClick,
    )
}

@Composable
private fun KnowledgeSubtopicTile(
    topic: KnowledgeSubtopicUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    KnowledgeBaseTile(
        modifier = modifier,
        title = topic.title,
        subtitle = topic.visibleMaterialCount().formatKnowledgeMaterialCount(),
        icon = Icons.Rounded.Search,
        container = MaterialTheme.colorScheme.appSecondarySurface,
        accent = Color(0xFF8DBBFF),
        badges = if (topic.hasFileAttachments()) listOf(Icons.Rounded.AttachFile) else emptyList(),
        onClick = onClick,
    )
}

@Composable
private fun KnowledgeArticleTile(
    article: KnowledgeArticleUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val badges = buildList {
        if (article.videoUrls.isNotEmpty()) add(Icons.Rounded.PlayCircle)
        if (article.fileAttachments.isNotEmpty()) add(Icons.Rounded.AttachFile)
    }
    val tileBrush = Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.surface,
            article.startColor.copy(alpha = 0.24f),
            article.endColor.copy(alpha = 0.18f),
        )
    )
    Surface(
        modifier = modifier
            .height(148.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(4.dp),
    ) {
        Box(
            modifier = Modifier
                .background(tileBrush)
                .border(
                    width = 1.dp,
                    color = article.endColor.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = article.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.appMutedText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                badges.forEach { icon ->
                    Surface(
                        shape = CircleShape,
                        color = article.endColor.copy(alpha = 0.20f),
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(5.dp)
                                .size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeBaseTile(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    container: Color,
    accent: Color,
    badges: List<ImageVector> = emptyList(),
    onClick: () -> Unit,
) {
    val tileBrush = Brush.linearGradient(
        listOf(
            container,
            accent.copy(alpha = 0.26f),
            container.copy(alpha = 0.94f),
        )
    )
    Surface(
        modifier = modifier
            .height(132.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(4.dp),
    ) {
        Box(
            modifier = Modifier
                .background(tileBrush)
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(18.dp),
                )
                .padding(12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.18f),
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(24.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, lineHeight = 18.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.appMutedText,
                    )
                }
            }
            Row(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                badges.forEach { badge ->
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.20f),
                    ) {
                        Icon(
                            badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(5.dp)
                                .size(15.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeArticleDetails(
    article: KnowledgeArticleUi,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = colorScheme.surface,
                tonalElevation = 0.dp,
                shadowElevation = animatedShadow(6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 16.dp, top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clickable(onClick = onBack),
                            shape = CircleShape,
                            color = colorScheme.appSecondarySurface
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = article.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 22.sp),
                            color = colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (article.contentBlocks.isEmpty()) {
                            Text(
                                text = article.content.ifBlank { article.description },
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                                color = colorScheme.appMutedText
                            )
                        }
                        article.contentBlocks.forEach { block ->
                            when (block) {
                                is KnowledgeContentBlock.Text -> Text(
                                    text = block.text,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                                    color = colorScheme.appMutedText
                                )
                                is KnowledgeContentBlock.Image -> {
                                    RemoteImageSurface(
                                        imageUrl = block.url,
                                        fallbackColors = listOf(article.startColor, article.endColor),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(210.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                    )
                                }
                                is KnowledgeContentBlock.Video -> KnowledgeVideoPlayerBlock(
                                    videoUrl = block.url,
                                    title = block.label
                                )
                                is KnowledgeContentBlock.File -> KnowledgeLinkBlock(
                                    title = block.label,
                                    subtitle = "Скачать файл",
                                    icon = Icons.Rounded.AttachFile,
                                    onClick = { openExternalUrl(context, block.url) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeVideoPlayerBlock(
    videoUrl: String,
    title: String,
) {
    val colorScheme = MaterialTheme.colorScheme
    val embedUrl = remember(videoUrl) { videoUrl.toVideoEmbedUrl() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.appSecondarySurface
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.loadsImagesAutomatically = true
                    settings.allowContentAccess = true
                    settings.allowFileAccess = true
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    if (embedUrl != null) {
                        loadUrl(embedUrl)
                    } else {
                        loadDataWithBaseURL(videoUrl, videoUrl.toVideoPlayerHtml(title), "text/html", "UTF-8", null)
                    }
                }
            },
            update = { webView ->
                if (embedUrl != null) {
                    webView.loadUrl(embedUrl)
                } else {
                    webView.loadDataWithBaseURL(videoUrl, videoUrl.toVideoPlayerHtml(title), "text/html", "UTF-8", null)
                }
            }
        )
    }
}

private fun String.toVideoPlayerHtml(title: String): String {
    val escapedUrl = replace("&", "&amp;").replace("\"", "&quot;")
    val escapedTitle = title.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    val embedUrl = toVideoEmbedUrl()
    val body = if (embedUrl != null) {
        val escapedEmbed = embedUrl.replace("&", "&amp;").replace("\"", "&quot;")
        """<iframe src="$escapedEmbed" title="$escapedTitle" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe>"""
    } else {
        """<video controls playsinline preload="metadata" src="$escapedUrl"></video>"""
    }
    return """
        <!doctype html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                html, body {
                    margin: 0;
                    padding: 0;
                    width: 100%;
                    height: 100%;
                    background: transparent;
                    overflow: hidden;
                }
                iframe, video {
                    width: 100%;
                    height: 100%;
                    border: 0;
                    display: block;
                    background: #000;
                }
            </style>
        </head>
        <body>$body</body>
        </html>
    """.trimIndent()
}

private fun String.toVideoEmbedUrl(): String? {
    val uri = runCatching { Uri.parse(this) }.getOrNull() ?: return null
    val host = uri.host.orEmpty().lowercase()
    return when {
        host.contains("youtube.com") -> {
            val videoId = uri.getQueryParameter("v")
            videoId?.takeIf { it.isNotBlank() }?.let { "https://www.youtube.com/embed/$it?playsinline=1&rel=0" }
        }
        host.contains("youtu.be") -> {
            uri.lastPathSegment?.takeIf { it.isNotBlank() }?.let { "https://www.youtube.com/embed/$it?playsinline=1&rel=0" }
        }
        host.contains("rutube.ru") -> {
            val segments = uri.pathSegments
            val videoIndex = segments.indexOf("video")
            segments.getOrNull(videoIndex + 1)
                ?.takeIf { it.isNotBlank() }
                ?.let { "https://rutube.ru/play/embed/$it?autoplay=0" }
        }
        else -> null
    }
}

@Composable
private fun KnowledgeLinkBlock(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.appSecondarySurface
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                color = colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = colorScheme.appSoftText
            )
            }
        }
    }
}

@Composable
private fun PersonalDataPlaceholderContent(
    uiState: ProfileContentUiState,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMyEvents by rememberSaveable { mutableStateOf(false) }
    var showNotifications by rememberSaveable { mutableStateOf(false) }
    var selectedTicketCode by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val notificationHistory = remember(showNotifications) {
        context.loadNotificationHistory()
    }
    val selectedTicket = remember(uiState.myEventBookings, selectedTicketCode) {
        uiState.myEventBookings
            .flatMap { booking -> booking.tickets.map { ticket -> booking to ticket } }
            .firstOrNull { (_, ticket) -> ticket.ticketCode == selectedTicketCode }
    }

    if (showNotifications) {
        BackHandler { showNotifications = false }
        NotificationsContent(
            notifications = notificationHistory,
            onBack = { showNotifications = false },
            modifier = modifier
        )
        return
    }

    if (showMyEvents) {
        BackHandler {
            if (selectedTicketCode != null) selectedTicketCode = null else showMyEvents = false
        }
        MyEventsContent(
            bookings = uiState.myEventBookings,
            selectedTicket = selectedTicket,
            onBack = {
                if (selectedTicketCode != null) selectedTicketCode = null else showMyEvents = false
            },
            onTicketClick = { selectedTicketCode = it.ticketCode },
            modifier = modifier
        )
        return
    }

    if (uiState.isLoading && uiState.personalData.fullName.isBlank()) {
        DataStateCard(
            title = "Личные данные загружаются",
            message = "Подтягиваем информацию о пользователе.",
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    if (uiState.personalData.fullName.isBlank() && uiState.personalDataErrorMessage != null) {
        DataStateCard(
            title = "Не удалось загрузить личные данные",
            message = uiState.personalDataErrorMessage,
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnimatedEntrance(key = "profile-main", variant = EntranceVariant.Pop) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = animatedShadow(7.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.appSelectedSurface,
                            shadowElevation = animatedShadow(4.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(112.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(76.dp)
                                )
                            }
                        }

                        Text(
                            text = uiState.personalData.fullName,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = uiState.personalData.email.ifBlank { uiState.personalData.login },
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.appSoftText
                        )

                        ProfileActionButton(
                            title = "Мои мероприятия",
                            subtitle = "${uiState.myEventBookings.size} записей",
                            icon = Icons.Rounded.ConfirmationNumber,
                            onClick = { showMyEvents = true }
                        )

                        ProfileActionButton(
                            title = "Уведомления",
                            subtitle = "${notificationHistory.size} сохранено",
                            icon = Icons.Rounded.NotificationsNone,
                            onClick = { showNotifications = true }
                        )

                        Surface(
                            modifier = Modifier.clickable(onClick = onLogout),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.appSecondarySurface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Login,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Выйти из профиля",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

    }
}

private data class NotificationHistoryItem(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: Long,
)

private fun Context.loadNotificationHistory(): List<NotificationHistoryItem> {
    val prefs = getSharedPreferences("app_notification_history", Context.MODE_PRIVATE)
    val ids = runCatching { prefs.getStringSet("history_ids", emptySet()).orEmpty() }.getOrDefault(emptySet())
    return ids
        .mapNotNull { key ->
            val title = runCatching { prefs.getString("title_$key", null) }.getOrNull() ?: return@mapNotNull null
            val body = runCatching { prefs.getString("body_$key", null) }.getOrNull().orEmpty()
            val timestamp = runCatching { prefs.getLong("time_$key", key.substringBefore('_').toLongOrNull() ?: 0L) }
                .getOrDefault(0L)
            NotificationHistoryItem(id = key, title = title, body = body, timestamp = timestamp)
        }
        .sortedByDescending { it.timestamp }
}

@Composable
private fun NotificationsContent(
    notifications: List<NotificationHistoryItem>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.clickable(onClick = onBack),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.appSecondarySurface
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp).size(20.dp)
                    )
                }
                Text(
                    text = "Уведомления",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (notifications.isEmpty()) {
            item {
                NotificationEmptyCard()
            }
        } else {
            items(notifications, key = { it.id }) { notification ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = animatedShadow(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.appSelectedSurface) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsNone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(10.dp).size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = notification.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, lineHeight = 20.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = notification.body,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.appSoftText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationEmptyCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(7.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Уведомлений пока нет",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 27.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Здесь появятся уведомления, которые приложение уже показало на этом устройстве.",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.appMutedText
            )
        }
    }
}

@Composable
private fun ProfileActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.appSelectedSurface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.appMutedText
                )
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun MyEventsContent(
    bookings: List<EventBookingConfirmation>,
    selectedTicket: Pair<EventBookingConfirmation, BookedTicket>?,
    onBack: () -> Unit,
    onTicketClick: (BookedTicket) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.clickable(onClick = onBack),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.appSecondarySurface
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp).size(20.dp)
                    )
                }
                Text(
                    text = if (selectedTicket == null) "Мои мероприятия" else "Билет",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (selectedTicket != null) {
            item {
                TicketDetailsCard(
                    booking = selectedTicket.first,
                    ticket = selectedTicket.second
                )
            }
            return@LazyColumn
        }

        if (bookings.isEmpty()) {
            item {
                DataStateCard(
                    title = "Пока нет мероприятий",
                    message = "После записи на мероприятие здесь появится история и электронные билеты.",
                    onRetry = {},
                )
            }
        } else {
            items(bookings, key = { it.booking.id }) { booking ->
                MyEventBookingCard(
                    booking = booking,
                    onTicketClick = onTicketClick
                )
            }
        }
    }
}

@Composable
private fun MyEventBookingCard(
    booking: EventBookingConfirmation,
    onTicketClick: (BookedTicket) -> Unit,
) {
    val seatsLabel = booking.booking.seatSummary?.takeIf { it.isNotBlank() }
        ?: booking.seats.takeIf { it.isNotEmpty() }?.joinToString(" • ") { it.compactBookingSeatLabel() }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = animatedShadow(5.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.appSelectedSurface) {
                    Icon(
                        imageVector = Icons.Rounded.Event,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp).size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.event.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 22.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = booking.event.date.formatDateTime(),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.appMutedText
                    )
                    seatsLabel?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            booking.tickets.forEach { ticket ->
                TicketPreviewButton(ticket = ticket, onClick = { onTicketClick(ticket) })
            }
        }
    }
}

@Composable
private fun TicketPreviewButton(
    ticket: BookedTicket,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.appSecondarySurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ticket.label ?: "Электронный билет",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = ticket.ticketStatusLabel(),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.appMutedText
                )
            }
            Text(
                text = "Показать",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TicketDetailsCard(
    booking: EventBookingConfirmation,
    ticket: BookedTicket,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = animatedShadow(7.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = booking.event.title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, lineHeight = 26.sp),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Surface(
                modifier = Modifier.size(220.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.appSelectedSurface
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = ticket.qrPayload ?: ticket.ticketCode,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, lineHeight = 22.sp),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
            }
            ProfileInfoCard(title = "Код билета", value = ticket.ticketCode)
            ProfileInfoCard(title = "Статус", value = ticket.ticketStatusLabel())
            ProfileInfoCard(title = "Дата мероприятия", value = booking.event.date.formatDateTime())
            (booking.booking.seatSummary?.takeIf { it.isNotBlank() }
                ?: booking.seats.takeIf { it.isNotEmpty() }?.joinToString(" • ") { it.compactBookingSeatLabel() })
                ?.let { ProfileInfoCard(title = "Места", value = it) }
        }
    }
}

private fun BookedTicket.ticketStatusLabel(): String = when {
    isUsed -> "Посещено"
    status == 1 -> "Действителен"
    status == 0 -> "Не активен"
    else -> "Статус уточняется"
}

private fun BookedSeat.compactBookingSeatLabel(): String =
    listOfNotNull(
        rowNo?.let { "ряд $it" },
        seatLabel?.takeIf { it.isNotBlank() }?.let { "место $it" } ?: seatNo?.let { "место $it" },
        seatGroup?.takeIf { it.isNotBlank() }
    ).ifEmpty {
        listOf(seatKey)
    }.joinToString(", ")

private fun String.formatDateTime(): String {
    val output = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale("ru"))
    return listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
    ).firstNotNullOfOrNull { formatter ->
        try {
            LocalDateTime.parse(this, formatter).format(output)
        } catch (_: DateTimeParseException) {
            null
        }
    } ?: this
}

@Composable
private fun ProfileInfoCard(
    title: String,
    value: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(5.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.appSoftText
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, lineHeight = 22.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PlaceholderSectionContent(
    title: String,
    description: String,
    chips: List<String>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnimatedEntrance(key = "placeholder-header-$title", variant = EntranceVariant.SlideRight) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = animatedShadow(7.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                            color = MaterialTheme.colorScheme.appMutedText
                        )
                    }
                }
            }
        }

        items(chips.chunked(2).size) { rowIndex ->
            val rowItems = chips.chunked(2)[rowIndex]
            AnimatedEntrance(
                key = "placeholder-row-$title-$rowIndex",
                index = rowIndex + 1,
                variant = EntranceVariant.Rise
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowItems.forEach { item ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            shadowElevation = animatedShadow(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.appSelectedSurface,
                                                MaterialTheme.colorScheme.appSecondarySurface
                                            )
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 18.dp)
                            ) {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, lineHeight = 20.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (rowItems.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferencesPlaceholderContent(
    uiState: ProfileContentUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    if (uiState.isLoading && uiState.preferences.isEmpty()) {
        DataStateCard(
            title = "Преференции загружаются",
            message = "Получаем актуальные предложения и категории.",
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    if (uiState.preferences.isEmpty() && uiState.preferencesErrorMessage != null) {
        DataStateCard(
            title = "Не удалось загрузить преференции",
            message = uiState.preferencesErrorMessage,
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Все преференции") }
    var selectedPreferenceId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedPreference = remember(uiState.preferences, selectedPreferenceId) {
        uiState.preferences.firstOrNull { it.id == selectedPreferenceId }
    }

    LaunchedEffect(selectedPreferenceId, selectedPreference) {
        if (selectedPreferenceId != null && selectedPreference == null) {
            selectedPreferenceId = null
        }
    }

    if (selectedPreference != null) {
        BackHandler {
            selectedPreferenceId = null
        }

        PreferenceDetailsContent(
            item = selectedPreference,
            onBack = { selectedPreferenceId = null },
            onOpenLink = { openExternalUrl(context, it) },
            modifier = modifier
        )
        return
    }

    val filteredPreferences = remember(
        uiState.preferences,
        searchQuery,
        selectedCategory
    ) {
        uiState.preferences
            .filter { item ->
                val matchesCategory = selectedCategory == "Все преференции" || item.category == selectedCategory
                val query = searchQuery.trim()
                val matchesSearch = query.isBlank() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true) ||
                    item.category.contains(query, ignoreCase = true)

                matchesCategory && matchesSearch
            }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnimatedEntrance(key = "preferences-filter", variant = EntranceVariant.SlideLeft) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = animatedShadow(7.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.appSoftText,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            placeholder = {
                                Text(
                                    text = "Поиск по названию и описанию",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp)
                                )
                            },
                            colors = appealTextFieldColors()
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.preferenceCategories.size) { index ->
                                val item = uiState.preferenceCategories[index]
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selectedCategory == item) {
                                        MaterialTheme.colorScheme.appSelectedSurface
                                    } else {
                                        MaterialTheme.colorScheme.appSecondarySurface
                                    }
                                ) {
                                    Text(
                                        text = item,
                                        modifier = Modifier
                                            .clickable { selectedCategory = item }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 18.sp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            filteredPreferences.chunked(2).forEachIndexed { rowIndex, rowItems ->
                                AnimatedEntrance(
                                    key = "preferences-row-$rowIndex",
                                    index = rowIndex + 1,
                                    variant = EntranceVariant.SoftLift
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        rowItems.forEach { card ->
                                            PreferencePlaceholderCard(
                                                item = card,
                                                onClick = { selectedPreferenceId = card.id },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowItems.size == 1) {
                                            Box(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            if (filteredPreferences.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.appSecondarySurface
                                ) {
                                    Text(
                                        text = "По вашему запросу ничего не найдено",
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                                        color = MaterialTheme.colorScheme.appMutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferencePlaceholderCard(
    item: PreferenceCardUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(5.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp)
            ) {
                RemoteImageSurface(
                    imageUrl = item.imageUrl,
                    fallbackColors = listOf(item.startColor, item.endColor),
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.appSoftText
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp, lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.appMutedText,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Подробнее",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PreferenceDetailsContent(
    item: PreferenceCardUi,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gallery = remember(item.imageUrl, item.imageUrls) {
        (item.imageUrls + listOfNotNull(item.imageUrl)).filter { it.isNotBlank() }.distinct()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                shadowElevation = animatedShadow(6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 16.dp, top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clickable(onClick = onBack),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.appSecondarySurface
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.appSoftText
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 22.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    EventImageCollage(
                        imageUrls = gallery,
                        fallbackColors = listOf(item.startColor, item.endColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )

                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item.createdAt?.let { createdAt ->
                            Text(
                                text = "Добавлено: $createdAt",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.appSoftText
                            )
                        }
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.appMutedText
                        )

                        val linkUrl = item.linkUrl
                        if (!linkUrl.isNullOrBlank()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenLink(linkUrl) },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.appSelectedSurface
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Открыть предложение",
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventsPlaceholderContent(
    uiState: ProfileContentUiState,
    onRetry: () -> Unit,
    selectedEventId: String?,
    onSelectedEventChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val events = uiState.events
    val selectedEvent = events.firstOrNull { it.id == selectedEventId }
    var selectedType by rememberSaveable { mutableStateOf("Все") }
    var selectedDateValue by rememberSaveable { mutableStateOf<String?>(null) }
    var calendarExpanded by rememberSaveable { mutableStateOf(false) }

    if (uiState.isLoading && events.isEmpty()) {
        DataStateCard(
            title = "Мероприятия загружаются",
            message = "Запрашиваем афишу событий.",
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    if (events.isEmpty() && uiState.eventsErrorMessage != null) {
        DataStateCard(
            title = "Не удалось загрузить мероприятия",
            message = uiState.eventsErrorMessage,
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    if (selectedEvent != null) {
        EventDetailsScreenContent(
            event = selectedEvent,
            onBack = { onSelectedEventChange(null) },
            modifier = modifier
        )
        return
    }

    val availableTypes = remember(events) { listOf("Все") + events.map { it.type }.distinct() }
    val availableDates = remember(events) {
        events.mapNotNull { it.date.toLocalDateOrNull() }.distinct().sorted()
    }
    val selectedFilterDate = remember(selectedDateValue) { selectedDateValue?.toLocalDateOrNull() }
    val filteredEvents = remember(events, selectedFilterDate, selectedType) {
        events
            .filter { event ->
                (selectedFilterDate == null || event.date.toLocalDateOrNull() == selectedFilterDate) &&
                    (selectedType == "Все" || event.type == selectedType)
            }
            .sortedBy { it.date.toLocalDateOrNull() ?: LocalDate.MIN }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnimatedEntrance(key = "events-intro", variant = EntranceVariant.SlideRight) {
                EventsFilterPanel(
                    selectedType = selectedType,
                    availableTypes = availableTypes,
                    selectedDate = selectedFilterDate,
                    availableDates = availableDates,
                    calendarExpanded = calendarExpanded,
                    onTypeSelected = { selectedType = it },
                    onToggleCalendar = { calendarExpanded = !calendarExpanded },
                    onDateSelected = {
                        selectedDateValue = it?.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru")))
                    },
                    onClearDate = { selectedDateValue = null }
                )
            }
        }

        items(filteredEvents.size) { index ->
            val event = filteredEvents[index]
            AnimatedEntrance(
                key = "event-card-${event.id}",
                index = index + 1,
                variant = if (index % 2 == 0) EntranceVariant.SlideLeft else EntranceVariant.SlideRight
            ) {
                EventPosterCard(
                    event = event,
                    onOpen = { onSelectedEventChange(event.id) }
                )
            }
        }

        if (filteredEvents.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = animatedShadow(6.dp)
                ) {
                    Text(
                        text = "По выбранным фильтрам мероприятий пока нет. Попробуйте другой тип или другую дату.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.appMutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun EventsFilterPanel(
    selectedType: String,
    availableTypes: List<String>,
    selectedDate: LocalDate?,
    availableDates: List<LocalDate>,
    calendarExpanded: Boolean,
    onTypeSelected: (String) -> Unit,
    onToggleCalendar: () -> Unit,
    onDateSelected: (LocalDate?) -> Unit,
    onClearDate: () -> Unit,
) {
    val calendarLocale = remember { Locale("ru") }
    val initialMonth = remember(selectedDate, availableDates) {
        when {
            selectedDate != null -> YearMonth.from(selectedDate)
            availableDates.isNotEmpty() -> YearMonth.from(availableDates.minOrNull()!!)
            else -> YearMonth.now()
        }
    }
    var visibleMonth by remember(selectedDate, availableDates) {
        mutableStateOf(initialMonth)
    }
    val minMonth = remember(availableDates) {
        availableDates.minOrNull()?.let { YearMonth.from(it) }
    }
    val maxMonth = remember(availableDates) {
        availableDates.maxOrNull()?.let { YearMonth.from(it) }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(7.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Фильтры мероприятий",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(availableTypes) { type ->
                    FilterChipCard(
                        title = type,
                        selected = selectedType == type,
                        onClick = { onTypeSelected(type) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChipCard(
                    title = "Календарь",
                    icon = Icons.Rounded.CalendarMonth,
                    selected = calendarExpanded,
                    onClick = onToggleCalendar,
                    modifier = Modifier.width(142.dp)
                )
                if (selectedDate != null) {
                    FilterChipCard(
                        title = selectedDate.format(DateTimeFormatter.ofPattern("d MMM", Locale("ru"))),
                        selected = true,
                        onClick = onClearDate,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (calendarExpanded) {
                EventCalendarCard(
                    visibleMonth = visibleMonth,
                    availableDates = availableDates,
                    selectedDate = selectedDate,
                    canGoPrevious = minMonth?.let { visibleMonth > it } ?: true,
                    canGoNext = maxMonth?.let { visibleMonth < it } ?: true,
                    locale = calendarLocale,
                    onPreviousMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                    onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
                    onDateSelected = { date ->
                        onDateSelected(if (selectedDate == date) null else date)
                    }
                )
            }
        }
    }
}

@Composable
private fun EventCalendarCard(
    visibleMonth: YearMonth,
    availableDates: List<LocalDate>,
    selectedDate: LocalDate?,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    locale: Locale,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val availableDateSet = remember(availableDates) { availableDates.toSet() }
    val dayLabels = remember(locale) { listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс") }
    val firstDayOfMonth = remember(visibleMonth) { visibleMonth.atDay(1) }
    val daysInMonth = remember(visibleMonth) { visibleMonth.lengthOfMonth() }
    val leadingEmptyCells = remember(visibleMonth) { firstDayOfMonth.dayOfWeek.value - 1 }
    val monthCells = remember(visibleMonth, leadingEmptyCells, daysInMonth) {
        buildList<LocalDate?> {
            repeat(leadingEmptyCells) { add(null) }
            repeat(daysInMonth) { add(visibleMonth.atDay(it + 1)) }
            while (size % 7 != 0) add(null)
        }
    }
    val monthTitle = remember(visibleMonth, locale) {
        visibleMonth
            .atDay(1)
            .format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.appSecondarySurface
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalendarNavButton(
                    enabled = canGoPrevious,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    onClick = onPreviousMonth
                )
                Text(
                    text = monthTitle,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, lineHeight = 20.sp),
                    color = colorScheme.onSurface
                )
                CalendarNavButton(
                    enabled = canGoNext,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = onNextMonth
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dayLabels.forEach { label ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = colorScheme.appSoftText
                        )
                    }
                }
            }

            monthCells.chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    week.forEach { date ->
                        CalendarDateCell(
                            date = date,
                            isAvailable = date != null && date in availableDateSet,
                            isSelected = date != null && date == selectedDate,
                            onClick = { date?.let(onDateSelected) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarNavButton(
    enabled: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .size(36.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(enabled = enabled, onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun RowScope.CalendarDateCell(
    date: LocalDate?,
    isAvailable: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = when {
        date == null -> Color.Transparent
        isSelected -> colorScheme.primary
        isAvailable -> colorScheme.surface
        else -> colorScheme.surface.copy(alpha = 0.35f)
    }
    val textColor = when {
        date == null -> Color.Transparent
        isSelected -> colorScheme.onPrimary
        isAvailable -> colorScheme.onSurface
        else -> colorScheme.appSoftText
    }

    Surface(
        modifier = Modifier
            .weight(1f)
            .height(40.dp)
            .clickable(enabled = date != null && isAvailable, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        tonalElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (date != null) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun FilterChipCard(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.appSelectedSurface
        } else {
            MaterialTheme.colorScheme.appSecondarySurface
        },
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun EventPosterCard(
    event: EventUi,
    onOpen: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = animatedShadow(7.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
            ) {
                EventImageCollage(
                    imageUrls = event.imageUrls,
                    fallbackColors = event.colors,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.82f)
                ) {
                    Text(
                        text = event.type,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = Color(0xFF123763)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = event.dateRange,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.appSoftText
                )
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, lineHeight = 24.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                EventMetaRow(icon = Icons.Rounded.LocationOn, text = event.location)
                event.venueName?.let { EventMetaRow(icon = Icons.Rounded.Place, text = it) }
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.appMutedText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EventActionChip(
                        title = event.actionLabel,
                        icon = Icons.Rounded.ConfirmationNumber,
                        onClick = onOpen,
                    )
                }
            }
        }
    }
}

@Composable
private fun EventDetailsPlaceholder(
    event: EventUi,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerImages = event.imageUrls.filter { it.isNotBlank() }
    val pagerState = rememberPagerState(pageCount = { maxOf(pagerImages.size, 1) })

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                shadowElevation = 7.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.appSecondarySurface
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable(onClick = onBack),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "Карточка мероприятия",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )
                    {
                        if (pagerImages.isNotEmpty()) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                RemoteImageSurface(
                                    imageUrl = pagerImages[page],
                                    fallbackColors = event.colors,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            if (pagerImages.size > 1) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    repeat(pagerImages.size) { index ->
                                        Box(
                                            modifier = Modifier
                                                .size(
                                                    width = if (pagerState.currentPage == index) 22.dp else 8.dp,
                                                    height = 8.dp
                                                )
                                                .clip(CircleShape)
                                                .background(
                                                    if (pagerState.currentPage == index) {
                                                        Color.White
                                                    } else {
                                                        Color.White.copy(alpha = 0.45f)
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                        } else {
                            RemoteImageSurface(
                                imageUrl = null,
                                fallbackColors = event.colors,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = event.date,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    EventMetaRow(icon = Icons.Rounded.Event, text = event.type)
                    EventMetaRow(icon = Icons.Rounded.LocationOn, text = event.location)
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.appMutedText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EventActionChip(
                            title = "В избранное",
                            icon = Icons.Rounded.FavoriteBorder
                        )
                        EventActionChip(
                            title = event.actionLabel,
                            icon = Icons.Rounded.ConfirmationNumber
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventMetaRow(
    icon: ImageVector,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.appSoftText,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.appMutedText
        )
    }
}

@Composable
private fun EventActionChip(
    title: String,
    icon: ImageVector,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.appSecondarySurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AppealsPlaceholderContent(
    uiState: ProfileContentUiState,
    onRetry: () -> Unit,
    onSubmitAppeal: (String, String, String, Boolean) -> Unit,
    onDismissMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var subject by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var selectedTypeKey by rememberSaveable { mutableStateOf("") }
    var isAnonymous by rememberSaveable { mutableStateOf(false) }
    val canSubmit = subject.isNotBlank() && message.isNotBlank() && selectedTypeKey.isNotBlank() && !uiState.isSubmittingAppeal

    LaunchedEffect(uiState.appealTypes) {
        if (selectedTypeKey.isBlank() && uiState.appealTypes.isNotEmpty()) {
            selectedTypeKey = uiState.appealTypes.first().key
        }
    }

    if (uiState.isLoading && uiState.appeals.isEmpty() && uiState.appealTypes.isEmpty()) {
        DataStateCard(
            title = "Обращения загружаются",
            message = "Подтягиваем форму и историю ваших обращений.",
            onRetry = onRetry,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnimatedEntrance(key = "appeals-info", variant = EntranceVariant.SlideRight) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = animatedShadow(7.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Обратиться к председателю ППО",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 27.sp),
                            color = colorScheme.onSurface
                        )

                        Text(
                            text = "Здесь можно сообщить о проблеме, задать вопрос, внести предложение и отследить ответ по вашему обращению.",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                            color = colorScheme.appMutedText
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppealBullet("Сообщить о сложной ситуации на рабочем месте")
                            AppealBullet("Внести конструктивное предложение по улучшению работы профсоюза")
                            AppealBullet("Задать вопрос о поддержке, договоре или программе преференций")
                            AppealBullet("Проверить ответы по уже отправленным обращениям")
                        }
                    }
                }
            }
        }

        item {
            AnimatedEntrance(key = "appeals-form", index = 1, variant = EntranceVariant.Pop) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = animatedShadow(7.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                    Text(
                        text = "Форма для отправки обращения",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 24.sp),
                        color = colorScheme.onSurface
                    )

                    if (uiState.appealSubmissionMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.appSuccessContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.appealSubmissionMessage,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
                                    color = colorScheme.appSuccessText
                                )
                                Text(
                                    text = "Скрыть",
                                    modifier = Modifier.clickable { onDismissMessage() },
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = colorScheme.primary
                                )
                            }
                        }
                    }

                    if (uiState.appealsErrorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.appCriticalContainer
                        ) {
                            Text(
                                text = uiState.appealsErrorMessage,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
                                color = colorScheme.appCriticalText
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Тема обращения",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = colorScheme.appMutedText
                        )
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Введите тему обращения") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = appealTextFieldColors()
                        )
                    }

                    if (uiState.appealTypes.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.appealTypes, key = { it.key }) { item ->
                                AppealTypeChip(
                                    title = item.label,
                                    selected = item.key == selectedTypeKey,
                                    onClick = { selectedTypeKey = item.key }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Текст обращения",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = colorScheme.appMutedText
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Опишите проблему, вопрос или предложение") },
                            minLines = 4,
                            maxLines = 6,
                            shape = RoundedCornerShape(16.dp),
                            colors = appealTextFieldColors()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isAnonymous = !isAnonymous },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (isAnonymous) colorScheme.primary else Color.Transparent)
                                .border(1.dp, if (isAnonymous) colorScheme.primary else colorScheme.outline, RoundedCornerShape(5.dp))
                        )
                        Text(
                            text = "Анонимное обращение",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = colorScheme.onSurface
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canSubmit) {
                                onSubmitAppeal(subject.trim(), selectedTypeKey, message.trim(), isAnonymous)
                                subject = ""
                                message = ""
                                isAnonymous = false
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = if (canSubmit) colorScheme.primary else colorScheme.appDisabledFill
                    ) {
                        Text(
                            text = if (uiState.isSubmittingAppeal) "Отправляем..." else "Отправить обращение",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                            color = if (canSubmit) colorScheme.onPrimary else colorScheme.appSoftText
                        )
                    }
                }
            }
            }
        }

        item {
            AnimatedEntrance(key = "appeals-history", index = 2, variant = EntranceVariant.SoftLift) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = animatedShadow(7.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Отправленные обращения",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 24.sp),
                            color = colorScheme.onSurface
                        )

                        if (uiState.appeals.isEmpty()) {
                            Text(
                                text = "Вы ещё не отправляли обращения.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
                                color = colorScheme.appMutedText
                            )
                        } else {
                            uiState.appeals.forEachIndexed { index, item ->
                                AppealHistoryCard(item = item)

                                if (index != uiState.appeals.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(colorScheme.outline.copy(alpha = 0.35f))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppealBullet(text: String) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp),
            color = colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = colorScheme.appMutedText
        )
    }
}

@Composable
private fun AppealTypeChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colorScheme.primary else colorScheme.appSecondarySurface
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
            color = if (selected) colorScheme.onPrimary else colorScheme.primary
        )
    }
}

@Composable
private fun appealTextFieldColors() = MaterialTheme.colorScheme.run {
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = onSurface,
        unfocusedTextColor = onSurface,
        focusedContainerColor = appFieldContainer,
        unfocusedContainerColor = appFieldContainer,
        focusedBorderColor = primary,
        unfocusedBorderColor = outline,
        focusedLabelColor = primary,
        unfocusedLabelColor = appMutedText,
        cursorColor = primary,
        focusedPlaceholderColor = appSoftText,
        unfocusedPlaceholderColor = appSoftText,
    )
}

@Composable
private fun AppealHistoryCard(item: AppealHistoryUi) {
    val colorScheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "${item.date}  ${item.title}",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp, lineHeight = 19.sp),
            color = colorScheme.onSurface
        )
        Text(
            text = item.typeLabel,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = colorScheme.appSoftText
        )
        Text(
            text = item.description,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = colorScheme.appMutedText
        )
        item.answer?.let { answer ->
            Text(
                text = answer,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = if (item.isPending) colorScheme.appCriticalText else colorScheme.primary
            )
        }
    }
}

@Composable
private fun DataStateCard(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomMenuContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                shadowElevation = animatedShadow(7.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, lineHeight = 27.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.appMutedText
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.appSecondarySurface
                    ) {
                        Text(
                            text = "Повторить",
                            modifier = Modifier
                                .clickable(onClick = onRetry)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteImageSurface(
    imageUrl: String?,
    fallbackColors: List<Color>,
    modifier: Modifier = Modifier,
) {
    if (!imageUrl.isNullOrBlank()) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier.background(Brush.linearGradient(colors = fallbackColors))
        )
    }
}

@Composable
private fun EventImageCollage(
    imageUrls: List<String>,
    fallbackColors: List<Color>,
    modifier: Modifier = Modifier,
) {
    val images = imageUrls.filter { it.isNotBlank() }.take(3)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(Brush.linearGradient(colors = fallbackColors))
    ) {
        when (images.size) {
            0 -> Unit
            1 -> {
                RemoteImageSurface(
                    imageUrl = images.first(),
                    fallbackColors = fallbackColors,
                    modifier = Modifier.fillMaxSize()
                )
            }
            2 -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    images.forEach { url ->
                        RemoteImageSurface(
                            imageUrl = url,
                            fallbackColors = fallbackColors,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
            else -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RemoteImageSurface(
                        imageUrl = images[0],
                        fallbackColors = fallbackColors,
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RemoteImageSurface(
                            imageUrl = images[1],
                            fallbackColors = fallbackColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        RemoteImageSurface(
                            imageUrl = images[2],
                            fallbackColors = fallbackColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBar(
    selectedTab: HomeTab,
    profileExpanded: Boolean,
    onTabSelected: (HomeTab) -> Unit,
    isAuthorized: Boolean,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onProfileSectionClick: (ProfileSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        ProfileActionColumn(
            expanded = profileExpanded,
            isAuthorized = isAuthorized,
            onLoginClick = onLoginClick,
            onRegisterClick = onRegisterClick,
            onProfileSectionClick = onProfileSectionClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 68.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            color = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(colorScheme.appChromeBrush())
                    .border(1.dp, colorScheme.appChromeBorder, RoundedCornerShape(32.dp))
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                HomeTab.entries.forEach { tab ->
                    val selected = tab == selectedTab || (tab == HomeTab.Profile && profileExpanded)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                if (selected) {
                                    colorScheme.appSelectedChromeBrush()
                                } else {
                                    Brush.linearGradient(
                                        colors = listOf(Color.Transparent, Color.Transparent)
                                    )
                                }
                            )
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 2.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (selected) colorScheme.primary else colorScheme.appMutedText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(id = tab.titleResId),
                            color = if (selected) colorScheme.primary else colorScheme.appMutedText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                lineHeight = 10.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileActionColumn(
    expanded: Boolean,
    isAuthorized: Boolean,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onProfileSectionClick: (ProfileSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = expanded,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = 220, easing = LinearEasing)) +
            slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = tween(durationMillis = 260)
            ),
        exit = fadeOut(animationSpec = tween(durationMillis = 160)) +
            slideOutVertically(
                targetOffsetY = { it / 3 },
                animationSpec = tween(durationMillis = 180)
            )
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isAuthorized) {
                ProfileActionButton(
                    title = "Личные данные",
                    icon = Icons.Rounded.AccountCircle,
                    onClick = { onProfileSectionClick(ProfileSection.PersonalData) }
                )
                ProfileActionButton(
                    title = "Мероприятия",
                    icon = Icons.Rounded.Event,
                    onClick = { onProfileSectionClick(ProfileSection.Events) }
                )
                ProfileActionButton(
                    title = "Преференции",
                    icon = Icons.Rounded.CardGiftcard,
                    onClick = { onProfileSectionClick(ProfileSection.Preferences) }
                )
                ProfileActionButton(
                    title = "База знаний",
                    icon = Icons.Rounded.Search,
                    onClick = { onProfileSectionClick(ProfileSection.KnowledgeBase) }
                )
                ProfileActionButton(
                    title = "Подать обращение",
                    icon = Icons.Rounded.Campaign,
                    onClick = { onProfileSectionClick(ProfileSection.Appeals) }
                )
            } else {
                ProfileActionButton(
                    title = "Регистрация",
                    icon = Icons.Rounded.PersonAdd,
                    onClick = onRegisterClick
                )
                ProfileActionButton(
                    title = "Войти",
                    icon = Icons.AutoMirrored.Rounded.Login,
                    onClick = onLoginClick
                )
            }
        }
    }
}

@Composable
private fun ProfileActionButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(colorScheme.appChromeBrush())
                .border(1.dp, colorScheme.appChromeBorder, RoundedCornerShape(22.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
                color = colorScheme.onSurface
            )
        }
    }
}

private fun openMapChooser(context: Context) {
    val address = "г. Хабаровск, улица Запарина, 1"
    val intents = listOf(
        Intent(Intent.ACTION_VIEW, Uri.parse("dgis://2gis.ru/search/${Uri.encode(address)}"))
            .setPackage("ru.dublgis.dgismobile"),
        Intent(Intent.ACTION_VIEW, Uri.parse("yandexmaps://maps.yandex.ru/?text=${Uri.encode(address)}"))
            .setPackage("ru.yandex.yandexmaps")
    ).filter { it.resolveActivity(context.packageManager) != null }

    when {
        intents.isEmpty() -> context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://yandex.ru/maps/?text=${Uri.encode(address)}"))
        )
        intents.size == 1 -> context.startActivity(intents.first())
        else -> {
            val chooser = Intent.createChooser(intents.first(), "Открыть адрес в карте")
            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, intents.drop(1).toTypedArray())
            context.startActivity(chooser)
        }
    }
}

private fun openExternalUrl(context: Context, url: String) {
    val normalizedUrl = if (url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)) {
        url
    } else {
        "https://$url"
    }
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalizedUrl)))
}

private fun defaultKnowledgeBaseTopics(): List<KnowledgeTopicUi> {
    val articles = listOf(
        KnowledgeArticleUi(
            id = "default-health",
            title = "Профилактика и самочувствие",
            description = "Базовые памятки и материалы появятся здесь после заполнения базы знаний.",
            content = "Материал появится после добавления записей в базу знаний.",
            mediaLabel = "текст",
            startColor = Color(0xFFE8F4FF),
            endColor = Color(0xFFB7D9FF),
            headerTitle = "Здоровье",
            subtopicTitle = "Профилактика",
        ),
        KnowledgeArticleUi(
            id = "default-sport",
            title = "Тренировки и мероприятия",
            description = "Раздел для спортивных тем и полезных инструкций.",
            content = "Материал появится после добавления записей в базу знаний.",
            mediaLabel = "текст",
            startColor = Color(0xFFF5F1FF),
            endColor = Color(0xFFEAF5FF),
            headerTitle = "Спорт",
            subtopicTitle = "Тренировки",
        ),
    )
    return articles.toKnowledgeTopicGroups()
}

private fun List<KnowledgeArticleUi>.toKnowledgeTopicGroups(): List<KnowledgeTopicUi> =
    groupBy { it.headerTitle }
        .map { (header, headerArticles) ->
            KnowledgeTopicUi(
                title = header,
                icon = Icons.Rounded.ConfirmationNumber,
                children = headerArticles
                    .groupBy { it.subtopicTitle }
                    .map { (subtopic, subtopicArticles) ->
                        KnowledgeSubtopicUi(subtopic, subtopicArticles)
                    }
            )
        }

private fun KnowledgeTopicUi.visibleMaterialCount(): Int =
    children.size + listOfNotNull(article).size

private fun KnowledgeSubtopicUi.visibleMaterialCount(): Int =
    articles.size + listOfNotNull(article).size

private fun KnowledgeSubtopicUi.hasFileAttachments(): Boolean =
    article?.fileAttachments?.isNotEmpty() == true || articles.any { it.fileAttachments.isNotEmpty() }

private fun Int.formatKnowledgeMaterialCount(): String {
    val lastTwo = this % 100
    val last = this % 10
    val word = when {
        lastTwo in 11..14 -> "материалов"
        last == 1 -> "материал"
        last in 2..4 -> "материала"
        else -> "материалов"
    }
    return "$this $word"
}

private fun KnowledgeSubtopicUi.primaryArticle(): KnowledgeArticleUi? =
    article ?: articles.singleOrNull()

private fun List<KnowledgeTopicUi>.searchKnowledgeArticles(query: String): List<KnowledgeArticleUi> {
    val normalizedQuery = query.trim().lowercase()
    if (normalizedQuery.isBlank()) return emptyList()
    return flatMap { topic ->
        (listOfNotNull(topic.article) + topic.children.flatMap { subtopic ->
            listOfNotNull(subtopic.article) + subtopic.articles
        }).filter { article ->
                listOf(
                    topic.title,
                    article.title,
                    article.description,
                    article.content,
                    article.mediaLabel,
                ).any { value -> value.lowercase().contains(normalizedQuery) }
            }
    }.distinctBy { it.id }
}

private fun List<KnowledgeCardUi>.toKnowledgeTopics(): List<KnowledgeTopicUi> {
    val byParent = filter { it.parentId != null }
        .groupBy { it.parentId.orEmpty() }
    val rootItems = filter { it.parentId == null || none { parent -> parent.id == it.parentId } }

    if (byParent.isNotEmpty() && rootItems.isNotEmpty()) {
        return rootItems.mapIndexed { rootIndex, root ->
            val directChildren = byParent[root.id].orEmpty()
            val rootArticle = root.takeIf { it.hasKnowledgeArticleContent() }?.toKnowledgeArticle(rootIndex)
            val subtopics = directChildren
                .filter { child -> byParent[child.id].orEmpty().isNotEmpty() }
                .map { child ->
                    KnowledgeSubtopicUi(
                        title = child.title,
                        article = child.takeIf { it.hasKnowledgeArticleContent() }?.toKnowledgeArticle(rootIndex),
                        articles = buildList {
                            addAll(
                                byParent[child.id].orEmpty()
                                    .mapIndexed { index, item -> item.toKnowledgeArticle(rootIndex + index) }
                            )
                        }
                    )
                }
            val leafSubtopics = directChildren
                .filter { child -> byParent[child.id].orEmpty().isEmpty() }
                .mapIndexed { index, child ->
                    KnowledgeSubtopicUi(
                        title = child.title,
                        article = child.takeIf { it.hasKnowledgeArticleContent() }?.toKnowledgeArticle(rootIndex + index),
                        articles = emptyList(),
                    )
                }
            KnowledgeTopicUi(
                title = root.title,
                icon = Icons.Rounded.ConfirmationNumber,
                article = rootArticle,
                children = (subtopics + leafSubtopics).let { children ->
                    when {
                        children.isNotEmpty() -> children
                        rootArticle != null -> emptyList()
                        else -> listOf(
                            KnowledgeSubtopicUi(
                                "Общее",
                                articles = emptyList(),
                                article = root.toKnowledgeArticle(rootIndex)
                            )
                        )
                    }
                }
            )
        }
    }

    val articles = mapIndexed { index, item -> item.toKnowledgeArticle(index) }
    return articles.toKnowledgeTopicGroups()
}

private fun KnowledgeCardUi.hasKnowledgeArticleContent(): Boolean {
    val normalizedContent = content.trim()
    return normalizedContent.isNotBlank() && normalizedContent != title.trim() && normalizedContent != createdAt.orEmpty()
}

private fun KnowledgeCardUi.toKnowledgeArticle(index: Int): KnowledgeArticleUi {
    val parts = title.split("/", ">", ":", limit = 3).map { it.trim() }.filter { it.isNotBlank() }
    val structuredContentBlocks = blocks.toKnowledgeContentBlocks()
    val fallbackUrlEntries = content.extractUrlEntries()
        .map { it.copy(url = it.url.normalizeKnowledgeMediaUrl()) }
        .filterNot { it.url.isYouTubeUrl() }
    val fallbackUrls = fallbackUrlEntries.map { it.url }
    val fallbackImageUrls = fallbackUrls.filter { it.isImageUrl() }
    val fallbackVideoUrls = fallbackUrls.filter { it.isVideoUrl() }
    val fallbackFileAttachments = fallbackUrlEntries
        .map { it.copy(url = it.url.normalizeKnowledgeMediaUrl()) }
        .filterNot { it.url in fallbackImageUrls || it.url in fallbackVideoUrls }
        .map { KnowledgeFileUi(label = it.label ?: it.url.toKnowledgeLinkLabel("Файл"), url = it.url) }
    val contentBlocks = structuredContentBlocks.ifEmpty { content.toKnowledgeContentBlocks() }
    val imageUrls = contentBlocks.filterIsInstance<KnowledgeContentBlock.Image>().map { it.url }.ifEmpty { fallbackImageUrls }
    val videoUrls = contentBlocks.filterIsInstance<KnowledgeContentBlock.Video>().map { it.url }.ifEmpty { fallbackVideoUrls }
    val fileAttachments = contentBlocks
        .filterIsInstance<KnowledgeContentBlock.File>()
        .map { KnowledgeFileUi(label = it.label, url = it.url) }
        .ifEmpty { fallbackFileAttachments }
    val cleanContent = contentBlocks
        .filterIsInstance<KnowledgeContentBlock.Text>()
        .joinToString("\n\n") { it.text }
        .ifBlank { content.withoutRawUrls() }
    val colors = knowledgeArticleGradients[index % knowledgeArticleGradients.size]
    return KnowledgeArticleUi(
        id = id,
        headerTitle = parts.getOrNull(0) ?: "Материалы",
        subtopicTitle = parts.getOrNull(1) ?: "Общее",
        title = parts.getOrNull(2) ?: parts.getOrNull(1) ?: title,
        description = cleanContent.take(140).ifBlank { createdAt ?: "Материал базы знаний" },
        content = cleanContent,
        imageUrls = imageUrls,
        videoUrls = videoUrls,
        fileAttachments = fileAttachments,
        contentBlocks = contentBlocks,
        mediaLabel = listOfNotNull(
            imageUrls.takeIf { it.isNotEmpty() }?.let { "фото" },
            videoUrls.takeIf { it.isNotEmpty() }?.let { "видео" },
            fileAttachments.takeIf { it.isNotEmpty() }?.let { "файлы" },
        ).ifEmpty { listOf("текст") }.joinToString(", "),
        startColor = colors.first(),
        endColor = colors.last(),
    )
}

private fun List<ActivityKnowledgeBlock>.toKnowledgeContentBlocks(): List<KnowledgeContentBlock> =
    mapNotNull { block ->
        val type = block.type.lowercase(Locale.ROOT)
        val url = block.url?.normalizeKnowledgeMediaUrl()
        if (type == "text") {
            return@mapNotNull block.text?.takeIf { it.isNotBlank() }?.let(KnowledgeContentBlock::Text)
        }
        val normalizedUrl = url?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        if (normalizedUrl.isYouTubeUrl()) return@mapNotNull null
        val label = block.label?.takeIf { it.isNotBlank() }
            ?: block.fileName?.takeIf { it.isNotBlank() }
            ?: normalizedUrl.toKnowledgeLinkLabel(
                when {
                    normalizedUrl.isImageUrl() -> "Изображение"
                    normalizedUrl.isVideoUrl() -> "Видео"
                    else -> "Файл"
                }
            )
        when {
            type == "image" || normalizedUrl.isImageUrl() -> KnowledgeContentBlock.Image(url = normalizedUrl, label = label)
            type == "video" || normalizedUrl.isVideoUrl() -> KnowledgeContentBlock.Video(url = normalizedUrl, label = label)
            else -> KnowledgeContentBlock.File(url = normalizedUrl, label = label)
        }
    }

private fun String.toKnowledgeContentBlocks(): List<KnowledgeContentBlock> {
    val blocks = mutableListOf<KnowledgeContentBlock>()
    val currentBlock = mutableListOf<String>()

    fun flushBlock() {
        val block = currentBlock.joinToString("\n").trim()
        currentBlock.clear()
        if (block.isBlank()) return
        val urls = knowledgeUrlRegex.findAll(block).map { it.value.trimEnd('.', ',', ')', ']') }.distinct().toList()
        if (urls.isEmpty()) {
            if (!block.isGenericKnowledgeLinkLabel()) {
                blocks += KnowledgeContentBlock.Text(block)
            }
            return
        }

        val lines = block.lines().map { it.trim() }.filter { it.isNotBlank() }
        val pendingText = mutableListOf<String>()

        fun flushText() {
            val text = pendingText.joinToString("\n").trim()
            pendingText.clear()
            if (text.isNotBlank() && !text.isGenericKnowledgeLinkLabel()) {
                blocks += KnowledgeContentBlock.Text(text)
            }
        }

        lines.forEach { line ->
            val lineUrls = knowledgeUrlRegex.findAll(line).map { it.value.trimEnd('.', ',', ')', ']') }.distinct().toList()
            if (lineUrls.isEmpty()) {
                pendingText += line
                return@forEach
            }

            val lineWithoutUrls = knowledgeUrlRegex.replace(line, "")
                .withoutInlineGenericKnowledgeLabels()
                .withoutAdjacentRepeatedKnowledgeFragments()
                .trim()
            val isStandaloneUrlLine = lineWithoutUrls.isBlank()
            val labelFromPrevious = if (isStandaloneUrlLine) {
                pendingText.lastOrNull()
                    ?.takeIf { it.length <= 80 && !it.isGenericKnowledgeLinkLabel() && !knowledgeUrlRegex.containsMatchIn(it) }
                    ?.also { pendingText.removeAt(pendingText.lastIndex) }
            } else {
                null
            }

            flushText()
            if (!isStandaloneUrlLine && !lineWithoutUrls.isGenericKnowledgeLinkLabel()) {
                blocks += KnowledgeContentBlock.Text(lineWithoutUrls)
            }

            lineUrls.forEach { rawUrl ->
                val url = rawUrl.normalizeKnowledgeMediaUrl()
                if (url.isYouTubeUrl()) return@forEach
                val label = labelFromPrevious ?: url.toKnowledgeLinkLabel(
                    when {
                        url.isImageUrl() -> "Изображение"
                        url.isVideoUrl() -> "Видео"
                        else -> "Файл"
                    }
                )
                blocks += when {
                    url.isImageUrl() -> KnowledgeContentBlock.Image(url = url, label = label)
                    url.isVideoUrl() -> KnowledgeContentBlock.Video(url = url, label = label)
                    else -> KnowledgeContentBlock.File(url = url, label = label)
                }
            }
        }
        flushText()
    }

    lines().forEach { line ->
        if (line.isBlank()) {
            flushBlock()
        } else {
            currentBlock += line
        }
    }
    flushBlock()
    return blocks
}

private fun String.extractUrlEntries(): List<KnowledgeUrlEntry> {
    val result = mutableListOf<KnowledgeUrlEntry>()
    val lines = lines()
    lines.forEachIndexed { index, line ->
        knowledgeUrlRegex.findAll(line).forEach { match ->
            val url = match.value.trimEnd('.', ',', ')', ']')
            val label = lines.getOrNull(index - 1)
                ?.trim()
                ?.takeIf { !knowledgeUrlRegex.containsMatchIn(it) && it.length <= 80 }
                ?.takeIf { !it.isGenericKnowledgeLinkLabel() }
            result += KnowledgeUrlEntry(label = label, url = url)
        }
    }
    return result.distinctBy { it.url }
}

private fun String.withoutRawUrls(): String =
    lines()
        .filterNot { line -> knowledgeUrlRegex.containsMatchIn(line) }
        .joinToString("\n")
        .replace(Regex("""\n{3,}"""), "\n\n")
        .trim()

private fun String.toKnowledgeLinkLabel(fallback: String): String {
    val decoded = runCatching { Uri.decode(substringAfterLast('/').substringBefore('?')) }.getOrDefault("")
    return decoded.takeIf { it.isNotBlank() } ?: fallback
}

private fun String.normalizeKnowledgeMediaUrl(): String {
    val value = trim()
    if (value.isBlank()) return value

    val proxyBase = BuildConfig.API_BASE_URL.removeSuffix("wp-json/").removeSuffix("/")
    val knownHosts = setOf("profuniontr.local", "transneft.local")

    return runCatching {
        val uri = URI(value)
        val host = uri.host?.lowercase(Locale.ROOT)
        when {
            host in knownHosts -> "$proxyBase${uri.rawPath.orEmpty()}${uri.rawQuery?.let { "?$it" }.orEmpty()}"
            value.startsWith("/wp-content/", ignoreCase = true) -> "$proxyBase$value"
            else -> value
        }
    }.getOrElse {
        if (value.startsWith("/wp-content/", ignoreCase = true)) "$proxyBase$value" else value
    }
}

private fun String.isImageUrl(): Boolean =
    substringBefore('?')
        .substringBefore('#')
        .lowercase()
        .let { it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".png") || it.endsWith(".webp") || it.endsWith(".gif") }

private fun String.isVideoUrl(): Boolean =
    lowercase().let { lower ->
        val path = lower.substringBefore('?').substringBefore('#')
        path.endsWith(".mp4") || lower.contains("youtube.com") || lower.contains("youtu.be") || lower.contains("rutube.ru") || lower.contains("vkvideo.ru")
    }

private fun String.isYouTubeUrl(): Boolean =
    lowercase().let { lower -> lower.contains("youtube.com") || lower.contains("youtu.be") }

private val knowledgeUrlRegex = Regex("""https?://[^\s<>"']+""")
private fun String.isGenericKnowledgeLinkLabel(): Boolean {
    val normalized = trim()
        .lowercase(Locale("ru"))
        .replace('ё', 'е')
        .replace(Regex("""[\s:;.,\-]+"""), " ")
        .trim()
    if (normalized.isBlank()) return false
    if (normalized in genericKnowledgeLinkLabels) return true
    val parts = normalized.split(" ").filter { it.isNotBlank() }
    return parts.isNotEmpty() && parts.all { it in genericKnowledgeLinkLabelWords }
}

private fun String.withoutInlineGenericKnowledgeLabels(): String =
    replace(genericKnowledgeInlineLabelRegex, " ")
        .replace(Regex("""\s{2,}"""), " ")
        .trim()

private fun String.withoutAdjacentRepeatedKnowledgeFragments(): String {
    var result = this
    repeat(2) {
        for (wordCount in 12 downTo 3) {
            val duplicatePattern = Regex(
                """(?iu)(^|[\s.?!;:])((?:[\p{L}\p{N}«»()\-—]+[\s]+){${wordCount - 1}}[\p{L}\p{N}«»()\-—]+)(\s+)\2(?=$|[\s.?!;:])"""
            )
            result = duplicatePattern.replace(result) { match ->
                "${match.groupValues[1]}${match.groupValues[2]}"
            }
        }
    }
    return result.replace(Regex("""\s{2,}"""), " ").trim()
}

private val genericKnowledgeLinkLabels = setOf(
    "медиа",
    "медия",
    "видео",
    "встроенное видео",
    "файл",
    "прикрепленный файл",
)
private val genericKnowledgeLinkLabelWords = setOf("медиа", "медия", "видео", "файл", "прикрепленный", "встроенное")
private val genericKnowledgeInlineLabelRegex = Regex(
    """(?iu)(^|[\s:;.,\-])(?:медиа|медия|встроенное\s+видео|прикрепленный\s+файл|видео|файл)(?=$|[\s:;.,\-])"""
)

private val knowledgeArticleGradients = listOf(
    listOf(Color(0xFFE8F4FF), Color(0xFFB7D9FF)),
    listOf(Color(0xFFFFF4F6), Color(0xFFEAF4FF)),
    listOf(Color(0xFFF5F1FF), Color(0xFFEAF5FF)),
)

private fun String.toLocalDateOrNull(): LocalDate? {
    val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
    return try {
        LocalDate.parse(this, formatter)
    } catch (_: DateTimeParseException) {
        null
    }
}

private fun homeTitle(
    tab: HomeTab,
    profileSection: ProfileSection? = null,
): String = when (tab) {
    HomeTab.News -> "Новости"
    HomeTab.Activity -> "Деятельность"
    HomeTab.About -> "О нас"
    HomeTab.Profile -> profileSection?.title ?: "Профиль"
}

private val bottomMenuContentPadding = 160.dp

private data class HomeBackEntry(
    val tab: HomeTab,
    val profileSection: ProfileSection?,
    val eventId: String?,
)

private data class KnowledgeTopicUi(
    val title: String,
    val icon: ImageVector,
    val children: List<KnowledgeSubtopicUi>,
    val article: KnowledgeArticleUi? = null,
)

private data class KnowledgeSubtopicUi(
    val title: String,
    val articles: List<KnowledgeArticleUi>,
    val article: KnowledgeArticleUi? = null,
)

private data class KnowledgeArticleUi(
    val id: String,
    val title: String,
    val description: String,
    val content: String = description,
    val imageUrls: List<String> = emptyList(),
    val videoUrls: List<String> = emptyList(),
    val fileAttachments: List<KnowledgeFileUi> = emptyList(),
    val contentBlocks: List<KnowledgeContentBlock> = emptyList(),
    val mediaLabel: String,
    val startColor: Color,
    val endColor: Color,
    val headerTitle: String = "Материалы",
    val subtopicTitle: String = "Общее",
)

private sealed interface KnowledgeContentBlock {
    data class Text(val text: String) : KnowledgeContentBlock
    data class Image(val url: String, val label: String) : KnowledgeContentBlock
    data class Video(val url: String, val label: String) : KnowledgeContentBlock
    data class File(val url: String, val label: String) : KnowledgeContentBlock
}

private data class KnowledgeUrlEntry(
    val label: String?,
    val url: String,
)

private data class KnowledgeFileUi(
    val label: String,
    val url: String,
)

private enum class ProfileSection(
    val title: String,
    val description: String,
    val highlights: List<String>,
) {
    PersonalData(
        title = "Личные данные",
        description = "Здесь будут отображаться персональные данные сотрудника и сведения о членстве в профсоюзе.",
        highlights = listOf("Фото", "Email", "Дата вступления")
    ),
    Events(
        title = "Мероприятия",
        description = "Здесь появится расписание корпоративных мероприятий, регистрация на события и вся актуальная информация по участию.",
        highlights = listOf("Календарь событий", "Регистрация", "Напоминания")
    ),
    Preferences(
        title = "Преференции",
        description = "В этом разделе будут доступны корпоративные предложения, партнерские программы и специальные условия для сотрудников.",
        highlights = listOf("Скидки", "Партнеры", "Спецпредложения")
    ),
    KnowledgeBase(
        title = "База знаний",
        description = "Тематическая библиотека полезных материалов для сотрудников.",
        highlights = listOf("Здоровье", "Спорт", "Развлечения")
    ),
    Appeals(
        title = "Подать обращение",
        description = "Здесь будет форма для обращений, отслеживание статуса заявок и история ваших запросов.",
        highlights = listOf("Новая заявка", "Статус", "История обращений")
    ),
}
