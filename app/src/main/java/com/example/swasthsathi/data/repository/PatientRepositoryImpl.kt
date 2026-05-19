package com.example.swasthsathi.data.repository

import com.example.swasthsathi.data.local.dao.PatientDao
import com.example.swasthsathi.data.local.entity.PatientEntity
import com.example.swasthsathi.data.remote.api.SwasthApi
import com.example.swasthsathi.data.remote.dto.PatientDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PatientRepositoryImpl @Inject constructor(
    private val dao: PatientDao,
    private val api: SwasthApi
) : PatientRepository {

    override fun getAllPatients(): Flow<List<PatientEntity>> {
        return dao.getAllPatients()
    }

    override suspend fun getPatientById(id: String): PatientEntity? {
        return dao.getPatientById(id)
    }

    override suspend fun savePatient(patient: PatientEntity) {
        dao.insertPatient(patient.copy(isSynced = false, lastUpdated = System.currentTimeMillis()))
    }

    override suspend fun updatePatient(patient: PatientEntity) {
        dao.insertPatient(patient.copy(isSynced = false, lastUpdated = System.currentTimeMillis()))
    }

    override suspend fun deletePatient(id: String) {
        dao.deletePatient(id)
    }

    override suspend fun syncPatients(): Boolean {
        return try {
            val unsynced = dao.getUnsyncedPatients()
            if (unsynced.isEmpty()) return true

            // Map to DTOs
            val dtos = unsynced.map {
                PatientDto(
                    id = it.id,
                    name = it.name,
                    age = it.age,
                    gender = it.gender,
                    disease = it.disease,
                    isPregnant = it.isPregnant,
                    address = it.address,
                    phone = it.phone,
                    lastUpdated = it.lastUpdated
                )
            }

            // Sync with backend
            val response = api.syncPatients(dtos)
            if (response.success) {
                // Update local DB to synced
                val syncedEntities = unsynced.map { it.copy(isSynced = true) }
                dao.insertPatients(syncedEntities)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // If offline, it fails here but that's expected
            false
        }
    }

    override suspend fun markAllAsSynced() {
        dao.markAllAsSynced()
    }
}
