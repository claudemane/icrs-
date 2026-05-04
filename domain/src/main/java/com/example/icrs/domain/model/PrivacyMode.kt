package com.example.icrs.domain.model

enum class PrivacyMode(val label: String, val description: String) {
    STRICT(
        label = "Strict",
        description = "Only personal profile and GPA are used."
    ),
    BALANCED(
        label = "Balanced",
        description = "Anonymized peer trends are used with moderate weight."
    ),
    PERSONALIZED(
        label = "Personalized",
        description = "All local signals are used for the strongest personalization."
    )
}
