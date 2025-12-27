// BleViewModel.kt
package com.yasir.labcpolarh10analyzer.viewmodel
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yasir.labcpolarh10analyzer.ble.BleEvent
import com.yasir.labcpolarh10analyzer.ble.PolarBleManager
import com.yasir.labcpolarh10analyzer.model.ConnectionState
import com.yasir.labcpolarh10analyzer.ui.state.BleUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel managing BLE scanning, connection, and data streaming
 * from Polar H10 heart rate monitors.
 *
 * This ViewModel interfaces with the [PolarBleManager] to handle
 * BLE operations and exposes a [BleUiState] via a StateFlow for
 * the UI to observe. It processes BLE events such as scanning,
 * connecting, receiving HR/ECG/ACC data, and updates the UI state
 * accordingly.
 *
 * Key functionalities include:
 * - Initiating and stopping BLE scans.
 * - Managing connection states and device information.
 * - Collecting and buffering heart rate, ECG, and accelerometer data.
 * - Logging BLE events for UI display.
 *
 * @param app Application context used for BLE operations.
 */
class BleViewModel(app: Application) : AndroidViewModel(app) {
    private val bleManager = PolarBleManager(app)
    private val _uiState = MutableStateFlow(BleUiState())
    val uiState = _uiState.asStateFlow()
    private val logBuffer = mutableListOf<String>()
    private var logFlushJob: Job? = null
    private val rmssdWindowSize = 20

    init {
        observeBleEvents()
    }

    /**
     * Observes BLE events emitted by the [PolarBleManager]
     * and updates the UI state accordingly.
     */
    private fun observeBleEvents() {
        viewModelScope.launch {
            bleManager.events.collect { event ->
                when (event) {
                    // Handle various BLE events and update UI state
                    is BleEvent.ScanStarted -> {
                        _uiState.value = _uiState.value.copy(
                            scanning = true,
                            connectionState = ConnectionState.CONNECTING
                        )
                        updateLog("Scanning for Polar devices...")
                    }
                    // Detected a device during scan
                    is BleEvent.DeviceFound -> {
                        updateLog("Found: ${event.device.name}")
                    }
                    // Scan has stopped
                    is BleEvent.ScanStopped -> {
                        val nextState =
                            if (_uiState.value.connectionState == ConnectionState.CONNECTED) {
                                _uiState.value.connectionState
                            } else {
                                ConnectionState.DISCONNECTED
                            }
                        _uiState.value = _uiState.value.copy(
                            scanning = false,
                            connectionState = nextState
                        )
                        updateLog("Scan stopped")
                    }
                    // Attempting to connect to a device
                    is BleEvent.Connecting -> {
                        updateLog("Connecting to ${event.deviceId}")
                    }
                    // Successfully connected to a device
                    is BleEvent.Connected -> {
                        _uiState.value = _uiState.value.copy(
                            connectedDeviceId = event.id,
                            connectedDeviceName = event.name,
                            scanning = false,
                            connectionState = ConnectionState.CONNECTED,
                            streamsRunning = false
                        )
                        updateLog("Connected to ${event.name}")
                        flushLogsNow()
                    }
                    // Disconnected from the device
                    is BleEvent.Disconnected -> {
                        _uiState.value = _uiState.value.copy(
                            connectedDeviceId = null,
                            connectedDeviceName = null,
                            capability = null,
                            streamsRunning = false,
                            connectionState = ConnectionState.DISCONNECTED
                        )
                        updateLog("Disconnected")
                        flushLogsNow()
                    }
                    // Errors from the BLE layer
                    is BleEvent.Error -> {
                        if (isUserFacingError(event.message)) {
                            _uiState.value = _uiState.value.copy(
                                error = event.message
                            )
                        }
                        updateLog("Error: ${event.message}")
                    }
                    // Informational events
                    is BleEvent.Log -> {
                        updateLog(event.message)
                    }
                    // Received available data streams from the device
                    is BleEvent.CapabilitiesDetected -> {
                        _uiState.value = _uiState.value.copy(
                            capability = event.capability
                        )
                        updateLog("Capabilities confirmed:")
                        updateLog("HR  : ${event.capability.hr}")
                        updateLog("ECG : ${event.capability.ecg}")
                        updateLog("ACC : ${event.capability.acc}")
                        flushLogsNow()
                    }
                    // Received HR and RR data packet
                    is BleEvent.HrPacket -> {
                        // Append HR sample to a rolling buffer (history)
                        val newHrHistory =
                            (_uiState.value.hrHistory + event.hr)
                                .takeLast(60)
                        // Append RR samples to a rolling buffer (tachogram)
                        val newRrHistory =
                            (_uiState.value.rrHistory + event.rr)
                                .takeLast(300)
                        val rmssdValue = calculateRmssd(
                            newRrHistory.takeLast(rmssdWindowSize)
                        )
                        _uiState.value = _uiState.value.copy(
                            currentHr = event.hr,
                            hrHistory = newHrHistory,
                            rrIntervals = event.rr,       // last packet
                            rrHistory = newRrHistory,     // full buffer
                            rmssd = rmssdValue
                        )
                    }
                    // Received ECG data packet
                    is BleEvent.EcgPacket -> {
                        val updated =
                            (_uiState.value.ecgSamples + event.samples)
                                .takeLast(1000) // ~2-3 seconds waveform
                        _uiState.value = _uiState.value.copy(
                            ecgSamples = updated
                        )
                    }
                    // Received ACC data packet
                    is BleEvent.AccPacket -> {
                        _uiState.value = _uiState.value.copy(
                            accX = (_uiState.value.accX + event.x).takeLast(500),
                            accY = (_uiState.value.accY + event.y).takeLast(500),
                            accZ = (_uiState.value.accZ + event.z).takeLast(500)
                        )
                    }
                }
            }
        }
    }

