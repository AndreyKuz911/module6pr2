package com.example.module6pr2.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val username: String,
    val password: String
)

@Serializable
data class LoginResponseDto(
    val token: String,
    val expiresInMinutes: Int
)

@Serializable
data class NobelPrizeDto(
    val id: Int,
    val awardYear: Int,
    val category: String,
    val fullName: String,
    val motivation: String? = null,
    val detailLink: String? = null,
    val laureates: List<LaureateDto> = emptyList()
)

@Serializable
data class LaureateDto(
    val id: Int,
    val prizeId: Int,
    val fullName: String,
    val portion: String? = null,
    val motivation: String? = null,
    val portraitUrl: String? = null
)
