// ConnectionStatusBanner.kt
package com.yasir.labcpolarh10analyzer.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yasir.labcpolarh10analyzer.model.ConnectionState

/**
 * Displays a visual connection status banner at the top of the screen.
 *
 * The banner reflects the current BLE connection state using color
 * and text cues:
 * - Connected
 * - Connecting
 * - Disconnected
 *
 * This component is purely UI-driven and reacts to the provided
 * [ConnectionState] without containing any business logic.
 *
 * @param state Current BLE connection state used to determine
 *              banner text and background color.
 */
@Composable
fun ConnectionStatusBanner(state: ConnectionState) {
    val (text, color) = when (state) {
        ConnectionState.CONNECTED ->
            "Connected" to Color(0xFF2E7D32)
        ConnectionState.CONNECTING ->
            "Connecting..." to Color(0xFFF9A825)
        ConnectionState.DISCONNECTED ->
            "Disconnected" to Color(0xFFC62828)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
