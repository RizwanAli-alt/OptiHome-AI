package com.example.optihome.ai.presentation.ui.energy

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.optihome.ai.presentation.ui.components.EnergyMetricsCard
import com.example.optihome.ai.presentation.ui.components.EnergyChart
import com.example.optihome.ai.presentation.ui.components.EnergyChartPoint
import com.example.optihome.ai.presentation.ui.components.TimeRange

/**
 * Energy Monitor Screen - SRS EM-FR-01
 * Shows real-time and historical energy data
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnergyMonitorScreen(
    navController: NavController,
    viewModel: EnergyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Energy Monitor") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.exportData() }) {
                        Icon(Icons.Default.Share, "Export")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Real-time metrics
            item {
                EnergyMetricsCard(
                    totalPower = uiState.totalPower,
                    dailyConsumption = uiState.dailyConsumption,
                    monthlyCost = uiState.monthlyCost,
                    onViewDetails = { /* Already on details screen */ }
                )
            }

            // Device selector
            item {
                Text(
                    text = "Select Device",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Device dropdown/filter
                uiState.devices.forEach { device ->
                    DeviceEnergyCard(
                        device = device,
                        isSelected = device.id == uiState.selectedDeviceId,
                        onSelect = { viewModel.selectDevice(device.id) },
                        currentPower = uiState.deviceMetrics[device.id]?.power ?: 0f,
                        dailyConsumption = uiState.deviceMetrics[device.id]?.dailyConsumption ?: 0f
                    )
                }
            }

            // Charts section
            if (uiState.selectedDeviceId != null) {
                item {
                    Text(
                        text = "Energy Trends",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                item {
                    EnergyChart(
                        data = uiState.chartData,
                        timeRange = uiState.selectedTimeRange
                    )
                }

                // Time range selector
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TimeRangeButton(
                            label = "1H",
                            selected = uiState.selectedTimeRange == TimeRange.HOUR_1,
                            onClick = { viewModel.setTimeRange(TimeRange.HOUR_1) }
                        )
                        TimeRangeButton(
                            label = "24H",
                            selected = uiState.selectedTimeRange == TimeRange.DAY_1,
                            onClick = { viewModel.setTimeRange(TimeRange.DAY_1) }
                        )
                        TimeRangeButton(
                            label = "7D",
                            selected = uiState.selectedTimeRange == TimeRange.WEEK_1,
                            onClick = { viewModel.setTimeRange(TimeRange.WEEK_1) }
                        )
                        TimeRangeButton(
                            label = "30D",
                            selected = uiState.selectedTimeRange == TimeRange.MONTH_1,
                            onClick = { viewModel.setTimeRange(TimeRange.MONTH_1) }
                        )
                    }
                }

                // Anomaly alerts
                if (uiState.anomalies.isNotEmpty()) {
                    item {
                        Text(
                            text = "Recent Anomalies",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    items(uiState.anomalies) { anomaly ->
                        AnomalyCard(anomaly = anomaly)
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceEnergyCard(
    device: com.example.optihome.ai.data.local.entities.Device,
    isSelected: Boolean,
    onSelect: () -> Unit,
    currentPower: Float,
    dailyConsumption: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        onClick = onSelect
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.deviceName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Room: ${device.room}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${currentPower.toInt()}W",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${dailyConsumption.toInt()}Wh today",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun TimeRangeButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Text(label)
    }
}

@Composable
fun AnomalyCard(anomaly: EnergyAnomaly) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Anomaly",
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = anomaly.title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = anomaly.description,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}