package com.example.icrs.data.repository

import com.example.icrs.data.local.CourseDao
import com.example.icrs.data.local.CourseEntity
import com.example.icrs.domain.model.Course
import com.example.icrs.domain.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CourseRepositoryImpl @Inject constructor(
    private val courseDao: CourseDao
) : CourseRepository {

    override fun getAllCourses(): Flow<List<Course>> {
        return courseDao.getAllCourses().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getCoursesBySpecialtyAndYear(specialty: String, academicYear: String): Flow<List<Course>> {
        return courseDao.getCoursesBySpecialtyAndYear(specialty, academicYear).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override fun getSpecialties(): Flow<List<String>> = courseDao.getSpecialties()

    override fun getAcademicYearsBySpecialty(specialty: String): Flow<List<String>> {
        return courseDao.getAcademicYearsBySpecialty(specialty)
    }

    private fun CourseEntity.toDomainModel(): Course = Course(
        id = id,
        specialty = specialty,
        academicYear = academicYear,
        courseCode = courseCode,
        title = title,
        component = component,
        category = category,
        semester = semester,
        credits = credits,
        contactHours = contactHours,
        academicFormula = academicFormula,
        controlForm = controlForm,
        prerequisites = prerequisites,
        difficulty = difficulty,
        failureRate = failureRate,
        description = description,
        review = review
    )
}
