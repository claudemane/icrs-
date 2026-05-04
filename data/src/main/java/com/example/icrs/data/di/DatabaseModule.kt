package com.example.icrs.data.di

import android.content.Context
import androidx.room.Room
import com.example.icrs.data.local.AppDatabase
import com.example.icrs.data.local.CourseDao
import com.example.icrs.data.local.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that provides Room database and DAO dependencies.
 * Scoped to [SingletonComponent] so a single DB instance lives for the app lifetime.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = AppDatabase.getInstance(context)

    @Provides
    @Singleton
    fun provideCourseDao(database: AppDatabase): CourseDao = database.courseDao()

    @Provides
    @Singleton
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao = database.userProfileDao()
}
