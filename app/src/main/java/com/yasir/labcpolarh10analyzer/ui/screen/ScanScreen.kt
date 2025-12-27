// ScanScreen.kt
package com.yasir.labcpolarh10analyzer.ui.screen
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yasir.labcpolarh10analyzer.model.ConnectionState
import com.yasir.labcpolarh10analyzer.ui.components.ConnectionStatusBanner
import com.yasir.labcpolarh10analyzer.viewmodel.BleViewModel

/**
 * Renders the BLE scanning screen for discovering Polar H10 devices.
 *
 * This screen allows users to initiate a scan for nearby Polar H10
 * heart rate monitors. It displays real-time scan status, connection
 * state, and logs of BLE events.
 *
 * @param vm ViewModel managing BLE scanning and connection logic.
 * @param onNavigateHr Callback invoked when the user chooses
 *                     to open the live stream screen.
 * @param onBack Callback invoked when the user wants to return
 *               to the previous screen.
 */
@Composable
fun ScanScreen(
    vm: BleViewModel = viewModel(),
    onNavigateHr: () -> Unit,
    onBack: () -> Unit
) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current
    var showLogs by rememberSaveable { mutableStateOf(false) }
    // Toast: Scan started
    LaunchedEffect(state.scanning) {
        if (state.scanning) {
            Toast.makeText(
                context,
                "Searching for Polar H10...",
                Toast.LENGTH_LONG
            ).show()
        }
    }
    // Toast: No device found after scan
    LaunchedEffect(
        state.scanning,
        state.capability,
        state.connectedDeviceName
    ) {
        if (
            !state.scanning &&
            state.capability == null &&
            state.connectedDeviceName == null &&
            state.log.lastOrNull()?.contains("Scan stopped") == true
        ) {
            Toast.makeText(
                context,
                "No Polar H10 found",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Toast: BLE / Scan errors
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(
                context,
                it,
                Toast.LENGTH_LONG
            ).show()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        ConnectionStatusBanner(state.connectionState)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Polar H10 Scanner",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { vm.startScan() },
                enabled = !state.scanning
            ) {
                Text(if (state.scanning) "Scanning..." else "Scan")
            }

            Spacer(Modifier.height(8.dp))
            state.connectedDeviceName?.let {
                Text(
                    "Connected: $it",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            state.capability?.let { cap ->
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(Modifier.padding(8.dp)) {
                        Text(
                            "Confirmed Streams",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Heart Rate : ${if (cap.hr) "YES" else "NO"}")
                        Text("ECG        : ${if (cap.ecg) "YES" else "NO"}")
                        Text("ACC        : ${if (cap.acc) "YES" else "NO"}")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onNavigateHr,
                    enabled = state.connectionState == ConnectionState.CONNECTED,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Live Stream")
                }
            }
            if (state.log.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { showLogs = !showLogs },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showLogs) "Hide Logs" else "Show Logs")
                }
            }
            if (showLogs) {
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(state.log) { line ->
                        Text(
                            line,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to Home")
            }
        }
    }
}
