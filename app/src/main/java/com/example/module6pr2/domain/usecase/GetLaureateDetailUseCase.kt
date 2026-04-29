package com.example.module6pr2.domain.usecase

import com.example.module6pr2.domain.model.LaureateDetail
import com.example.module6pr2.domain.model.LaureateSummary
import com.example.module6pr2.domain.repository.NobelRepository

class GetLaureateDetailUseCase(
    private val repository: NobelRepository
) {
    suspend operator fun invoke(summary: LaureateSummary): LaureateDetail {
        return repository.getLaureateDetail(
            laureateId = summary.id,
            awardYear = summary.awardYear,
            categoryLabel = summary.categoryLabel
        )
    }
}
