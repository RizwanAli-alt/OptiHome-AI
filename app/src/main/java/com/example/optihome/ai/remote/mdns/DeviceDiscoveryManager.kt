package com.example.optihome.ai.remote.mdns

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import com.example.optihome.ai.repository.DiscoveredDevice
import com.example.optihome.ai.utils.Constants
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class DeviceDiscoveryManager @Inject constructor(
    private val context: Context
) {

    private val nsdManager: NsdManager by lazy {
        context.getSystemService(Context.NSD_SERVICE) as NsdManager
    }

    private val discoveredDevices = mutableListOf<DiscoveredDevice>()

    suspend fun discoverDevices(): List<DiscoveredDevice> {
        discoveredDevices.clear()

        return suspendCancellableCoroutine { continuation ->
            val discoveryListener = object : NsdManager.DiscoveryListener {

                override fun onDiscoveryStarted(serviceType: String) {
                    Timber.d("Service discovery started: $serviceType")
                }

                override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                    Timber.d("Service found: ${serviceInfo.serviceName}")

                    // Resolve service to get IP and port
                    nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                        override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                            Timber.e("Resolve failed: $errorCode")
                        }

                        override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                            val device = DiscoveredDevice(
                                name = serviceInfo.serviceName,
                                ipAddress = serviceInfo.host?.hostAddress ?: "",
                                macAddress = extractMacAddress(serviceInfo),
                                deviceType = extractDeviceType(serviceInfo)
                            )

                            if (!discoveredDevices.any { it.macAddress == device.macAddress }) {
                                discoveredDevices.add(device)
                                Timber.d("Device discovered: ${device.name} - ${device.ipAddress}")
                            }
                        }
                    })
                }

                override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                    Timber.d("Service lost: ${serviceInfo.serviceName}")
                }

                override fun onDiscoveryStopped(serviceType: String) {
                    Timber.d("Discovery stopped: $serviceType")
                    if (continuation.isActive) {
                        continuation.resume(discoveredDevices.toList())
                    }
                }

                override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                    Timber.e("Start discovery failed: $errorCode")
                    nsdManager.stopServiceDiscovery(this)
                    if (continuation.isActive) {
                        continuation.resume(emptyList())
                    }
                }

                override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                    Timber.e("Stop discovery failed: $errorCode")
                    if (continuation.isActive) {
                        continuation.resume(discoveredDevices.toList())
                    }
                }
            }

            // Start discovery
            nsdManager.discoverServices(
                Constants.MDNS_SERVICE_TYPE,
                NsdManager.PROTOCOL_DNS_SD,
                discoveryListener
            )

            // Schedule stop after timeout
            continuation.invokeOnCancellation {
                try {
                    nsdManager.stopServiceDiscovery(discoveryListener)
                } catch (e: Exception) {
                    Timber.e(e, "Failed to stop discovery")
                }
            }

            // Auto-stop after timeout
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    nsdManager.stopServiceDiscovery(discoveryListener)
                } catch (e: Exception) {
                    Timber.e(e, "Failed to stop discovery after timeout")
                }
            }, Constants.DISCOVERY_TIMEOUT_SECONDS * 1000L)
        }
    }

    /**
     * Extract MAC address from service info
     */
    private fun extractMacAddress(serviceInfo: NsdServiceInfo): String {
        return try {
            val attributes = serviceInfo.attributes
            attributes["mac"]?.let { String(it) } ?: ""
        } catch (e: Exception) {
            Timber.e(e, "Failed to extract MAC address")
            ""
        }
    }

    /**
     * Extract device type from service info
     */
    private fun extractDeviceType(serviceInfo: NsdServiceInfo): String {
        return try {
            val attributes = serviceInfo.attributes
            attributes["type"]?.let { String(it) } ?: "UNKNOWN"
        } catch (e: Exception) {
            Timber.e(e, "Failed to extract device type")
            "UNKNOWN"
        }
    }

    /**
     * Manual device addition by IP address
     */
    fun addManualDevice(ipAddress: String, deviceName: String): DiscoveredDevice {
        return DiscoveredDevice(
            name = deviceName,
            ipAddress = ipAddress,
            macAddress = "", // Will be retrieved after connection
            deviceType = "MANUAL"
        )
    }
}