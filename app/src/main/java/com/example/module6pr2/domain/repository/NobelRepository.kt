package com.example.module6pr2.domain.repository

import com.example.module6pr2.domain.model.LaureateDetail
import com.example.module6pr2.domain.model.LaureateSummary

interface NobelRepository {
    suspend fun getLaureates(year: Int?): List<LaureateSummary>

    suspend fun getLaureateDetail(
        laureateId: String,
        awardYear: String,
        categoryLabel: String
    ): LaureateDetail
}
