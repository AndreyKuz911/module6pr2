package com.example.module6pr2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import android.util.Log
import com.example.module6pr2.data.NobelRepositoryImpl
import com.example.module6pr2.data.remote.NobelApiService
import com.example.module6pr2.domain.usecase.GetLaureateDetailUseCase
import com.example.module6pr2.domain.usecase.GetLaureatesUseCase
import com.example.module6pr2.presentation.NobelApp
import com.example.module6pr2.presentation.NobelViewModel
import com.example.module6pr2.ui.theme.Module6pr2Theme
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        NobelRepositoryImpl(
            apiService = NobelApiService(
                client = buildHttpClient()
            )
        )
    }

    private val viewModel: NobelViewModel by viewModels {
        NobelViewModel.Factory(
            getLaureatesUseCase = GetLaureatesUseCase(repository),
            getLaureateDetailUseCase = GetLaureateDetailUseCase(repository)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Module6pr2Theme {
                val uiState by viewModel.uiState.collectAsState()
                NobelApp(
                    uiState = uiState,
                    onYearChanged = viewModel::updateYearInput,
                    onCategorySelected = viewModel::updateCategory,
                    onApplyFilters = viewModel::loadLaureates,
                    onResetFilters = viewModel::resetFilters,
                    onOpenDetail = viewModel::openDetail,
                    onRetryList = viewModel::loadLaureates,
                    onBack = viewModel::backToList,
                    onRetryDetail = viewModel::retryDetail
                )
            }
        }
    }
}

private fun buildHttpClient(): HttpClient {
    return HttpClient(Android) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
        }
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    Log.d("NobelHttp", message)
                }
            }
            level = LogLevel.INFO
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 15_000
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppPreview() {
    Module6pr2Theme {
        NobelApp(
            uiState = NobelViewModel.previewState(),
            onYearChanged = {},
            onCategorySelected = {},
            onApplyFilters = {},
            onResetFilters = {},
            onOpenDetail = {},
            onRetryList = {},
            onBack = {},
            onRetryDetail = {}
        )
    }
}
