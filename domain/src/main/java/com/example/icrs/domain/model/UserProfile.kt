package com.example.icrs.domain.model

data class UserProfile(
    val studentId: String,
    val password: String = "", // Added password field
    val fullName: String,
    val targetCareer: String,
    val interests: String,
    val privacyMode: PrivacyMode,
    val explainabilityEnabled: Boolean,
    val aiAssistantEnabled: Boolean
)
