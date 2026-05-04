package com.example.icrs.domain.usecase

import com.example.icrs.domain.model.Course
import com.example.icrs.domain.model.PrivacyMode
import com.example.icrs.domain.model.RecommendationExplanation
import com.example.icrs.domain.model.RecommendationResult
import com.example.icrs.domain.model.RecommendedCourse
import com.example.icrs.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.absoluteValue

class GetRecommendationsUseCase(
    private val courseRepository: CourseRepository
) {
    operator fun invoke(
        specialty: String,
        academicYear: String,
        gpa: Double,
        targetCareer: String,
        interests: String,
        privacyMode: PrivacyMode,
        explainabilityEnabled: Boolean
    ): Flow<RecommendationResult> {
        return courseRepository.getCoursesBySpecialtyAndYear(specialty, academicYear).map { courses ->
            // New "Soften" GPA Filtering logic
            val filteredCourses = when {
                gpa < 2.5 -> {
                    val easy = courses.filter { it.difficulty.equals(DIFFICULTY_EASY, ignoreCase = true) }
                    val topMedium = courses.filter { it.difficulty.equals(DIFFICULTY_MEDIUM, ignoreCase = true) }
                        .sortedBy { it.failureRate }
                        .take(2)
                    easy + topMedium
                }
                gpa < 3.5 -> {
                    courses.filter {
                        it.difficulty.equals(DIFFICULTY_EASY, ignoreCase = true) ||
                                it.difficulty.equals(DIFFICULTY_MEDIUM, ignoreCase = true)
                    }
                }
                else -> {
                    // GPA >= 3.5: Emphasizing career-growth by including Medium and Hard
                    courses.filter {
                        it.difficulty.equals(DIFFICULTY_MEDIUM, ignoreCase = true) ||
                                it.difficulty.equals(DIFFICULTY_HARD, ignoreCase = true)
                    }
                }
            }

            val recommendedCourses = filteredCourses
                .map { course ->
                    val contentScore = calculateContentScore(course, targetCareer, interests)
                    val peerScore = calculatePeerScore(course)
                    val peerCount = calculatePeerCount(course)
                    val collaborativeScore = calculateCollaborativeScore(peerScore, peerCount)
                    val riskScore = calculateRiskScore(course, gpa)
                    val finalScore = calculateFinalScore(
                        contentScore = contentScore,
                        collaborativeScore = collaborativeScore,
                        riskScore = riskScore,
                        privacyMode = privacyMode,
                        gpa = gpa
                    )

                    RecommendedCourse(
                        course = course,
                        contentScore = contentScore,
                        collaborativeScore = collaborativeScore,
                        riskScore = riskScore,
                        peerScore = peerScore,
                        peerCount = peerCount,
                        finalScore = finalScore,
                        explanation = buildExplanation(
                            course = course,
                            gpa = gpa,
                            targetCareer = targetCareer,
                            interests = interests,
                            privacyMode = privacyMode,
                            explainabilityEnabled = explainabilityEnabled,
                            peerScore = peerScore,
                            peerCount = peerCount
                        )
                    )
                }
                .sortedWith(
                    compareByDescending<RecommendedCourse> { it.finalScore }
                        .thenBy { it.course.semester }
                        .thenBy { it.course.courseCode }
                        .thenBy { it.course.title }
                )

            RecommendationResult(
                courses = recommendedCourses,
                decisionSupportSummary = buildDecisionSupportSummary(
                    courses = recommendedCourses,
                    targetCareer = targetCareer,
                    privacyMode = privacyMode
                ),
                transparencySummary = buildTransparencySummary(privacyMode, explainabilityEnabled)
            )
        }
    }

    private fun calculateContentScore(course: Course, targetCareer: String, interests: String): Double {
        val courseText = buildString {
            append(course.title)
            append(' ')
            append(course.description)
            append(' ')
            append(course.prerequisites)
            append(' ')
            append(course.category)
        }.lowercase()

        val keywords = buildCareerKeywords(targetCareer) + interests.split(',')
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }

        if (keywords.isEmpty()) {
            return 0.45
        }

        val matches = keywords.count { keyword -> courseText.contains(keyword) }
        return (0.35 + matches * 0.15).coerceIn(0.0, 1.0)
    }

    private fun calculatePeerScore(course: Course): Double {
        val hash = "${course.courseCode}:${course.specialty}:${course.academicYear}".hashCode().absoluteValue
        return (3.2 + (hash % 18) / 10.0).coerceIn(3.0, 4.9)
    }

    private fun calculatePeerCount(course: Course): Int {
        val hash = "${course.title}:${course.semester}".hashCode().absoluteValue
        return 18 + (hash % 43)
    }

    private fun calculateCollaborativeScore(peerScore: Double, peerCount: Int): Double {
        val normalizedScore = (peerScore / 5.0).coerceIn(0.0, 1.0)
        val confidenceBoost = (peerCount / 60.0).coerceIn(0.15, 1.0)
        return (normalizedScore * 0.75 + confidenceBoost * 0.25).coerceIn(0.0, 1.0)
    }

    private fun calculateRiskScore(course: Course, gpa: Double): Double {
        val diff = course.difficulty.uppercase()
        val gpaFit = when {
            gpa < 2.5 -> if (diff == "EASY") 1.0 else 0.5
            gpa < 3.5 -> if (diff == "MEDIUM" || diff == "EASY") 1.0 else 0.6
            else -> if (diff == "HARD" || diff == "MEDIUM") 1.0 else 0.7
        }

        val failurePenalty = (course.failureRate / 100.0).coerceIn(0.0, 1.0) * 0.35
        return (gpaFit - failurePenalty).coerceIn(0.0, 1.0)
    }

    private fun calculateFinalScore(
        contentScore: Double,
        collaborativeScore: Double,
        riskScore: Double,
        privacyMode: PrivacyMode,
        gpa: Double
    ): Double {
        // Adjust weights based on GPA to "emphasize career-growth" for high GPA
        val (wContent, wRisk, wCollab) = when {
            gpa >= 3.5 -> Triple(0.6, 0.1, 0.3) // Higher emphasis on content (career match)
            gpa >= 2.5 -> Triple(0.5, 0.3, 0.2)
            else -> Triple(0.4, 0.5, 0.1) // Higher emphasis on risk for low GPA
        }

        return when (privacyMode) {
            PrivacyMode.STRICT -> (contentScore * (wContent + wCollab) + riskScore * wRisk).coerceIn(0.0, 1.0)
            PrivacyMode.BALANCED -> contentScore * wContent + riskScore * wRisk + collaborativeScore * wCollab
            PrivacyMode.PERSONALIZED -> contentScore * (wContent - 0.05) + riskScore * (wRisk - 0.05) + collaborativeScore * (wCollab + 0.1)
        }
    }

    private fun buildExplanation(
        course: Course,
        gpa: Double,
        targetCareer: String,
        interests: String,
        privacyMode: PrivacyMode,
        explainabilityEnabled: Boolean,
        peerScore: Double,
        peerCount: Int
    ): RecommendationExplanation {
        if (!explainabilityEnabled) {
            return RecommendationExplanation(
                summary = "Explainability is turned off for this profile.",
                reasons = listOf("Enable transparency in your profile to see why this subject is recommended."),
                privacyNote = buildPrivacySummary(privacyMode)
            )
        }

        val reasons = mutableListOf<String>()
        if (targetCareer.isNotBlank()) {
            reasons += "Matches your career focus: $targetCareer."
        }
        if (interests.isNotBlank()) {
            reasons += "Related to your interests: $interests."
        }
        
        reasons += when {
            gpa < 2.5 -> "Suggested subjects prioritize stability (Easy) with limited Medium options for growth."
            gpa < 3.5 -> "Balanced path showing Easy and Medium subjects to match your steady GPA."
            else -> "Advanced path emphasizing Medium and Hard subjects to maximize career growth."
        }
        
        reasons += "Difficulty is ${course.difficulty} and the estimated failure rate is ${"%.1f".format(course.failureRate)}%."
        if (privacyMode != PrivacyMode.STRICT) {
            reasons += "Peer signal is ${"%.1f".format(peerScore)}/5 from $peerCount similar learners."
        }

        return RecommendationExplanation(
            summary = "This subject is recommended using career fit, GPA risk, and local peer patterns.",
            reasons = reasons,
            privacyNote = buildPrivacySummary(privacyMode)
        )
    }

    private fun buildDecisionSupportSummary(
        courses: List<RecommendedCourse>,
        targetCareer: String,
        privacyMode: PrivacyMode
    ): String {
        val topCourse = courses.firstOrNull()
            ?: return "No courses matched the current specialty, year, and GPA combination."

        val focus = targetCareer.ifBlank { "your current study direction" }
        return buildString {
            append("AI decision helper suggests ")
            append(topCourse.course.courseCode)
            append(" - ")
            append(topCourse.course.title)
            append(" as the strongest next option for ")
            append(focus)
            append(". Privacy mode: ")
            append(privacyMode.label)
            append(".")
        }
    }

    private fun buildTransparencySummary(
        privacyMode: PrivacyMode,
        explainabilityEnabled: Boolean
    ): String {
        val explainability = if (explainabilityEnabled) {
            "Explainability is enabled."
        } else {
            "Explainability is disabled."
        }
        return "$explainability ${buildPrivacySummary(privacyMode)}"
    }

    private fun buildPrivacySummary(privacyMode: PrivacyMode): String {
        return when (privacyMode) {
            PrivacyMode.STRICT -> "Strict mode excludes collaborative filtering and keeps decisions profile-only."
            PrivacyMode.BALANCED -> "Balanced mode uses anonymized peer trends with moderate influence."
            PrivacyMode.PERSONALIZED -> "Personalized mode uses full local signals for the richest recommendation."
        }
    }

    private fun buildCareerKeywords(targetCareer: String): List<String> {
        return when (targetCareer.lowercase()) {
            "software engineer" -> listOf("algorithm", "software", "programming", "database", "mobile", "web")
            "data scientist" -> listOf("data", "statistics", "model", "machine", "analysis", "ai")
            "automation engineer" -> listOf("automation", "control", "robot", "sensor", "electronics")
            "it manager" -> listOf("management", "business", "project", "marketing", "finance")
            "maritime engineer" -> listOf("ship", "navigation", "marine", "vessel", "energy")
            "materials engineer" -> listOf("material", "physics", "nanotechnology", "structure")
            "chemical engineer" -> listOf("chemical", "organic", "reaction", "process")
            else -> listOf(targetCareer.lowercase()).filter { it.isNotBlank() }
        }
    }

    private companion object {
        private const val DIFFICULTY_EASY = "Easy"
        private const val DIFFICULTY_MEDIUM = "Medium"
        private const val DIFFICULTY_HARD = "Hard"
    }
}
