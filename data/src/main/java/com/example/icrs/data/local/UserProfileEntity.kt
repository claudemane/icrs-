package com.example.icrs.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    @ColumnInfo(name = "student_id")
    val studentId: String,

    @ColumnInfo(name = "password")
    val password: String,

    @ColumnInfo(name = "full_name")
    val fullName: String,

    @ColumnInfo(name = "target_career")
    val targetCareer: String,

    @ColumnInfo(name = "interests")
    val interests: String,

    @ColumnInfo(name = "privacy_mode")
    val privacyMode: String,

    @ColumnInfo(name = "explainability_enabled")
    val explainabilityEnabled: Boolean,

    @ColumnInfo(name = "ai_assistant_enabled")
    val aiAssistantEnabled: Boolean
)
