// HrStreamScreen.kt
package com.yasir.labcpolarh10analyzer.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yasir.labcpolarh10analyzer.ui.components.ConnectionStatusBanner
import com.yasir.labcpolarh10analyzer.viewmodel.BleViewModel

/**
 * Displays the main real-time monitoring screen for the connected Polar device.
 *
 * This screen visualizes all live physiological signals received from the device:
 * - Heart Rate (HR)
 * - RR intervals and RMSSD (heart rate variability)
 * - ECG waveform (if supported)
 * - Accelerometer (ACC) data for motion tracking
 *
 * It also shows a connection status banner and ensures that all BLE streams
 * are stopped automatically when the user navigates away from the screen.
 *
 * @param vm ViewModel providing live BLE data and connection state.
 * @param onBack Callback invoked when the user exits the monitoring screen.
 */
@Composable
fun HrStreamScreen(
    vm: BleViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(state.connectedDeviceId, state.capability, state.streamsRunning) {
        if (!state.streamsRunning && state.connectedDeviceId != null && state.capability != null) {
            vm.startSession()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            vm.stopStreams()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        ConnectionStatusBanner(state.connectionState)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Live Heart Rate",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(16.dp))
            // HR
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.currentHr?.let { "$it bpm" } ?: "-- bpm",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Heart Rate", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(16.dp))
            // RMSSD
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("RMSSD", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = state.rmssd?.let { String.format("%.1f ms", it) } ?: "-- ms",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("RR Tachogram (ms)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            RrTachogramChart(
                rrValues = state.rrHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            if (state.ecgSamples.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("ECG Waveform", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                EcgWaveformChart(
                    ecgSamples = state.ecgSamples,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            if (state.accX.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Chest Motion (ACC)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                AccChart(
                    x = state.accX,
                    y = state.accY,
                    z = state.accZ,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("RR Intervals (ms)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                state.rrIntervals.takeLast(10).forEach { rr ->
                    Card(
                        modifier = Modifier.padding(end = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            text = rr.toString(),
                            modifier = Modifier.padding(8.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Back button
        Button(
            onClick = {
                onBack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}
