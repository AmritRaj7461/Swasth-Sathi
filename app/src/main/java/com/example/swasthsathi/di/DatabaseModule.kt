package com.example.swasthsathi.di

import android.app.Application
import androidx.room.Room
import com.example.swasthsathi.data.local.SwasthDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSwasthDatabase(app: Application): SwasthDatabase {
        return Room.databaseBuilder(
            app,
            SwasthDatabase::class.java,
            "swasth_db"
        ).fallbackToDestructiveMigration()
         .build()
    }

    @Provides
    @Singleton
    fun providePatientDao(db: SwasthDatabase) = db.patientDao
}
