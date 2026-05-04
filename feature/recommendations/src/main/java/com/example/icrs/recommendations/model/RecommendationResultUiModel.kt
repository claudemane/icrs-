package com.example.icrs.recommendations.model

/**
 * UI-ready wrapper for the full recommendation result shown on screen.
 * Mirrors [com.example.icrs.domain.model.RecommendationResult] but uses UI models.
 */
data class RecommendationResultUiModel(
    val courses: List<RecommendedCourseUiModel>,
    val decisionSupportSummary: String,
    val transparencySummary: String
)
