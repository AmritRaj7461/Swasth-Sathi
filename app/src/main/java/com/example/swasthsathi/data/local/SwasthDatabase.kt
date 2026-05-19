package com.example.swasthsathi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.swasthsathi.data.local.dao.PatientDao
import com.example.swasthsathi.data.local.entity.PatientEntity

@Database(entities = [PatientEntity::class], version = 2, exportSchema = false)
abstract class SwasthDatabase : RoomDatabase() {
    abstract val patientDao: PatientDao
}
