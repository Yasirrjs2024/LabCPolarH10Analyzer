// StreamCapability.kt
package com.yasir.labcpolarh10analyzer.model
import com.polar.sdk.api.PolarBleApi.PolarDeviceDataType

/**
 * Represents the supported data streams of a connected Polar device.
 *
 * Each flag indicates whether a specific physiological signal
 * (HR, ECG, ACC) is available for online streaming.
 */
data class StreamCapability(
    val hr: Boolean = false,
    val ecg: Boolean = false,
    val acc: Boolean = false
) {
    /**
     * Creates a [StreamCapability] instance from the set of stream types
     * reported by the Polar SDK.
     *
     * @param types Set of supported [PolarDeviceDataType] values.
     * @return A [StreamCapability] describing available streams.
     */
    companion object {
        fun from(types: Set<PolarDeviceDataType>): StreamCapability {
            return StreamCapability(
                hr = PolarDeviceDataType.HR in types,
                ecg = PolarDeviceDataType.ECG in types,
                acc = PolarDeviceDataType.ACC in types
            )
        }
    }
}