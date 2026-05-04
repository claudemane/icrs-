package com.example.icrs.domain.usecase

import com.example.icrs.domain.model.PrivacyMode
import com.example.icrs.domain.model.UserProfile
import com.example.icrs.domain.repository.UserProfileRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit tests for [SignInUseCase].
 */
class SignInUseCaseTest {

    // ── Fake Repository ────────────────────────────────────────────────────────

    private class FakeUserProfileRepository : UserProfileRepository {
        private val store = mutableMapOf<String, UserProfile>()
        var upsertCallCount = 0

        override suspend fun getProfileByStudentId(studentId: String): UserProfile? =
            store[studentId]

        override suspend fun upsertProfile(profile: UserProfile) {
            store[profile.studentId] = profile
            upsertCallCount++
        }
    }

    // ── Tests ──────────────────────────────────────────────────────────────────

    @Test
    fun `first sign-in creates a new default profile`() = runTest {
        val repo = FakeUserProfileRepository()
        val useCase = SignInUseCase(repo)

        val profile = useCase("S001", "Software Engineer")

        assertNotNull(profile)
        assertEquals("S001", profile.studentId)
        assertEquals("Software Engineer", profile.targetCareer)
        assertEquals(PrivacyMode.BALANCED, profile.privacyMode)
        assertEquals(1, repo.upsertCallCount)
    }

    @Test
    fun `subsequent sign-in returns existing profile without upsert`() = runTest {
        val existingProfile = UserProfile(
            studentId = "S002", fullName = "Jane Doe",
            targetCareer = "Data Scientist", interests = "AI",
            privacyMode = PrivacyMode.STRICT,
            explainabilityEnabled = false, aiAssistantEnabled = true
        )
        val repo = FakeUserProfileRepository()
        repo.upsertProfile(existingProfile)  // pre-seed
        val callsBefore = repo.upsertCallCount

        val useCase = SignInUseCase(repo)
        val returned = useCase("S002", "Default Career")

        assertEquals(existingProfile, returned)
        assertEquals("Upsert should NOT be called again", callsBefore, repo.upsertCallCount)
    }

    @Test
    fun `new profile has explainability enabled by default`() = runTest {
        val repo = FakeUserProfileRepository()
        val useCase = SignInUseCase(repo)

        val profile = useCase("S003", "IT Manager")

        assertEquals(true, profile.explainabilityEnabled)
        assertEquals(true, profile.aiAssistantEnabled)
    }

    @Test
    fun `new profile default name is Student + id`() = runTest {
        val repo = FakeUserProfileRepository()
        val useCase = SignInUseCase(repo)

        val profile = useCase("S999", "Any Career")

        assertEquals("Student S999", profile.fullName)
    }
}
