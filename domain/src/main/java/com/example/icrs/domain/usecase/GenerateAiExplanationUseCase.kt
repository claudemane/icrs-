package com.example.icrs.domain.usecase

import com.example.icrs.domain.repository.AiExplanationRepository
import javax.inject.Inject

class GenerateAiExplanationUseCase @Inject constructor(
    private val repository: AiExplanationRepository
) {
    suspend operator fun invoke(
        courseTitle: String,
        career: String,
        interests: String,
        gpa: Double,
        difficulty: String,
        failureRate: String
    ): String {
        return repository.explainCourse(courseTitle, career, interests, gpa, difficulty, failureRate)
    }
}
