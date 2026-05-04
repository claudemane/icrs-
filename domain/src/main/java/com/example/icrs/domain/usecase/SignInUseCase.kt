package com.example.icrs.domain.usecase

import com.example.icrs.domain.model.UserProfile
import com.example.icrs.domain.repository.UserProfileRepository
import javax.inject.Inject

/**
 * Sign-in business logic:
 *  - Load existing profile by studentId.
 *  - Verify password if profile exists.
 *  - Throw exception if password mismatch or account not found.
 */
class SignInUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    /**
     * @param studentId Validated, non-blank student ID.
     * @param password  User provided password.
     * @param defaultCareer Career string shown as first option in UI.
     * @return The resolved [UserProfile].
     */
    suspend operator fun invoke(studentId: String, password: String, defaultCareer: String): UserProfile {
        val trimmedId = studentId.trim()
        val existing = userProfileRepository.getProfileByStudentId(trimmedId)
        
        if (existing == null) {
            throw Exception("Account not found. Please register.")
        }

        // Secure verification: Hash input and compare with stored hash
        val inputHash = userProfileRepository.hashPassword(password.trim())
        if (existing.password != inputHash) {
            throw Exception("Incorrect password.")
        }

        return existing
    }
}
