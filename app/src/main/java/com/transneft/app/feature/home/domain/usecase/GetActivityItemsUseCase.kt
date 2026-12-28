package com.transneft.app.feature.home.domain.usecase

import com.transneft.app.feature.home.domain.repository.HomeContentRepository
import javax.inject.Inject

class GetActivityItemsUseCase @Inject constructor(
    private val repository: HomeContentRepository,
) {
    suspend operator fun invoke() = repository.getActivityItems()
}
