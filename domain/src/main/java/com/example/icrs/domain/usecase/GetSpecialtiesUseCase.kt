package com.example.icrs.domain.usecase

import com.example.icrs.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Returns distinct specialty names from the course catalogue.
 * No business logic here — pure data delegation to keep Repository clean.
 */
class GetSpecialtiesUseCase @Inject constructor(
    private val courseRepository: CourseRepository
) {
    operator fun invoke(): Flow<List<String>> = courseRepository.getSpecialties()
}
