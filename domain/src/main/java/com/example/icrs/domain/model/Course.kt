package com.example.icrs.domain.model

data class Course(
    val id: Int,
    val specialty: String,
    val academicYear: String,
    val courseCode: String,
    val title: String,
    val component: String,
    val category: String,
    val semester: Int,
    val credits: Int,
    val contactHours: Int,
    val academicFormula: String,
    val controlForm: String,
    val prerequisites: String,
    val difficulty: String,
    val failureRate: Double,
    val description: String,
    val review: String
)
