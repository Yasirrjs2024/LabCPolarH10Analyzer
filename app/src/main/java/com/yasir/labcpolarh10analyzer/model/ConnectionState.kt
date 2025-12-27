// ConnectionState.kt
package com.yasir.labcpolarh10analyzer.model

/**
 * Represents the current BLE connection state with the Polar device,
 * used by the UI to reflect connection progress and status.
 */
enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}