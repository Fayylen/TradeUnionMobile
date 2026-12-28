package com.transneft.app.feature.home.domain.usecase

import com.transneft.app.feature.home.domain.repository.HomeContentRepository
import javax.inject.Inject

class CreateAppealUseCase @Inject constructor(
    private val repository: HomeContentRepository,
) {
    suspend operator fun invoke(
        subject: String,
        type: String,
        message: String,
        isAnonymous: Boolean,
    ) = repository.createAppeal(
        subject = subject,
        type = type,
        message = message,
        isAnonymous = isAnonymous,
    )
}
