package com.transneft.app.feature.home.domain.usecase

import com.transneft.app.feature.home.domain.repository.HomeContentRepository
import javax.inject.Inject

class GetNewsUseCase @Inject constructor(
    private val repository: HomeContentRepository,
) {
    suspend operator fun invoke(isAuthorized: Boolean) = repository.getNews(isAuthorized)
}
