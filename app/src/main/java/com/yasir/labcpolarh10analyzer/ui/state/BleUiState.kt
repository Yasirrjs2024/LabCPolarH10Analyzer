// BleUiState.kt
package com.yasir.labcpolarh10analyzer.ui.state
import com.polar.sdk.api.PolarBleApi.PolarDeviceDataType
import com.yasir.labcpolarh10analyzer.model.ConnectionState
import com.yasir.labcpolarh10analyzer.model.StreamCapability

/**
 * Represents the complete UI state for the BLE connection
 * and data streaming from the Polar device.
 *
 * This data class encapsulates all relevant information
 * needed to render the UI, including connection status,
 * available data streams, real-time physiological data,
 * historical data, logs, and error messages.
 */
data class BleUiState(
    val scanning: Boolean = false, // Is a scan for devices in progress?
    val connectedDeviceName: String? = null, // Name of the currently connected device
    val connectedDeviceId: String? = null, // ID of the currently connected device
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED, // Current BLE connection state
    val streamsRunning: Boolean = false, // Are HR/ECG/ACC streams currently active?

    val availableStreams: Set<PolarDeviceDataType> = emptySet(), // Supported data streams by the device
    val capability: StreamCapability? = null, // Parsed stream capabilities

    val currentHr: Int? = null, // Latest heart rate value
    val hrHistory: List<Int> = emptyList(), // Historical heart rate data
    val rrIntervals: List<Int> = emptyList(), // Latest RR intervals
    val rrHistory: List<Int> = emptyList(), // Historical RR interval data
    val ecgSamples: List<Int> = emptyList(), // Latest ECG samples
    val accX: List<Int> = emptyList(), // Latest ACC X-axis samples
    val accY: List<Int> = emptyList(), // Latest ACC Y-axis samples
    val accZ: List<Int> = emptyList(), // Latest ACC Z-axis samples
    val rmssd: Double? = null, // Current RMSSD value for HRV analysis

    val log: List<String> = emptyList(), // Log of BLE events and messages
    val error: String? = null // Latest error message, if any
)
