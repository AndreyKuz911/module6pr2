package com.example.module6pr2.domain.model

data class LaureateDetail(
    val id: String,
    val fullName: String,
    val awardYear: String,
    val categoryLabel: String,
    val motivation: String,
    val birthCountry: String?,
    val birthPlace: String?,
    val photoUrl: String?,
    val referenceUrl: String?
)
