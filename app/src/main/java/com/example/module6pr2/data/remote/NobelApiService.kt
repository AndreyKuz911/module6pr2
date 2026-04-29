package com.example.module6pr2.data.remote

import com.example.module6pr2.data.remote.dto.LaureateDto
import com.example.module6pr2.data.remote.dto.LoginRequestDto
import com.example.module6pr2.data.remote.dto.LoginResponseDto
import com.example.module6pr2.data.remote.dto.NobelPrizeDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class NobelApiService(
    private val client: HttpClient
) {
    private var jwtToken: String? = null

    suspend fun getNobelPrizes(): List<NobelPrizeDto> {
        return client.get("$BASE_URL/prizes").body()
    }

    suspend fun getLaureates(year: Int, category: String): List<LaureateDto> {
        val token = ensureToken()
        return client.get("$BASE_URL/prizes/$year/$category/laureates") {
            bearerAuth(token)
        }.body()
    }

    private suspend fun ensureToken(): String {
        jwtToken?.let { return it }
        val response = client.post("$BASE_URL/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequestDto(username = LOGIN_USERNAME, password = LOGIN_PASSWORD))
        }.body<LoginResponseDto>()
        return response.token.also { jwtToken = it }
    }

    private companion object {
        // Android emulator reaches host machine via 10.0.2.2.
        const val BASE_URL = "http://10.0.2.2:8080"
        const val LOGIN_USERNAME = "admin"
        const val LOGIN_PASSWORD = "admin123"
    }
}
