package com.example.icrs.domain.usecase

import com.example.icrs.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Returns academic years available for a given specialty, sorted descending.
 */
class GetAcademicYearsUseCase @Inject constructor(
    private val courseRepository: CourseRepository
) {
    operator fun invoke(specialty: String): Flow<List<String>> =
        courseRepository.getAcademicYearsBySpecialty(specialty)
}
