package com.example.module6pr2.domain.usecase

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.module6pr2.domain.model.LaureateSummary
import com.example.module6pr2.domain.model.NobelCategory
import com.example.module6pr2.domain.repository.NobelRepository
import java.time.Year

class GetLaureatesUseCase(
    private val repository: NobelRepository
) {
    @RequiresApi(Build.VERSION_CODES.O)
    suspend operator fun invoke(
        yearInput: String,
        category: NobelCategory
    ): List<LaureateSummary> {
        val year = yearInput.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        val currentYear = Year.now().value

        if (yearInput.isNotBlank() && year == null) {
            throw IllegalArgumentException("Year must contain only digits.")
        }
        if (year != null && year !in 1901..currentYear) {
            throw IllegalArgumentException("Year must be between 1901 and $currentYear.")
        }

        return repository.getLaureates(year).filter { summary ->
            category == NobelCategory.ALL || summary.category == category
        }
    }
}
