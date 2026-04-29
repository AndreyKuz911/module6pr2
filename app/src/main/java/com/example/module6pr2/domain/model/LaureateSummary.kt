package com.example.module6pr2.domain.model

data class LaureateSummary(
    val id: String,
    val awardYear: String,
    val category: NobelCategory,
    val categoryLabel: String,
    val fullName: String,
    val motivation: String,
    val shortMotivation: String
)
