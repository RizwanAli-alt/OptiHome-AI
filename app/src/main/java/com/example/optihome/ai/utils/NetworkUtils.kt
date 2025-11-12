package com.example.optihome.ai.utils

object NetworkUtils {

    /**
     * Check if device is connected to WiFi
     */
    fun isWifiConnected(context: android.content.Context): Boolean {
        val connectivityManager = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE)
                as android.net.ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)
    }

    /**
     * Get local IP address
     */
    fun getLocalIpAddress(): String? {
        try {
            val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is java.net.Inet4Address) {
                        return address.hostAddress
                    }
                }
            }
        } catch (e: Exception) {
            timber.log.Timber.e(e, "Failed to get local IP")
        }
        return null
    }
}


/**
 * Format float to string with specified decimal places
 */
fun Float.formatDecimal(places: Int = 2): String {
    return "%.${places}f".format(this)
}

/**
 * Convert watts to kilowatts
 */
fun Float.toKilowatts(): Float {
    return this / 1000f
}

/**
 * Calculate energy cost
 */
fun Float.calculateCost(ratePerKwh: Float): Float {
    return this.toKilowatts() * ratePerKwh
}