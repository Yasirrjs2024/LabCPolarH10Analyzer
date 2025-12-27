// MainActivity.kt
package com.yasir.labcpolarh10analyzer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yasir.labcpolarh10analyzer.ui.screen.ScanScreen
import com.yasir.labcpolarh10analyzer.ui.screen.HomeScreen
import com.yasir.labcpolarh10analyzer.ui.screen.HrStreamScreen
import com.yasir.labcpolarh10analyzer.ui.screen.ReadmeScreen
import com.yasir.labcpolarh10analyzer.ui.theme.LabCPolarH10AnalyzerTheme
import com.yasir.labcpolarh10analyzer.viewmodel.BleViewModel

/**
 * Main entry point of the LabC Polar H10 Analyzer application.
 *
 * This activity sets up the Compose UI and navigation structure
 * for the app, managing transitions between the home, scan,
 * readme, and live heart rate screens.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LabCPolarH10AnalyzerTheme {
                val navController = rememberNavController()
                val vm: BleViewModel = viewModel()
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            onNavigateScan = {
                                navController.navigate("scan")
                            },
                            onNavigateReadme = {
                                navController.navigate("readme")
                            }
                        )
                    }
                    composable("scan") {
                        ScanScreen(
                            vm = vm,
                            onNavigateHr = {
                                navController.navigate("hr") {
                                    popUpTo("scan") { inclusive = false }
                                }
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("readme") {
                        ReadmeScreen(
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("hr") {
                        HrStreamScreen(
                            vm = vm,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
