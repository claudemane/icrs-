package com.example.icrs.domain.model

data class RecommendationResult(
    val courses: List<RecommendedCourse>,
    val decisionSupportSummary: String,
    val transparencySummary: String
)
