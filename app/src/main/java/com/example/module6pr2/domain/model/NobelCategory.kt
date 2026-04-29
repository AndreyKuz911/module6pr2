package com.example.module6pr2.domain.model

enum class NobelCategory(val code: String?, val title: String) {
    ALL(null, "All categories"),
    PHYSICS("physics", "Physics"),
    CHEMISTRY("chemistry", "Chemistry"),
    LITERATURE("literature", "Literature"),
    PEACE("peace", "Peace"),
    MEDICINE("medicine", "Physiology or Medicine"),
    ECONOMICS("economics", "Economic Sciences");

    companion object {
        fun fromApiLabel(label: String?): NobelCategory? {
            return when (label?.trim()?.lowercase()) {
                "all categories" -> ALL
                "physics" -> PHYSICS
                "chemistry" -> CHEMISTRY
                "literature" -> LITERATURE
                "peace" -> PEACE
                "medicine" -> MEDICINE
                "physiology or medicine" -> MEDICINE
                "economics" -> ECONOMICS
                "economic sciences" -> ECONOMICS
                else -> null
            }
        }
    }
}
