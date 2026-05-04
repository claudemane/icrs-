package com.example.icrs.data.di

import com.example.icrs.data.repository.CourseRepositoryImpl
import com.example.icrs.data.repository.UserProfileRepositoryImpl
import com.example.icrs.domain.repository.CourseRepository
import com.example.icrs.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that binds the [CourseRepository] interface to its concrete
 * [CourseRepositoryImpl] implementation.
 *
 * Using @Binds is more efficient than @Provides for interface bindings
 * because Hilt can inline the binding without generating an extra factory.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCourseRepository(
        impl: CourseRepositoryImpl
    ): CourseRepository

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(
        impl: UserProfileRepositoryImpl
    ): UserProfileRepository
}
