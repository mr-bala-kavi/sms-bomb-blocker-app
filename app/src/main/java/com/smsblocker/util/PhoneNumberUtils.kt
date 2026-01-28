package com.smsblocker.util

/**
 * Phone Number Utility Functions
 * 
 * Normalizes phone numbers for consistent comparison.
 * Handles various formats:
 * - International: +91 98765 43210
 * - Local: 098765 43210
 * - With dashes: 987-654-3210
 * - With spaces: 987 654 3210
 */
object PhoneNumberUtils {
    
    // Common country codes to strip
    private val COUNTRY_CODES = listOf(
        "+91", "91",   // India
        "+1", "1",     // USA/Canada
        "+44", "44",   // UK
        "+86", "86",   // China
        "+81", "81",   // Japan
        "+49", "49",   // Germany
        "+33", "33",   // France
        "+61", "61",   // Australia
        "+7", "7",     // Russia
        "+55", "55",   // Brazil
    )
    
    /**
     * Normalize a phone number by removing:
     * - Country codes
     * - Spaces
     * - Dashes
     * - Parentheses
     * - Plus signs
     * 
     * @param phoneNumber The raw phone number string
     * @return Normalized number containing only digits
     */
    fun normalize(phoneNumber: String): String {
        // Remove all non-digit characters
        var normalized = phoneNumber.replace(Regex("[^0-9]"), "")
        
        // Remove leading country codes
        for (code in COUNTRY_CODES) {
            val cleanCode = code.replace("+", "")
            if (normalized.startsWith(cleanCode) && normalized.length > cleanCode.length + 9) {
                normalized = normalized.removePrefix(cleanCode)
                break
            }
        }
        
        // Remove leading zero if present (common in local formats)
        if (normalized.startsWith("0") && normalized.length > 10) {
            normalized = normalized.removePrefix("0")
        }
        
        return normalized
    }
    
    /**
     * Check if two phone numbers match after normalization
     * 
     * @param number1 First phone number
     * @param number2 Second phone number
     * @return true if numbers match
     */
    fun areEqual(number1: String, number2: String): Boolean {
        return normalize(number1) == normalize(number2)
    }
    
    /**
     * Get last N digits of a phone number
     * Useful for matching when country code handling is uncertain
     * 
     * @param phoneNumber The phone number
     * @param digits Number of digits from the end (default 10)
     * @return Last N digits
     */
    fun getLastDigits(phoneNumber: String, digits: Int = 10): String {
        val normalized = normalize(phoneNumber)
        return if (normalized.length >= digits) {
            normalized.takeLast(digits)
        } else {
            normalized
        }
    }
    
    /**
     * Check if a string looks like a valid phone number
     * 
     * @param input The string to check
     * @return true if it appears to be a phone number
     */
    fun isValidPhoneNumber(input: String): Boolean {
        val digitsOnly = input.replace(Regex("[^0-9]"), "")
        return digitsOnly.length in 7..15
    }
}
