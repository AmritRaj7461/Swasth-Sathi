package com.example.swasthsathi.data.repository

import com.example.swasthsathi.data.local.entity.PatientEntity
import kotlinx.coroutines.flow.Flow

interface PatientRepository {
    fun getAllPatients(): Flow<List<PatientEntity>>
    suspend fun getPatientById(id: String): PatientEntity?
    suspend fun savePatient(patient: PatientEntity)
    suspend fun updatePatient(patient: PatientEntity)
    suspend fun deletePatient(id: String)
    suspend fun syncPatients(): Boolean
    suspend fun markAllAsSynced()
}
