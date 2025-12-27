// PolarBleManager.kt
package com.yasir.labcpolarh10analyzer.ble
import android.content.Context
import com.polar.sdk.api.PolarBleApi
import com.polar.sdk.api.PolarBleApiCallback
import com.polar.sdk.api.PolarBleApiDefaultImpl
import com.polar.sdk.api.model.PolarDeviceInfo
import com.polar.sdk.api.model.PolarHrData
import com.polar.sdk.api.model.PolarEcgData
import com.polar.sdk.api.model.EcgSample
import com.polar.sdk.api.model.PolarAccelerometerData
import io.reactivex.rxjava3.disposables.Disposable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.concurrent.TimeUnit
import com.yasir.labcpolarh10analyzer.model.StreamCapability

/**
 * Manages all Bluetooth Low Energy (BLE) interactions with the Polar H10 device.
 *
 * This class acts as the single integration point between the Polar SDK and
 * the application logic. It is responsible for:
 *
 * - Scanning for nearby Polar devices
 * - Establishing and managing the BLE connection lifecycle
 * - Discovering supported online data streams (HR, ECG, ACC)
 * - Starting and stopping individual data streams
 * - Converting SDK callbacks into strongly-typed [BleEvent] emissions
 *
 * The class exposes a reactive event stream using Kotlin Flow, allowing the
 * ViewModel to observe BLE state changes in a lifecycle-safe way.
 *
 * All low-level SDK subscriptions are managed internally and disposed
 * appropriately to prevent memory leaks.
 */

class PolarBleManager(context: Context) {
    private var capabilityDisposable: Disposable? = null
    private var hrDisposable: Disposable? = null
    private var ecgDisposable: Disposable? = null
    private var accDisposable: Disposable? = null
    private var scanDisposable: Disposable? = null
    private var connectedDeviceId: String? = null
    private var capabilityCheckedFor: String? = null
    private val api: PolarBleApi =
        PolarBleApiDefaultImpl.defaultImplementation(
            context,
            setOf(
                PolarBleApi.PolarBleSdkFeature.FEATURE_DEVICE_INFO,
                PolarBleApi.PolarBleSdkFeature.FEATURE_HR,
                PolarBleApi.PolarBleSdkFeature.FEATURE_POLAR_ONLINE_STREAMING
            )
        )
    private val _events = MutableSharedFlow<BleEvent>(extraBufferCapacity = 32)
    val events = _events.asSharedFlow()

    init {
        api.setApiCallback(object : PolarBleApiCallback() {
            override fun deviceConnecting(polarDeviceInfo: PolarDeviceInfo) {
                _events.tryEmit(BleEvent.Connecting(polarDeviceInfo.deviceId))
            }
            override fun deviceConnected(polarDeviceInfo: PolarDeviceInfo) {
                connectedDeviceId = polarDeviceInfo.deviceId
                _events.tryEmit(
                    BleEvent.Connected(
                        id = polarDeviceInfo.deviceId,
                        name = polarDeviceInfo.name
                    )
                )
            }
            override fun deviceDisconnected(polarDeviceInfo: PolarDeviceInfo) {
                connectedDeviceId = null
                capabilityCheckedFor = null
                _events.tryEmit(BleEvent.Disconnected(polarDeviceInfo.deviceId))
            }
            override fun bleSdkFeatureReady(
                identifier: String,
                feature: PolarBleApi.PolarBleSdkFeature
            ) {
                if (
                    feature == PolarBleApi.PolarBleSdkFeature.FEATURE_POLAR_ONLINE_STREAMING &&
                    identifier == connectedDeviceId &&
                    capabilityCheckedFor != identifier
                ) {
                    capabilityCheckedFor = identifier
                    inspectCapabilities(identifier)
                }
            }
            override fun disInformationReceived(
                identifier: String,
                disInfo: com.polar.androidcommunications.api.ble.model.DisInfo
            ) {}
            override fun htsNotificationReceived(
                identifier: String,
                data: com.polar.sdk.api.model.PolarHealthThermometerData
            ) {}
        })
    }

    /**
     * Starts scanning for nearby Polar BLE devices.
     *
     * Emits scan state events and automatically attempts to connect
     * to the first device whose name contains "H10".
     */
    fun startScan(timeoutMs: Long = 15_000L) {
        _events.tryEmit(BleEvent.ScanStarted)
        scanDisposable = api.searchForDevice()
            .timeout(timeoutMs, TimeUnit.MILLISECONDS)
            .subscribe(
                { device ->
                    _events.tryEmit(BleEvent.DeviceFound(device))
                    if (device.name.contains("H10", ignoreCase = true)) {
                        api.connectToDevice(device.deviceId)
                        stopScan()
                    }
                },
                { error ->
                    _events.tryEmit(BleEvent.Error(error.message ?: "Scan error"))
                    stopScan()
                }
            )
    }

