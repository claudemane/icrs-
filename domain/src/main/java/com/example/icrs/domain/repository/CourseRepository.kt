package com.example.icrs.domain.repository

import com.example.icrs.domain.model.Course
import kotlinx.coroutines.flow.Flow

interface CourseRepository {
    fun getAllCourses(): Flow<List<Course>>
    fun getCoursesBySpecialtyAndYear(specialty: String, academicYear: String): Flow<List<Course>>
    fun getSpecialties(): Flow<List<String>>
    fun getAcademicYearsBySpecialty(specialty: String): Flow<List<String>>
}
