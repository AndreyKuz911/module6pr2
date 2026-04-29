package com.example.module6pr2.data

import com.example.module6pr2.data.remote.NobelApiService
import com.example.module6pr2.data.remote.dto.LaureateDto
import com.example.module6pr2.data.remote.dto.NobelPrizeDto
import com.example.module6pr2.domain.model.LaureateDetail
import com.example.module6pr2.domain.model.LaureateSummary
import com.example.module6pr2.domain.model.NobelCategory
import com.example.module6pr2.domain.repository.NobelRepository

class NobelRepositoryImpl(
    private val apiService: NobelApiService
) : NobelRepository {

    override suspend fun getLaureates(year: Int?): List<LaureateSummary> {
        val prizes = apiService.getNobelPrizes()

        return prizes
            .asSequence()
            .filter { year == null || it.awardYear == year }
            .flatMap { prize -> prize.laureates.asSequence().map { laureate -> mapSummary(prize, laureate) } }
            .sortedWith(
                compareByDescending<LaureateSummary> { it.awardYear.toIntOrNull() ?: 0 }
                    .thenBy { it.categoryLabel }
                    .thenBy { it.fullName }
            )
            .toList()
    }

    override suspend fun getLaureateDetail(
        laureateId: String,
        awardYear: String,
        categoryLabel: String
    ): LaureateDetail {
        val year = awardYear.toIntOrNull() ?: error("Invalid award year")
        val categoryCode = NobelCategory.fromApiLabel(categoryLabel)?.code
            ?: categoryLabel.trim().lowercase()

        val laureate = apiService.getLaureates(year, categoryCode)
            .firstOrNull { it.id.toString() == laureateId }
            ?: error("Laureate details were not found.")

        return LaureateDetail(
            id = laureate.id.toString(),
            fullName = laureate.fullName,
            awardYear = year.toString(),
            categoryLabel = NobelCategory.fromApiLabel(categoryCode)?.title ?: categoryCode,
            motivation = cleanText(laureate.motivation.orEmpty()),
            birthCountry = null,
            birthPlace = null,
            photoUrl = laureate.portraitUrl,
            referenceUrl = null
        )
    }

    private fun mapSummary(prize: NobelPrizeDto, laureate: LaureateDto): LaureateSummary {
        val category = NobelCategory.fromApiLabel(prize.category) ?: NobelCategory.ALL
        val motivation = cleanText(laureate.motivation ?: prize.motivation.orEmpty())
        return LaureateSummary(
            id = laureate.id.toString(),
            awardYear = prize.awardYear.toString(),
            category = category,
            categoryLabel = category.title,
            fullName = laureate.fullName,
            motivation = motivation,
            shortMotivation = motivation.shorten()
        )
    }

    private fun String.shorten(limit: Int = 100): String {
        return if (length <= limit) this else take(limit).trimEnd() + "..."
    }

    private fun cleanText(value: String): String {
        return value
            .replace(Regex("<[^>]*>"), "")
            .replace("&quot;", "\"")
            .replace("&amp;", "&")
            .trim()
    }
}
