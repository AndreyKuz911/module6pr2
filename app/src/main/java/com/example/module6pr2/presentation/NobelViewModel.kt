package com.example.module6pr2.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.module6pr2.domain.model.LaureateDetail
import com.example.module6pr2.domain.model.LaureateSummary
import com.example.module6pr2.domain.model.NobelCategory
import com.example.module6pr2.domain.usecase.GetLaureateDetailUseCase
import com.example.module6pr2.domain.usecase.GetLaureatesUseCase
import java.time.Year
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NobelUiState(
    val yearInput: String = defaultYear(),
    val selectedCategory: NobelCategory = NobelCategory.ALL,
    val isListLoading: Boolean = false,
    val listError: String? = null,
    val laureates: List<LaureateSummary> = emptyList(),
    val selectedSummary: LaureateSummary? = null,
    val isDetailLoading: Boolean = false,
    val detailError: String? = null,
    val detail: LaureateDetail? = null
)

class NobelViewModel(
    private val getLaureatesUseCase: GetLaureatesUseCase,
    private val getLaureateDetailUseCase: GetLaureateDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        NobelUiState(
            yearInput = defaultYear(),
            isListLoading = true
        )
    )
    val uiState: StateFlow<NobelUiState> = _uiState.asStateFlow()

    init {
        loadLaureates()
    }

    fun updateYearInput(value: String) {
        _uiState.update { it.copy(yearInput = value) }
    }

    fun updateCategory(category: NobelCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                yearInput = defaultYear(),
                selectedCategory = NobelCategory.ALL
            )
        }
        loadLaureates()
    }

    fun loadLaureates() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isListLoading = true,
                    listError = null
                )
            }

            runCatching {
                getLaureatesUseCase(
                    yearInput = _uiState.value.yearInput,
                    category = _uiState.value.selectedCategory
                )
            }.onSuccess { items ->
                _uiState.update {
                    it.copy(
                        isListLoading = false,
                        listError = null,
                        laureates = items
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isListLoading = false,
                        listError = error.message ?: "Failed to load laureates."
                    )
                }
            }
        }
    }

    fun openDetail(summary: LaureateSummary) {
        _uiState.update {
            it.copy(
                selectedSummary = summary,
                isDetailLoading = true,
                detailError = null,
                detail = null
            )
        }

        viewModelScope.launch {
            runCatching { getLaureateDetailUseCase(summary) }
                .onSuccess { detail ->
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false,
                            detailError = null,
                            detail = detail
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isDetailLoading = false,
                            detailError = error.message ?: "Failed to load laureate details."
                        )
                    }
                }
        }
    }

    fun retryDetail() {
        uiState.value.selectedSummary?.let(::openDetail)
    }

    fun backToList() {
        _uiState.update {
            it.copy(
                selectedSummary = null,
                detail = null,
                detailError = null,
                isDetailLoading = false
            )
        }
    }

    class Factory(
        private val getLaureatesUseCase: GetLaureatesUseCase,
        private val getLaureateDetailUseCase: GetLaureateDetailUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NobelViewModel(
                getLaureatesUseCase = getLaureatesUseCase,
                getLaureateDetailUseCase = getLaureateDetailUseCase
            ) as T
        }
    }

    companion object {
        fun previewState(): NobelUiState {
            return NobelUiState(
                laureates = listOf(
                    LaureateSummary(
                        id = "1032",
                        awardYear = "2023",
                        category = NobelCategory.LITERATURE,
                        categoryLabel = "Literature",
                        fullName = "Jon Fosse",
                        motivation = "for his innovative plays and prose which give voice to the unsayable",
                        shortMotivation = "for his innovative plays and prose which give voice to the unsayable"
                    )
                ),
                isListLoading = false
            )
        }
    }
}

private fun defaultYear(): String = (Year.now().value - 1).toString()
