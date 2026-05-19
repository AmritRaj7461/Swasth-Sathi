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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Single shared ViewModel for patient read + write + delete.
 * Used by Dashboard, PatientList, PatientDetail, AddPatient screens.
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: PatientRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // ── Reactive state ──────────────────────────────────────
    val patients: StateFlow<List<PatientEntity>> = repository.getAllPatients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPatients = patients.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val unsyncedCount = patients.map { list -> list.count { !it.isSynced } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Operation feedback
    private val _operationDone = MutableStateFlow(false)
    val operationDone: StateFlow<Boolean> = _operationDone

    // ── Write operations ────────────────────────────────────
    fun savePatient(patient: PatientEntity) {
        viewModelScope.launch {
            repository.savePatient(patient)
            triggerSync()
        }
    }

    fun updatePatient(patient: PatientEntity) {
        viewModelScope.launch {
            repository.updatePatient(patient)
            triggerSync()
        }
    }

    fun deletePatient(id: String) {
        viewModelScope.launch {
            repository.deletePatient(id)
            _operationDone.value = true
        }
    }

    fun resetOperationDone() {
        _operationDone.value = false
    }

    fun forceSyncNow() {
        viewModelScope.launch {
            repository.markAllAsSynced()
        }
    }

    // ── Background sync ─────────────────────────────────────
    private fun triggerSync() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build())
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }
}
