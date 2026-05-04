package com.example.icrs.data.di

import com.example.icrs.data.remote.GroqApi
import com.example.icrs.data.repository.AiExplanationRepositoryImpl
import com.example.icrs.domain.repository.AiExplanationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideGroqApi(): GroqApi = GroqApi()

    @Provides
    @Singleton
    fun provideAiExplanationRepository(api: GroqApi): AiExplanationRepository =
        AiExplanationRepositoryImpl(api)
}
