package com.transneft.app.feature.news.presentation

data class NewsDetailsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val title: String = "",
    val date: String = "",
    val content: String = "",
    val imageUrls: List<String> = emptyList(),
)
