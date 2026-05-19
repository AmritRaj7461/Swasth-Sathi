package com.example.swasthsathi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.swasthsathi.data.local.entity.PatientEntity
import com.example.swasthsathi.data.repository.PatientRepository
import com.example.swasthsathi.worker.SyncWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PatientViewModel @Inject constructor(
    private val repository: PatientRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    fun savePatient(patient: PatientEntity) = viewModelScope.launch {
        repository.savePatient(patient)
        triggerSync()
    }

    fun updatePatient(patient: PatientEntity) = viewModelScope.launch {
        repository.updatePatient(patient)
        triggerSync()
    }

    fun deletePatient(id: String) = viewModelScope.launch {
        repository.deletePatient(id)
    }

    private fun triggerSync() {
        WorkManager.getInstance(context).enqueue(
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
        )
    }
}
