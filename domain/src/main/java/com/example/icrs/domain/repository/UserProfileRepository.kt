package com.example.icrs.domain.repository

import com.example.icrs.domain.model.UserProfile

interface UserProfileRepository {
    suspend fun getProfileByStudentId(studentId: String): UserProfile?
    suspend fun upsertProfile(profile: UserProfile)
    
    /**
     * Hashes the password for secure storage and comparison.
     */
    fun hashPassword(password: String): String
}
