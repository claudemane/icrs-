package com.example.icrs.data.repository

import com.example.icrs.data.remote.GroqApi
import com.example.icrs.domain.repository.AiExplanationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiExplanationRepositoryImpl @Inject constructor(
    private val groqApi: GroqApi
) : AiExplanationRepository {

    override suspend fun explainCourse(
        courseTitle: String,
        career: String,
        interests: String,
        gpa: Double,
        difficulty: String,
        failureRate: String
    ): String {
        // Clean up failureRate if it already contains a % sign from the UI model
        val cleanFailureRate = failureRate.replace("%", "").trim()
        
        val prompt = "In exactly 2 sentences explain why the university course $courseTitle is a good fit for a student whose target career is $career, has interests in $interests, a GPA of $gpa, and the course has $difficulty difficulty with a $cleanFailureRate% failure rate. Be specific and encouraging. No bullet points."
        
        return groqApi.generateExplanation(prompt)
    }
}
