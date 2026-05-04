package com.example.icrs.domain.repository

interface AiExplanationRepository {
    suspend fun explainCourse(
        courseTitle: String,
        career: String,
        interests: String,
        gpa: Double,
        difficulty: String,
        failureRate: String
    ): String
}
