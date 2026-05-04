package com.example.icrs.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY specialty ASC, academic_year DESC, semester ASC, title ASC")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Query(
        "SELECT * FROM courses " +
            "WHERE specialty = :specialty AND academic_year = :academicYear " +
            "ORDER BY semester ASC, course_code ASC, title ASC"
    )
    fun getCoursesBySpecialtyAndYear(specialty: String, academicYear: String): Flow<List<CourseEntity>>

    @Query("SELECT DISTINCT specialty FROM courses ORDER BY specialty ASC")
    fun getSpecialties(): Flow<List<String>>

    @Query("SELECT DISTINCT academic_year FROM courses WHERE specialty = :specialty ORDER BY academic_year DESC")
    fun getAcademicYearsBySpecialty(specialty: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(courses: List<CourseEntity>)

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun count(): Int
}
