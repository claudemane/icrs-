package com.example.icrs.domain.usecase

import app.cash.turbine.test
import com.example.icrs.domain.model.Course
import com.example.icrs.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for [GetCourseSemestersUseCase].
 * Verifies that the use case correctly deduplicates and sorts semester numbers.
 */
class GetCourseSemestersUseCaseTest {

    private fun fakeCourse(semester: Int) = Course(
        id = semester, specialty = "CS", academicYear = "2024",
        courseCode = "C$semester", title = "Course $semester", component = "",
        category = "", semester = semester, credits = 3, contactHours = 30,
        academicFormula = "", controlForm = "", prerequisites = "",
        difficulty = "Easy", failureRate = 10.0, description = "", review = ""
    )

    private class FakeRepo(private val courses: List<Course>) : CourseRepository {
        override fun getAllCourses(): Flow<List<Course>> = flowOf(courses)
        override fun getCoursesBySpecialtyAndYear(specialty: String, year: String) =
            flowOf(courses.filter { it.specialty == specialty && it.academicYear == year })
        override fun getSpecialties() = flowOf(emptyList<String>())
        override fun getAcademicYearsBySpecialty(specialty: String) = flowOf(emptyList<String>())
    }

    @Test
    fun `semesters are deduplicated and sorted ascending`() = runTest {
        val courses = listOf(
            fakeCourse(3), fakeCourse(1), fakeCourse(3), fakeCourse(2), fakeCourse(1)
        ).map { it.copy(specialty = "CS", academicYear = "2024") }

        val useCase = GetCourseSemestersUseCase(FakeRepo(courses))

        useCase("CS", "2024").test {
            assertEquals(listOf(1, 2, 3), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `unknown specialty returns empty list`() = runTest {
        val useCase = GetCourseSemestersUseCase(FakeRepo(emptyList()))

        useCase("UNKNOWN", "2024").test {
            assertEquals(emptyList<Int>(), awaitItem())
            awaitComplete()
        }
    }
}
