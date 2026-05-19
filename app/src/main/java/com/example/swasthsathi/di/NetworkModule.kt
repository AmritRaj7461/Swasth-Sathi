package com.example.swasthsathi.di

import com.example.swasthsathi.data.remote.api.SwasthApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://mock-swasth-api.herokuapp.com/api/") // Dummy mock URL
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideSwasthApi(retrofit: Retrofit): SwasthApi {
        return retrofit.create(SwasthApi::class.java)
    }
}