    /**
     * Queries the connected device for supported online data streams
     * (HR, ECG, ACC) and emits a [BleEvent.CapabilitiesDetected] event.
     *
     * Does not start streams; it only reports supported types.
     */
    fun inspectCapabilities(deviceId: String) {
        capabilityDisposable?.dispose()
        val typesSingle =
            api.enableSDKMode(deviceId)
                .onErrorComplete()
                .andThen(api.getAvailableOnlineStreamDataTypes(deviceId))
        capabilityDisposable =
            typesSingle.subscribe(
                { types ->
                    val capability = StreamCapability.from(types)
                    _events.tryEmit(
                        BleEvent.CapabilitiesDetected(capability)
                    )
                },
                { error ->
                    val message = errorText(error)
                    if (isPmdOpcodeError(message)) {
                        _events.tryEmit(
                            BleEvent.Log("Online streaming not available, using HR service")
                        )
                    } else {
                        _events.tryEmit(
                            BleEvent.Error("Capability check failed: $message")
                        )
                    }
                    fallbackToHrService(deviceId)
                }
            )
    }

    private fun fallbackToHrService(deviceId: String) {
        capabilityDisposable?.dispose()
        capabilityDisposable =
            api.getAvailableHRServiceDataTypes(deviceId)
                .subscribe(
                    { types ->
                        val capability = StreamCapability.from(types)
                        _events.tryEmit(
                            BleEvent.CapabilitiesDetected(capability)
                        )
                    },
                    { error ->
                        _events.tryEmit(
                            BleEvent.Error("HR service capability check failed: ${errorText(error)}")
                        )
                    }
                )
    }

    private fun errorText(error: Throwable): String {
        val message = error.message
        return if (!message.isNullOrBlank()) message else error.javaClass.simpleName
    }

    private fun isPmdOpcodeError(message: String): Boolean {
        return message.contains("GET_SDK_MODE_STATUS", ignoreCase = true) ||
            message.contains("ERROR_INVALID_OP_CODE", ignoreCase = true)
    }

    /**
     * Starts heart rate (HR) streaming for the connected device.
     *
     * Emits one HR packet per callback, including RR interval data.
     */
    fun startHrStream(deviceId: String) {
        hrDisposable?.dispose()
        hrDisposable =
            api.startHrStreaming(deviceId)
                .subscribe(
                    { hrData: PolarHrData ->
                        val sample = hrData.samples.firstOrNull() ?: return@subscribe
                        _events.tryEmit(
                            BleEvent.HrPacket(
                                hr = sample.hr,
                                rr = sample.rrsMs
                            )
                        )
                    },
                    { error ->
                        _events.tryEmit(
                            BleEvent.Error("HR stream error: ${error.message}")
                        )
                    }
                )
    }

    /**
     * Starts ECG streaming and emits raw ECG samples (in microvolts).
     *
     * Data is received as high-frequency waveform samples.
     */
    fun startEcgStream(deviceId: String) {
        ecgDisposable?.dispose()
        ecgDisposable =
            api.requestStreamSettings(deviceId, PolarBleApi.PolarDeviceDataType.ECG)
                .flatMapPublisher { settings ->
                    api.startEcgStreaming(deviceId, settings)
                }
                .subscribe(
                    { ecgData: PolarEcgData ->
                        val samples = ecgData.samples
                            .filterIsInstance<EcgSample>()
                            .map { it.voltage }
                        if (samples.isNotEmpty()) {
                            _events.tryEmit(
                                BleEvent.EcgPacket(samples)
                            )
                        }
                    },
                    { error ->
                        _events.tryEmit(
                            BleEvent.Error("ECG stream error: ${error.message}")
                        )
                    }
                )
    }

    /**
     * Starts accelerometer (ACC) streaming and emits raw X, Y, Z samples.
     *
     * Data is received as high-frequency accelerometer samples.
     */
    fun startAccStream(deviceId: String) {
        accDisposable?.dispose()
        accDisposable =
            api.requestStreamSettings(deviceId, PolarBleApi.PolarDeviceDataType.ACC)
                .flatMapPublisher { settings ->
                    api.startAccStreaming(deviceId, settings)
                }
                .subscribe(
                    { accData: PolarAccelerometerData ->
                        val x = accData.samples.map { it.x }
                        val y = accData.samples.map { it.y }
                        val z = accData.samples.map { it.z }
                        if (x.isNotEmpty()) {
                            _events.tryEmit(
                                BleEvent.AccPacket(x, y, z)
                            )
                        }
                    },
                    { error ->
                        _events.tryEmit(
                            BleEvent.Error("ACC stream error: ${error.message}")
                        )
                    }
                )
    }

    /**
     * Stops an ongoing BLE scan and emits a ScanStopped event.
     */
    fun stopScan() {
        scanDisposable?.dispose()
        scanDisposable = null
        _events.tryEmit(BleEvent.ScanStopped)
    }

    /**
     * Stops all active data streams (HR, ECG, ACC).
     * Called when leaving the streaming screen or disconnecting.
     */
    fun stopStreams() {
        hrDisposable?.dispose()
        hrDisposable = null
        ecgDisposable?.dispose()
        ecgDisposable = null
        accDisposable?.dispose()
        accDisposable = null
        _events.tryEmit(BleEvent.Log("Streams stopped (screen left)"))
    }

    /**
     * Fully shuts down the BLE API and releases all resources.
     * Should be called when the ViewModel is destroyed.
     */
    fun shutdown() {
        scanDisposable?.dispose()
        capabilityDisposable?.dispose()
        hrDisposable?.dispose()
        ecgDisposable?.dispose()
        accDisposable?.dispose()
        api.shutDown()
    }
}
