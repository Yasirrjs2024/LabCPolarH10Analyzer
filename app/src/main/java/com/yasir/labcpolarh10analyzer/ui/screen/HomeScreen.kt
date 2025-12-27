// HomeScreen.kt
package com.yasir.labcpolarh10analyzer.ui.screen
import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

/**
 * Home screen of the application.
 *
 * This screen serves as the entry point of the app and provides:
 * - Runtime permission handling for Bluetooth (and location on older Android versions)
 * - Navigation entry to the Scan screen (BLE discovery)
 * - Navigation to the project Readme / description screen
 *
 * The screen ensures that required Bluetooth permissions are granted
 * before allowing the user to proceed with scanning for Polar devices.
 *
 * @param onNavigateScan Callback triggered when the user chooses to start scanning.
 * @param onNavigateReadme Callback triggered when the user opens the project description.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    onNavigateScan: () -> Unit,
    onNavigateReadme: () -> Unit
) {
    val permissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            listOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
    val permState = rememberMultiplePermissionsState(permissions)
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                "🏋 Lab C Workout Analyzer",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                "Yasir Riyadh Jabbar / KTH",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Blue
            )

            Spacer(Modifier.height(32.dp))
            // Grant Permissions
            Button(
                onClick = { permState.launchMultiplePermissionRequest() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (permState.allPermissionsGranted)
                        "Bluetooth permissions granted ✅"
                    else
                        "Grant Bluetooth permissions ❌"
                )
            }

            Spacer(Modifier.height(16.dp))
            // Go to Scan
            Button(
                onClick = onNavigateScan,
                enabled = permState.allPermissionsGranted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Scan BLE / Live Stream")
            }

            Spacer(Modifier.height(16.dp))
            // Readme
            Button(
                onClick = onNavigateReadme,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Readme / Project Info")
            }
        }
    }
}
