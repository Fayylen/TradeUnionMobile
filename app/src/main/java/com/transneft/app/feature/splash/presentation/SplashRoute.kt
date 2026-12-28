package com.transneft.app.feature.splash.presentation

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.transneft.app.R
import com.transneft.app.core.designsystem.theme.BrandSecondary
import com.transneft.app.core.designsystem.theme.SplashOverlayBottom
import com.transneft.app.core.designsystem.theme.SplashOverlayTop
import com.transneft.app.core.designsystem.theme.SplashSurface

@Composable
fun SplashRoute(
    shouldWaitForProfileContent: Boolean,
    isProfileContentReady: Boolean,
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(
        uiState.isReadyToNavigate,
        shouldWaitForProfileContent,
        isProfileContentReady,
    ) {
        val canNavigate = uiState.isReadyToNavigate &&
            (
                !shouldWaitForProfileContent ||
                    isProfileContentReady
                )

        if (canNavigate) {
            onSplashFinished()
        }
    }

    SplashScreen(
        modifier = modifier,
        gifResId = R.drawable.theme,
        logoResId = R.drawable.logo
    )
}

@Composable
private fun SplashScreen(
    @DrawableRes gifResId: Int,
    @DrawableRes logoResId: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SplashSurface)
    ) {
        SplashGifBackground(gifResId = gifResId)
        SplashGradientOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.44f))

            Image(
                painter = painterResource(id = logoResId),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .alpha(0.98f)
            )

            Spacer(modifier = Modifier.weight(0.18f))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(58.dp),
                    color = BrandSecondary,
                    strokeWidth = 5.dp,
                    trackColor = Color.White.copy(alpha = 0.18f)
                )
            }

            Spacer(modifier = Modifier.weight(0.46f))
        }
    }
}

@Composable
private fun SplashGifBackground(
    @DrawableRes gifResId: Int,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val imageLoader = ImageLoader.Builder(context)
        .components {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add(ImageDecoderDecoder.Factory())
            } else {
                add(GifDecoder.Factory())
            }
        }
        .build()

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(gifResId)
            .crossfade(true)
            .build(),
        imageLoader = imageLoader,
        contentDescription = null,
        modifier = modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        alignment = Alignment.Center
    )
}

@Composable
private fun SplashGradientOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SplashOverlayTop,
                        Color.Transparent,
                        SplashOverlayBottom
                    )
                )
            )
    )
}
