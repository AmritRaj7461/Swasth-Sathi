package com.example.swasthsathi.di

import com.example.swasthsathi.data.repository.PatientRepository
import com.example.swasthsathi.data.repository.PatientRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindPatientRepository(
        impl: PatientRepositoryImpl
    ): PatientRepository
}
