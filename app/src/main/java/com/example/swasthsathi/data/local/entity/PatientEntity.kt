package com.example.swasthsathi.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String, // UUID
    val name: String,
    val age: Int,
    val gender: String,
    val disease: String,
    val isPregnant: Boolean,
    val address: String,
    val phone: String,
    val lastUpdated: Long, // timestamp
    val isSynced: Boolean // true if synced with backend
)
