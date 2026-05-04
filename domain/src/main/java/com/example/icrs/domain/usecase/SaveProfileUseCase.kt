package com.example.icrs.domain.usecase

import com.example.icrs.domain.model.UserProfile
import com.example.icrs.domain.repository.UserProfileRepository
import javax.inject.Inject

/**
 * Persists an updated [UserProfile].
 * Secures the password if it has been modified.
 */
class SaveProfileUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    suspend operator fun invoke(profile: UserProfile) {
        val existing = userProfileRepository.getProfileByStudentId(profile.studentId)
        
        val passwordToSave = if (existing != null && existing.password == profile.password) {
            // Password field in UI was not changed (it still matches the stored hash)
            profile.password
        } else {
            // Password was updated to plain text in the UI, so we hash it
            userProfileRepository.hashPassword(profile.password)
        }
        
        val secureProfile = profile.copy(password = passwordToSave)
        userProfileRepository.upsertProfile(secureProfile)
    }
}
