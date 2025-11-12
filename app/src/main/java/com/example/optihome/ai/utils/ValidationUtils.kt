package com.example.optihome.ai.utils

object ValidationUtils {

    /**
     * Validate email format
     */
    fun isValidEmail(email: String): Boolean {
        return Constants.EMAIL_REGEX.matches(email)
    }

    /**
     * Validate password strength
     */
    fun isValidPassword(password: String): Boolean {
        return Constants.PASSWORD_REGEX.matches(password)
    }

    /**
     * Validate IP address format
     */
    fun isValidIpAddress(ip: String): Boolean {
        val ipRegex = Regex("^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\$")
        return ipRegex.matches(ip)
    }

    /**
     * Validate MAC address format
     */
    fun isValidMacAddress(mac: String): Boolean {
        val macRegex = Regex("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})\$")
        return macRegex.matches(mac)
    }

    /**
     * Get password strength (0-100)
     */
    fun getPasswordStrength(password: String): Int {
        var strength = 0

        // Length
        strength += (password.length * 4).coerceAtMost(40)

        // Uppercase
        if (password.any { it.isUpperCase() }) strength += 15

        // Lowercase
        if (password.any { it.isLowerCase() }) strength += 15

        // Numbers
        if (password.any { it.isDigit() }) strength += 15

        // Special characters
        if (password.any { !it.isLetterOrDigit() }) strength += 15

        return strength.coerceIn(0, 100)
    }
}