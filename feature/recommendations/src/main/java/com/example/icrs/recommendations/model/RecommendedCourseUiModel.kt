package com.example.icrs.recommendations.model

/**
 * UI model for a recommended course card.
 *
 * WHY a separate model from the domain [RecommendedCourse]?
 *  - All formatting (%.1f, joined strings) happens once here, not scattered in Composables.
 *  - Domain model stays free of Android/UI concerns (String.format, etc.).
 *  - Composables become pure render functions with no logic.
 *
 * Mapping: Domain → UI happens in [RecommendationsViewModel] via [toUiModel()].
 */
data class RecommendedCourseUiModel(
    val id: Int,
    val courseCode: String,
    val title: String,
    val semester: Int,
    val credits: String,          // "3 ECTS"
    val category: String,
    val component: String,
    val difficulty: String,
    val contactHours: String,     // "45 h"
    val peerScore: String,        // "4.2 / 5"
    val peerCount: String,        // "42 peers"
    val failureRate: String,      // "23.5 %"
    val isHighRisk: Boolean,
    val riskLabel: String,        // "High risk" / "Low risk"
    val academicFormula: String,
    val controlForm: String,
    val prerequisites: String,
    val description: String,
    val review: String,
    val explanationSummary: String,
    val explanationReasons: String,   // bullet-joined for display
    val privacyNote: String,
    val finalScore: String            // "0.78"
)
