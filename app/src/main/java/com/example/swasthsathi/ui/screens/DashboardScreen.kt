package com.example.swasthsathi.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.swasthsathi.R
import com.example.swasthsathi.data.local.entity.PatientEntity
import com.example.swasthsathi.ui.components.SyncStatusChip
import com.example.swasthsathi.ui.theme.SyncedGreen
import com.example.swasthsathi.ui.theme.UnsyncedOrange
import com.example.swasthsathi.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAddPatient: () -> Unit,
    onNavigateToPatientList: () -> Unit,
    onNavigateToPatientDetail: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToChatbot: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val totalPatients by viewModel.totalPatients.collectAsStateWithLifecycle()
    val unsyncedCount by viewModel.unsyncedCount.collectAsStateWithLifecycle()
    val patients by viewModel.patients.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text(stringResource(R.string.asha_worker_dashboard),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                    }
                },
                actions = {
                    SyncStatusChip(unsyncedCount = unsyncedCount)
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings),
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                var showTooltip by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    while (true) {
                        showTooltip = true
                        kotlinx.coroutines.delay(3000)
                        showTooltip = false
                        kotlinx.coroutines.delay(7000)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    AnimatedVisibility(
                        visible = showTooltip,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut() + slideOutVertically { it / 2 }
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            shadowElevation = 4.dp,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = "Ask your Bot",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    FloatingActionButton(
                        onClick = onNavigateToChatbot,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        shape = CircleShape,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(Icons.Rounded.SmartToy, contentDescription = "AI Bot")
                    }
                }

                ExtendedFloatingActionButton(
                    onClick = onNavigateToAddPatient,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.add_patient), fontWeight = FontWeight.SemiBold) },
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Gradient stats header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(Modifier.weight(1f), Icons.Rounded.People, MaterialTheme.colorScheme.primary, totalPatients.toString(), stringResource(R.string.total_patients))
                        StatCard(Modifier.weight(1f), Icons.Rounded.SyncProblem, UnsyncedOrange, unsyncedCount.toString(), stringResource(R.string.pending_sync))
                        StatCard(Modifier.weight(1f), Icons.Rounded.PregnantWoman, MaterialTheme.colorScheme.secondary, patients.count { it.isPregnant }.toString(), stringResource(R.string.anc_cases))
                        StatCard(Modifier.weight(1f), Icons.Rounded.CheckCircle, SyncedGreen, (totalPatients - unsyncedCount).toString(), stringResource(R.string.synced))
                    }
                }
            }

            // Quick actions
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(stringResource(R.string.quick_actions))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickAction(Modifier.weight(1f), Icons.Rounded.PersonAdd, MaterialTheme.colorScheme.primary, stringResource(R.string.add_patient), onClick = onNavigateToAddPatient)
                        QuickAction(Modifier.weight(1f), Icons.Rounded.FormatListBulleted, MaterialTheme.colorScheme.secondary, stringResource(R.string.all_patients), onClick = onNavigateToPatientList)
                        QuickAction(Modifier.weight(1f), Icons.Rounded.CloudSync, UnsyncedOrange, "Sync Now", onClick = { viewModel.forceSyncNow() })
                    }
                }
            }

            // Summary cards row
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.History,
                        iconTint = MaterialTheme.colorScheme.primary,
                        label = stringResource(R.string.last_7_days),
                        value = patients.filter {
                            System.currentTimeMillis() - it.lastUpdated < 7 * 24 * 60 * 60 * 1000L
                        }.size.toString() + " added"
                    )
                    AnimatedSummaryCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.CloudDone,
                        iconTint = if (unsyncedCount == 0) SyncedGreen else UnsyncedOrange,
                        label = stringResource(R.string.sync_status),
                        value = if (unsyncedCount == 0) stringResource(R.string.all_synced) else "$unsyncedCount pending",
                        onClick = { viewModel.forceSyncNow() }
                    )
                }
            }

            // Recent patients header
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(stringResource(R.string.recent_patients))
                    TextButton(onClick = onNavigateToPatientList) {
                        Text(stringResource(R.string.view_all), style = MaterialTheme.typography.labelLarge)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null,
                            modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (patients.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(stringResource(R.string.no_patients_yet), style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(stringResource(R.string.tap_to_register),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(patients.take(5), key = { it.id }) { patient ->
                    var visible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { visible = true }
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn() + slideInVertically { it / 2 }
                    ) {
                        DashPatientRow(patient = patient,
                            onClick = { onNavigateToPatientDetail(patient.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, icon: ImageVector, iconTint: Color, value: String, label: String) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.1f))
                )
            )
            .padding(vertical = 12.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = Color.White,
                fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f), maxLines = 1)
        }
    }
}

@Composable
private fun QuickAction(modifier: Modifier, icon: ImageVector, iconTint: Color, label: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.92f else 1f, label = "scale")

    Card(
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium, maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun SummaryCard(modifier: Modifier, icon: ImageVector, iconTint: Color, label: String, value: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AnimatedSummaryCard(modifier: Modifier, icon: ImageVector, iconTint: Color, label: String, value: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, label = "scale")

    Card(
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun DashPatientRow(patient: PatientEntity, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.98f else 1f, label = "scale")

    ListItem(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        headlineContent = { Text(patient.name, fontWeight = FontWeight.SemiBold) },
        supportingContent = {
            Text("${patient.age} " + stringResource(R.string.yrs) + " • ${patient.gender}" +
                    if (patient.isPregnant) " • " + stringResource(R.string.anc) else "")
        },
        leadingContent = {
            Surface(modifier = Modifier.size(42.dp), shape = RoundedCornerShape(11.dp),
                color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Person, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary)
                }
            }
        },
        trailingContent = {
            Surface(shape = RoundedCornerShape(20.dp),
                color = if (patient.isSynced) SyncedGreen.copy(0.12f) else UnsyncedOrange.copy(0.12f)) {
                Icon(
                    if (patient.isSynced) Icons.Rounded.Check else Icons.Rounded.Sync,
                    contentDescription = null,
                    tint = if (patient.isSynced) SyncedGreen else UnsyncedOrange,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp).size(16.dp)
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
    HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
}
