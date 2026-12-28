package com.transneft.app.feature.activity.presentation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.transneft.app.feature.home.presentation.KnowledgeCardUi
import kotlinx.coroutines.delay

@Composable
fun ActivityTabContent(
    items: List<KnowledgeCardUi>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onOpenActivity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val directions = remember(items) {
        items.mapIndexed { index, item ->
            ActivityDirectionUiModel(
                id = item.id,
                title = item.title,
                background = activityGradient(index),
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Направления деятельности",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold,
                    hyphens = Hyphens.Auto,
                    lineBreak = LineBreak.Heading
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (isLoading && directions.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Загружаем направления деятельности.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            return@LazyColumn
        }

        if (directions.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRetry),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Данные не загрузились",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = errorMessage ?: "Нажмите, чтобы повторить загрузку.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            return@LazyColumn
        }

        itemsIndexed(directions.chunked(3)) { rowIndex, rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEachIndexed { itemIndex, item ->
                    ActivityDirectionCard(
                        item = item,
                        modifier = Modifier.weight(1f),
                        animationIndex = rowIndex * 3 + itemIndex,
                        onClick = { onOpenActivity(item.id) }
                    )
                }

                repeat(3 - rowItems.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ActivityDirectionCard(
    item: ActivityDirectionUiModel,
    animationIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(animationIndex * 70L)
        isVisible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
        label = "activityAlpha"
    )
    val translationY by animateFloatAsState(
        targetValue = if (isVisible) 0f else 36f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
        label = "activityTranslation"
    )
    val translationX by animateFloatAsState(
        targetValue = if (isVisible) 0f else if (animationIndex % 2 == 0) -20f else 20f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 240f),
        label = "activityTranslationX"
    )
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 280f),
        label = "activityScale"
    )

    Surface(
        modifier = modifier
            .height(154.dp)
            .graphicsLayer {
                this.alpha = alpha
                this.translationY = translationY
                this.translationX = translationX
                scaleX = scale
                scaleY = scale
            }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
                .background(item.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.05f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.08f)
                            )
                        )
                    )
            )

            Text(
                text = item.title,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 12.dp, vertical = 13.dp),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Bold,
                    hyphens = Hyphens.Auto,
                    lineBreak = LineBreak.Heading
                ),
                color = Color.White,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Icon(
                imageVector = Icons.Rounded.NorthEast,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            )
        }
    }
}

private fun activityGradient(index: Int): Brush {
    val palettes = listOf(
        listOf(Color(0xFF0A5EA8), Color(0xFF4E5C92)),
        listOf(Color(0xFF62558B), Color(0xFF944A66)),
        listOf(Color(0xFFB53D4E), Color(0xFFF33A2F)),
        listOf(Color(0xFF0D5FA9), Color(0xFF3F78B2)),
        listOf(Color(0xFF6E5A8E), Color(0xFFB24665)),
        listOf(Color(0xFFC1454B), Color(0xFFFF402B)),
    )
    return Brush.linearGradient(colors = palettes[index % palettes.size])
}

private data class ActivityDirectionUiModel(
    val id: String,
    val title: String,
    val background: Brush,
)
