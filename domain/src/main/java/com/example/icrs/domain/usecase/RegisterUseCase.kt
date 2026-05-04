package com.example.icrs.domain.usecase

import com.example.icrs.domain.model.UserProfile
import com.example.icrs.domain.repository.UserProfileRepository
import javax.inject.Inject

/**
 * RegisterUseCase handles the creation of a new user profile.
 * It ensures that the studentId is not already in use and secures the password.
 */
class RegisterUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    /**
     * @param profile The [UserProfile] containing studentId, plain-text password, and other details.
     * @throws Exception if the studentId is already registered.
     */
    suspend operator fun invoke(profile: UserProfile) {
        val existing = userProfileRepository.getProfileByStudentId(profile.studentId.trim())
        if (existing != null) {
            throw Exception("Student ID '${profile.studentId}' is already registered.")
        }
        
        // Secure the password before persistence
        val hashedPass = userProfileRepository.hashPassword(profile.password)
        val secureProfile = profile.copy(password = hashedPass)
        
        userProfileRepository.upsertProfile(secureProfile)
    }
}
