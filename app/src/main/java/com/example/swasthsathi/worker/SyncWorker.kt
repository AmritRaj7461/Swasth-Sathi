package com.example.swasthsathi.worker

import android.content.Context
import androidx.room.Room
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.swasthsathi.data.local.SwasthDatabase
import com.example.swasthsathi.data.remote.api.SwasthApi
import com.example.swasthsathi.data.repository.PatientRepositoryImpl
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val database = Room.databaseBuilder(
            applicationContext,
            SwasthDatabase::class.java,
            "swasth_db"
        ).build()
        
        val retrofit = Retrofit.Builder()
            .baseUrl("https://mock-swasth-api.herokuapp.com/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            
        val api = retrofit.create(SwasthApi::class.java)
        val repository = PatientRepositoryImpl(database.patientDao, api)

        return try {
            val success = repository.syncPatients()
            if (success) {
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
