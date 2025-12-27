// CapabilityScreen.kt
package com.yasir.labcpolarh10analyzer.ui.screen
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yasir.labcpolarh10analyzer.model.StreamCapability

/**
 * Renders the capability overview screen for the connected Polar device.
 *
 * @param capability Contains the supported data streams detected from the device.
 * @param onNavigateHr Callback invoked when HR capability is available,
 *                     triggering navigation to the live HR screen.
 */
@Composable
fun CapabilityScreen(capability: StreamCapability, onNavigateHr: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text(
            "Available Streams",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(Modifier.height(12.dp))
        if (capability.hr) {
            StreamCard("Heart Rate", "Live HR + RR intervals")
        }
        if (capability.ecg) {
            StreamCard("ECG", "Raw ECG waveform")
        }
        if (capability.acc) {
            StreamCard("ACC", "Chest motion (3-axis)")
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onNavigateHr,
            enabled = capability.hr,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open Live Stream")
        }
    }
}

/**
 * Simple UI card used to display an available data stream type.
 *
 * @param title Display name of the stream (e.g., HR, ECG, ACC).
 * @param desc Short description of what the stream represents.
 */
@Composable
private fun StreamCard(title: String, desc: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(desc, style = MaterialTheme.typography.bodySmall)
        }
    }
}
