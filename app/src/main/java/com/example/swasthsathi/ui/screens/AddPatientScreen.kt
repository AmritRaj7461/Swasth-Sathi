package com.example.swasthsathi.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.swasthsathi.R
import com.example.swasthsathi.data.local.entity.PatientEntity
import com.example.swasthsathi.viewmodel.DashboardViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPatientScreen(
    onNavigateBack: () -> Unit,
    patientId: String? = null,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val patients by viewModel.patients.collectAsStateWithLifecycle()
    val editingPatient = remember(patientId, patients) { patients.find { it.id == patientId } }

    var name by remember { mutableStateOf(editingPatient?.name ?: "") }
    var age by remember { mutableStateOf(editingPatient?.age?.toString() ?: "") }
    var gender by remember { mutableStateOf(editingPatient?.gender ?: "Female") }
    var phone by remember { mutableStateOf(editingPatient?.phone ?: "") }
    var address by remember { mutableStateOf(editingPatient?.address ?: "") }
    var disease by remember { mutableStateOf(editingPatient?.disease ?: "Normal") }
    var isPregnant by remember { mutableStateOf(editingPatient?.isPregnant ?: false) }

    val diseasesList = listOf("Normal", "Tuberculosis", "Malaria", "Dengue", "Diabetes")
    var expandedDisease by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (patientId == null) stringResource(R.string.add_patient) else stringResource(R.string.edit), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionHeader(stringResource(R.string.patient_info))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.full_name)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { /* TODO: Speech to Text */ }) {
                        Icon(Icons.Default.Mic, contentDescription = "Voice Input")
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = age,
                    onValueChange = { if (it.all { char -> char.isDigit() }) age = it },
                    label = { Text(stringResource(R.string.age)) },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp)
                )

                Column(modifier = Modifier.weight(1.5f)) {
                    Text(stringResource(R.string.gender), style = MaterialTheme.typography.labelMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = gender == "Female", onClick = { gender = "Female" })
                        Text("F", modifier = Modifier.padding(end = 8.dp))
                        RadioButton(selected = gender == "Male", onClick = { gender = "Male" })
                        Text("M", modifier = Modifier.padding(end = 8.dp))
                        RadioButton(selected = gender == "Other", onClick = { gender = "Other" })
                        Text("O")
                    }
                }
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) phone = it },
                label = { Text(stringResource(R.string.phone_number)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(stringResource(R.string.village_address)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                minLines = 2
            )

            // Disease Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedDisease,
                onExpandedChange = { expandedDisease = !expandedDisease }
            ) {
                OutlinedTextField(
                    value = disease,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status / Disease") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDisease) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(16.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedDisease,
                    onDismissRequest = { expandedDisease = false }
                ) {
                    diseasesList.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                disease = selectionOption
                                expandedDisease = false
                            }
                        )
                    }
                }
            }

            // ANC Toggle (Only if Female)
            if (gender == "Female") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPregnant) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f) 
                                         else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.anc_case_pregnant), fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.anc_case_desc), style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = isPregnant, onCheckedChange = { isPregnant = it })
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (name.isNotBlank() && age.isNotBlank()) {
                        val patient = PatientEntity(
                            id = editingPatient?.id ?: UUID.randomUUID().toString(),
                            name = name,
                            age = age.toInt(),
                            gender = gender,
                            disease = disease,
                            phone = phone,
                            address = address,
                            isPregnant = if (gender == "Female") isPregnant else false,
                            lastUpdated = System.currentTimeMillis(),
                            isSynced = false
                        )
                        if (patientId == null) viewModel.savePatient(patient)
                        else viewModel.updatePatient(patient)
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (patientId == null) stringResource(R.string.save_patient) else stringResource(R.string.update_patient))
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
}
