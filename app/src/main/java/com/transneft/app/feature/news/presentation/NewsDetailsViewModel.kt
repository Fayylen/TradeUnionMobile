package com.transneft.app.feature.news.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.transneft.app.app.AppDestination
import com.transneft.app.core.common.AppResult
import com.transneft.app.feature.home.domain.model.HomeNewsDetails
import com.transneft.app.feature.home.domain.usecase.GetNewsDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class NewsDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getNewsDetailsUseCase: GetNewsDetailsUseCase,
) : ViewModel() {

    private val newsId: String = savedStateHandle.get<String>(AppDestination.NewsDetails.ARG_NEWS_ID).orEmpty()

    private val _uiState = MutableStateFlow(NewsDetailsUiState())
    val uiState: StateFlow<NewsDetailsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (newsId.isBlank()) {
            _uiState.value = NewsDetailsUiState(
                isLoading = false,
                errorMessage = "Не удалось определить идентификатор новости."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = NewsDetailsUiState(isLoading = true)
            when (val result = getNewsDetailsUseCase(newsId)) {
                is AppResult.Success -> _uiState.value = result.data.toUi()
                is AppResult.Error -> _uiState.value = NewsDetailsUiState(
                    isLoading = false,
                    errorMessage = result.message
                )
            }
        }
    }
}

private fun HomeNewsDetails.toUi(): NewsDetailsUiState = NewsDetailsUiState(
    isLoading = false,
    title = title,
    date = createdAt?.formatNewsDate() ?: "Дата уточняется",
    content = content,
    imageUrls = imageUrls,
)

private fun String.formatNewsDate(): String {
    val input = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    val output = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
    return try {
        LocalDateTime.parse(this, input).format(output)
    } catch (_: DateTimeParseException) {
        this
    }
}
