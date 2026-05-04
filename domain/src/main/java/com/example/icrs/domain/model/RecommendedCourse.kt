package com.example.icrs.domain.model

data class RecommendedCourse(
    val course: Course,
    val contentScore: Double,
    val collaborativeScore: Double,
    val riskScore: Double,
    val peerScore: Double,
    val peerCount: Int,
    val finalScore: Double,
    val explanation: RecommendationExplanation
)
