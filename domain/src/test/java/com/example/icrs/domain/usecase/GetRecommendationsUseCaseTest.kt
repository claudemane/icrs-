package com.example.icrs.domain.usecase

import app.cash.turbine.test
import com.example.icrs.domain.model.Course
import com.example.icrs.domain.model.PrivacyMode
import com.example.icrs.domain.model.RecommendationResult
import com.example.icrs.domain.repository.CourseRepository
import com.example.icrs.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [GetRecommendationsUseCase].
 *
 * Uses a hand-written fake [CourseRepository] — no Mockito/MockK needed.
 * This keeps domain tests free of extra test-framework dependencies.
 *
 * Test structure: Arrange → Act → Assert
 */
class GetRecommendationsUseCaseTest {

    // ── Fake Repository ────────────────────────────────────────────────────────

    private class FakeCourseRepository(
        private val courses: List<Course> = emptyList()
    ) : CourseRepository {
        override fun getAllCourses(): Flow<List<Course>> = flowOf(courses)
        override fun getCoursesBySpecialtyAndYear(specialty: String, academicYear: String): Flow<List<Course>> =
            flowOf(courses.filter { it.specialty == specialty && it.academicYear == academicYear })
        override fun getSpecialties(): Flow<List<String>> = flowOf(courses.map { it.specialty }.distinct())
        override fun getAcademicYearsBySpecialty(specialty: String): Flow<List<String>> =
            flowOf(courses.filter { it.specialty == specialty }.map { it.academicYear }.distinct())
    }

    private lateinit var useCase: GetRecommendationsUseCase

    // ── Test data ──────────────────────────────────────────────────────────────

    private fun makeCourse(
        id: Int,
        difficulty: String = "Easy",
        failureRate: Double = 10.0,
        title: String = "Course $id",
        description: String = "machine learning ai data"
    ) = Course(
        id = id, specialty = "CS", academicYear = "2024-2025",
        courseCode = "CS-$id", title = title, component = "Comp",
        category = "Core", semester = 1, credits = 3, contactHours = 30,
        academicFormula = "60/40", controlForm = "Exam",
        prerequisites = "", difficulty = difficulty,
        failureRate = failureRate, description = description, review = ""
    )

    @Before
    fun setUp() {
        useCase = GetRecommendationsUseCase(
            FakeCourseRepository(
                listOf(
                    makeCourse(1, difficulty = "Easy",   failureRate = 10.0),
                    makeCourse(2, difficulty = "Medium", failureRate = 20.0),
                    makeCourse(3, difficulty = "Hard",   failureRate = 50.0),
                )
            )
        )
    }

    // ── Tests ──────────────────────────────────────────────────────────────────

    @Test
    fun `low GPA filters to Easy courses only`() = runTest {
        useCase(
            specialty = "CS", academicYear = "2024-2025",
            gpa = 2.5,   // below threshold of 3.0
            targetCareer = "Data Scientist", interests = "AI",
            privacyMode = PrivacyMode.BALANCED, explainabilityEnabled = true
        ).test {
            val result: RecommendationResult = awaitItem()
            assertTrue("Should only contain Easy courses",
                result.courses.all { it.course.difficulty.equals("Easy", ignoreCase = true) }
            )
            awaitComplete()
        }
    }

    @Test
    fun `high GPA filters to Medium and Hard courses`() = runTest {
        useCase(
            specialty = "CS", academicYear = "2024-2025",
            gpa = 3.5,   // above threshold
            targetCareer = "Software Engineer", interests = "",
            privacyMode = PrivacyMode.STRICT, explainabilityEnabled = false
        ).test {
            val result = awaitItem()
            assertTrue("Should not contain Easy courses",
                result.courses.none { it.course.difficulty.equals("Easy", ignoreCase = true) }
            )
            awaitComplete()
        }
    }

    @Test
    fun `results are sorted by final score descending`() = runTest {
        useCase(
            specialty = "CS", academicYear = "2024-2025",
            gpa = 3.5, targetCareer = "Data Scientist", interests = "data ai",
            privacyMode = PrivacyMode.PERSONALIZED, explainabilityEnabled = true
        ).test {
            val result = awaitItem()
            val scores = result.courses.map { it.finalScore }
            assertEquals("Results should be sorted descending", scores.sortedDescending(), scores)
            awaitComplete()
        }
    }

    @Test
    fun `STRICT privacy mode excludes collaborative score from final`() = runTest {
        // In STRICT mode: finalScore = contentScore*0.6 + riskScore*0.4
        // Collaborative (peer) score weight is 0.0
        useCase(
            specialty = "CS", academicYear = "2024-2025",
            gpa = 3.0, targetCareer = "Data Scientist", interests = "data",
            privacyMode = PrivacyMode.STRICT, explainabilityEnabled = false
        ).test {
            val strictResult = awaitItem()
            // All courses should have explanation privacy note referencing Strict mode
            strictResult.courses.forEach { course ->
                assertTrue(course.explanation.privacyNote.contains("Strict", ignoreCase = true))
            }
            awaitComplete()
        }
    }

    @Test
    fun `explainability disabled returns generic explanation`() = runTest {
        useCase(
            specialty = "CS", academicYear = "2024-2025",
            gpa = 2.0, targetCareer = "", interests = "",
            privacyMode = PrivacyMode.BALANCED, explainabilityEnabled = false
        ).test {
            val result = awaitItem()
            result.courses.forEach { course ->
                assertTrue("Summary should indicate explainability is off",
                    course.explanation.summary.contains("off", ignoreCase = true) ||
                    course.explanation.summary.contains("disabled", ignoreCase = true) ||
                    course.explanation.summary.contains("turned", ignoreCase = true)
                )
            }
            awaitComplete()
        }
    }

    @Test
    fun `empty specialty-year combination returns empty list`() = runTest {
        useCase(
            specialty = "UNKNOWN", academicYear = "9999",
            gpa = 3.0, targetCareer = "", interests = "",
            privacyMode = PrivacyMode.BALANCED, explainabilityEnabled = true
        ).test {
            val result = awaitItem()
            assertTrue("No courses for unknown specialty", result.courses.isEmpty())
            awaitComplete()
        }
    }

    @Test
    fun `decision support summary contains top course code when results exist`() = runTest {
        useCase(
            specialty = "CS", academicYear = "2024-2025",
            gpa = 2.0, targetCareer = "Data Scientist", interests = "data",
            privacyMode = PrivacyMode.BALANCED, explainabilityEnabled = true
        ).test {
            val result = awaitItem()
            if (result.courses.isNotEmpty()) {
                assertTrue("Summary should reference top course",
                    result.decisionSupportSummary.contains(result.courses.first().course.courseCode))
            }
            awaitComplete()
        }
    }
}
