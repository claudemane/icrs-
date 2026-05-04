package com.example.icrs.domain.usecase

import com.example.icrs.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Returns the distinct sorted semester numbers for a given specialty + academic year.
 * Business rule (distinct + sort) lives here, not in the repository.
 */
class GetCourseSemestersUseCase @Inject constructor(
    private val courseRepository: CourseRepository
) {
    operator fun invoke(specialty: String, academicYear: String): Flow<List<Int>> =
        courseRepository.getCoursesBySpecialtyAndYear(specialty, academicYear)
            .map { courses -> courses.map { it.semester }.distinct().sorted() }
}
