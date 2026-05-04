package com.example.icrs.domain.model

data class RecommendationExplanation(
    val summary: String,
    val reasons: List<String>,
    val privacyNote: String
)
