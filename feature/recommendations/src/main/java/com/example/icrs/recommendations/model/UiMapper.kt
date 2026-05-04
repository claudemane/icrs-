package com.example.icrs.recommendations.model

import com.example.icrs.domain.model.RecommendationResult
import com.example.icrs.domain.model.RecommendedCourse

private const val RISK_THRESHOLD = 40.0

/**
 * Maps a domain [RecommendedCourse] to its UI counterpart.
 *
 * ALL formatting lives here so Composables stay logic-free.
 * This is an extension function so it can be called fluently in ViewModel:
 *   `domainList.map { it.toUiModel() }`
 */
fun RecommendedCourse.toUiModel(): RecommendedCourseUiModel = RecommendedCourseUiModel(
    id                  = course.id,
    courseCode          = course.courseCode,
    title               = course.title,
    semester            = course.semester,
    credits             = "${course.credits} ECTS",
    category            = course.category.ifBlank { "—" },
    component           = course.component.ifBlank { "—" },
    difficulty          = course.difficulty,
    contactHours        = "${course.contactHours} h",
    peerScore           = "%.1f / 5".format(peerScore),
    peerCount           = "$peerCount peers",
    failureRate         = "%.1f %%".format(course.failureRate),
    isHighRisk          = course.failureRate > RISK_THRESHOLD,
    riskLabel           = if (course.failureRate > RISK_THRESHOLD) "High risk" else "Low risk",
    academicFormula     = course.academicFormula.ifBlank { "—" },
    controlForm         = course.controlForm.ifBlank { "—" },
    prerequisites       = course.prerequisites.ifBlank { "—" },
    description         = course.description,
    review              = course.review,
    explanationSummary  = explanation.summary,
    explanationReasons  = explanation.reasons.joinToString(separator = "\n• ", prefix = "• "),
    privacyNote         = explanation.privacyNote,
    finalScore          = "%.2f".format(finalScore)
)

/**
 * Maps the full domain result to a UI-ready result model.
 * Semester filtering is applied before mapping so we never hold
 * duplicate lists in memory.
 */
fun RecommendationResult.toUiModel(semesterFilter: Int?): RecommendationResultUiModel {
    val filtered = if (semesterFilter != null) {
        courses.filter { it.course.semester == semesterFilter }
    } else {
        courses
    }
    return RecommendationResultUiModel(
        courses                 = filtered.map { it.toUiModel() },
        decisionSupportSummary  = decisionSupportSummary,
        transparencySummary     = transparencySummary
    )
}
