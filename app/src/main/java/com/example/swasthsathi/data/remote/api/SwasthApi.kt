package com.example.swasthsathi.data.remote.api

import com.example.swasthsathi.data.remote.dto.PatientDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SwasthApi {
    @GET("patients")
    suspend fun getPatients(): List<PatientDto>

    @POST("patients/sync")
    suspend fun syncPatients(@Body patients: List<PatientDto>): SyncResponse
}

data class SyncResponse(
    val success: Boolean,
    val message: String
)
