package com.example.swasthsathi.data.remote.dto

data class PatientDto(
    val id: String,
    val name: String,
    val age: Int,
    val gender: String,
    val disease: String,
    val isPregnant: Boolean,
    val address: String,
    val phone: String,
    val lastUpdated: Long
)