    /**
     * Calculates the RMSSD (Root Mean Square of Successive Differences)
     * from a list of RR intervals.
     *
     * RMSSD is a time-domain measure of heart rate variability (HRV)
     * that reflects the short-term variations in heart rate.
     *
     * @param rr List of RR intervals in milliseconds.
     * @return The calculated RMSSD value, or null if insufficient data.
     */
    private fun calculateRmssd(rr: List<Int>): Double? {
        if (rr.size < 2) return null
        val diffs = rr.zipWithNext { a, b ->
            val diff = b - a
            diff * diff
        }
        val mean = diffs.average()
        return kotlin.math.sqrt(mean)
    }

    /** Starts scanning for Polar devices. */
    fun startScan() {
        updateLog("Scan started")
        _uiState.value = _uiState.value.copy(scanning = true)
        bleManager.startScan()
    }

    /** Starts a new session by clearing data and starting streams. */
    fun startSession() {
        val deviceId = _uiState.value.connectedDeviceId
        val capability = _uiState.value.capability
        if (deviceId == null || capability == null) {
            updateLog("Cannot start session: device not ready")
            return
        }
        if (_uiState.value.streamsRunning) {
            updateLog("Session already running")
            return
        }
        _uiState.value = _uiState.value.copy(
            currentHr = null,
            hrHistory = emptyList(),
            rrIntervals = emptyList(),
            rrHistory = emptyList(),
            ecgSamples = emptyList(),
            accX = emptyList(),
            accY = emptyList(),
            accZ = emptyList(),
            rmssd = null,
            streamsRunning = true
        )
        updateLog("Session started")
        if (capability.hr) bleManager.startHrStream(deviceId)
        if (capability.ecg) bleManager.startEcgStream(deviceId)
        if (capability.acc) bleManager.startAccStream(deviceId)
    }

    /** Stops all active data streams. */
    fun stopStreams() {
        if (_uiState.value.streamsRunning) {
            bleManager.stopStreams()
            _uiState.value = _uiState.value.copy(streamsRunning = false)
        }
    }

    /** Stops an ongoing scan for devices. */
    fun stopScan() {
        bleManager.stopScan()
    }

    /** Updates the log buffer and schedules a flush to the UI state. */
    private fun updateLog(msg: String) {
        logBuffer.add(msg)
        if (logFlushJob == null) {
            logFlushJob = viewModelScope.launch {
                delay(300) // debounce interval (ms)
                val merged = _uiState.value.log + logBuffer
                _uiState.value = _uiState.value.copy(
                    log = merged.takeLast(200) // keep last 200 lines max
                )
                logBuffer.clear()
                logFlushJob = null
            }
        }
    }

    private fun isUserFacingError(message: String): Boolean {
        val lower = message.lowercase()
        return !(lower.startsWith("capability check failed") ||
            lower.contains("streams stopped"))
    }

    /** Immediately flushes the log buffer to the UI state. */
    private fun flushLogsNow() {
        if (logBuffer.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                log = (_uiState.value.log + logBuffer).takeLast(200)
            )
            logBuffer.clear()
        }
    }

    /** Cleans up BLE resources when the ViewModel is cleared. */
    override fun onCleared() {
        super.onCleared()
        bleManager.shutdown()
    }
}
