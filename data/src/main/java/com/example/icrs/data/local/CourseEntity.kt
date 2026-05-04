package com.example.icrs.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id")
    val id: Int,

    @ColumnInfo(name = "specialty")
    val specialty: String,

    @ColumnInfo(name = "academic_year")
    val academicYear: String,

    @ColumnInfo(name = "course_code")
    val courseCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "component")
    val component: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "semester")
    val semester: Int,

    @ColumnInfo(name = "credits")
    val credits: Int,

    @ColumnInfo(name = "contact_hours")
    val contactHours: Int,

    @ColumnInfo(name = "academic_formula")
    val academicFormula: String,

    @ColumnInfo(name = "control_form")
    val controlForm: String,

    @ColumnInfo(name = "prerequisites")
    val prerequisites: String,

    @ColumnInfo(name = "difficulty")
    val difficulty: String,

    @ColumnInfo(name = "failure_rate")
    val failureRate: Double,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "review")
    val review: String
)
