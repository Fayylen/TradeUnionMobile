package com.transneft.app.feature.activity.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.transneft.app.app.AppDestination
import com.transneft.app.core.common.AppResult
import com.transneft.app.feature.home.domain.usecase.GetActivityDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ActivityDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getActivityDetailsUseCase: GetActivityDetailsUseCase,
) : ViewModel() {

    private val activityId: String = savedStateHandle.get<String>(AppDestination.ActivityDetails.ARG_ACTIVITY_ID).orEmpty()

    private val _uiState = MutableStateFlow(ActivityDetailsUiState())
    val uiState: StateFlow<ActivityDetailsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ActivityDetailsUiState(isLoading = true)
            when (val result = getActivityDetailsUseCase(activityId)) {
                is AppResult.Success -> {
                    val item = result.data
                    val blocksText = item.blocks
                        .mapNotNull { it.text?.takeIf(String::isNotBlank) }
                        .joinToString(separator = "\n\n")
                    _uiState.value = ActivityDetailsUiState(
                        isLoading = false,
                        title = item.title,
                        description = blocksText.ifBlank {
                            item.content ?: "Описание направления пока не заполнено."
                        },
                        date = item.createdAt.orEmpty(),
                    )
                }
                is AppResult.Error -> {
                    _uiState.value = ActivityDetailsUiState(
                        isLoading = false,
                        title = "Направление деятельности",
                        description = "Не удалось загрузить данные выбранного направления.",
                        errorMessage = result.message,
                    )
                }
            }
        }
    }
}
