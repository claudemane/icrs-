package com.example.icrs.data.repository

import com.example.icrs.data.local.UserProfileDao
import com.example.icrs.data.local.UserProfileEntity
import com.example.icrs.domain.model.PrivacyMode
import com.example.icrs.domain.model.UserProfile
import com.example.icrs.domain.repository.UserProfileRepository
import java.security.MessageDigest
import javax.inject.Inject

class UserProfileRepositoryImpl @Inject constructor(
    private val userProfileDao: UserProfileDao
) : UserProfileRepository {

    // TODO: For production, use bcrypt or Argon2; currently using SHA-256 for demo purposes.
    private val hashingAlgorithm = "SHA-256"

    override suspend fun getProfileByStudentId(studentId: String): UserProfile? {
        return userProfileDao.getByStudentId(studentId)?.toDomainModel()
    }

    override suspend fun upsertProfile(profile: UserProfile) {
        userProfileDao.upsert(profile.toEntity())
    }

    /**
     * SHA-256 Hashing Implementation for security.
     */
    override fun hashPassword(password: String): String {
        if (password.isBlank()) return ""
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance(hashingAlgorithm)
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    private fun UserProfileEntity.toDomainModel(): UserProfile = UserProfile(
        studentId = studentId,
        password = password,
        fullName = fullName,
        targetCareer = targetCareer,
        interests = interests,
        privacyMode = PrivacyMode.valueOf(privacyMode),
        explainabilityEnabled = explainabilityEnabled,
        aiAssistantEnabled = aiAssistantEnabled
    )

    private fun UserProfile.toEntity(): UserProfileEntity = UserProfileEntity(
        studentId = studentId,
        password = password,
        fullName = fullName,
        targetCareer = targetCareer,
        interests = interests,
        privacyMode = privacyMode.name,
        explainabilityEnabled = explainabilityEnabled,
        aiAssistantEnabled = aiAssistantEnabled
    )
}
