package com.transneft.app.feature.home.presentation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.ui.graphics.vector.ImageVector
import com.transneft.app.R

enum class HomeTab(
    @StringRes val titleResId: Int,
    val icon: ImageVector,
) {
    News(
        titleResId = R.string.home_news,
        icon = Icons.AutoMirrored.Rounded.Article
    ),
    Activity(
        titleResId = R.string.home_activity,
        icon = Icons.Rounded.BusinessCenter
    ),
    About(
        titleResId = R.string.home_about,
        icon = Icons.Rounded.Info
    ),
    Profile(
        titleResId = R.string.home_profile,
        icon = Icons.Rounded.AccountCircle
    )
}
