package com.example.icrs.recommendations.di

import com.example.icrs.domain.repository.AiExplanationRepository
import com.example.icrs.domain.repository.CourseRepository
import com.example.icrs.domain.repository.UserProfileRepository
import com.example.icrs.domain.usecase.GenerateAiExplanationUseCase
import com.example.icrs.domain.usecase.GetAcademicYearsUseCase
import com.example.icrs.domain.usecase.GetCourseSemestersUseCase
import com.example.icrs.domain.usecase.GetRecommendationsUseCase
import com.example.icrs.domain.usecase.GetSpecialtiesUseCase
import com.example.icrs.domain.usecase.RegisterUseCase
import com.example.icrs.domain.usecase.SaveProfileUseCase
import com.example.icrs.domain.usecase.SignInUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

/**
 * Provides all domain UseCases to the ViewModel layer.
 * Scoped to ViewModelComponent — each ViewModel gets its own instance.
 */
@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {

    @Provides @ViewModelScoped
    fun provideGetRecommendationsUseCase(repo: CourseRepository): GetRecommendationsUseCase =
        GetRecommendationsUseCase(repo)

    @Provides @ViewModelScoped
    fun provideGetSpecialtiesUseCase(repo: CourseRepository): GetSpecialtiesUseCase =
        GetSpecialtiesUseCase(repo)

    @Provides @ViewModelScoped
    fun provideGetAcademicYearsUseCase(repo: CourseRepository): GetAcademicYearsUseCase =
        GetAcademicYearsUseCase(repo)

    @Provides @ViewModelScoped
    fun provideGetCourseSemestersUseCase(repo: CourseRepository): GetCourseSemestersUseCase =
        GetCourseSemestersUseCase(repo)

    @Provides @ViewModelScoped
    fun provideSignInUseCase(repo: UserProfileRepository): SignInUseCase =
        SignInUseCase(repo)

    @Provides @ViewModelScoped
    fun provideRegisterUseCase(repo: UserProfileRepository): RegisterUseCase =
        RegisterUseCase(repo)

    @Provides @ViewModelScoped
    fun provideSaveProfileUseCase(repo: UserProfileRepository): SaveProfileUseCase =
        SaveProfileUseCase(repo)

    @Provides @ViewModelScoped
    fun provideGenerateAiExplanationUseCase(repo: AiExplanationRepository): GenerateAiExplanationUseCase =
        GenerateAiExplanationUseCase(repo)
}
