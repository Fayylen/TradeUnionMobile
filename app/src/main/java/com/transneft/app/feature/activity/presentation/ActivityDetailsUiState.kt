package com.transneft.app.feature.activity.presentation

data class ActivityDetailsUiState(
    val isLoading: Boolean = true,
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val errorMessage: String? = null,
)
