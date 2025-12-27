// BleEvent.kt
package com.yasir.labcpolarh10analyzer.ble
import com.polar.sdk.api.model.PolarDeviceInfo
import com.yasir.labcpolarh10analyzer.model.StreamCapability

/**
 * Represents all BLE-related events emitted by the Polar BLE layer.
 *
 * These events are produced by [PolarBleManager] and consumed by the ViewModel
 * to update UI state in a reactive and lifecycle-safe way.
 *
 * The sealed class ensures exhaustive handling of all BLE states such as:
 * - device discovery
 * - connection lifecycle
 * - data streaming (HR, ECG, ACC)
 * - errors and scan state changes
 */

sealed class BleEvent {
    data class Connecting(val deviceId: String) : BleEvent()
    data class Connected(val id: String, val name: String) : BleEvent()
    data class Disconnected(val id: String) : BleEvent()
    data class DeviceFound(val device: PolarDeviceInfo) : BleEvent()
    object ScanStarted : BleEvent()
    object ScanStopped : BleEvent()
    data class Error(val message: String) : BleEvent()
    data class Log(val message: String) : BleEvent()
    data class CapabilitiesDetected(val capability: StreamCapability) : BleEvent()
    data class HrPacket(val hr: Int, val rr: List<Int>) : BleEvent() // hr in bpm, rr in ms
    data class EcgPacket(val samples: List<Int>) : BleEvent() // raw microvolt values from H10
    data class AccPacket(val x: List<Int>, val y: List<Int>, val z: List<Int>) : BleEvent() // raw accelerometer values from H10
}
