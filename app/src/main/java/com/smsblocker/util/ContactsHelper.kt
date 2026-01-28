package com.smsblocker.util

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract

/**
 * ContactsHelper
 * 
 * Queries Android's ContactsContract to check if a phone number exists
 * in the user's contact list.
 * 
 * This is the core of the blocking logic:
 * - If number IS in contacts → Allow the SMS
 * - If number is NOT in contacts → Block the SMS
 */
object ContactsHelper {
    
    /**
     * Check if a phone number exists in the user's contacts
     * 
     * Uses PhoneLookup which automatically handles phone number normalization
     * and matching various formats to stored contact numbers.
     * 
     * @param context Application context
     * @param phoneNumber The phone number to look up
     * @return true if the number exists in contacts, false otherwise
     */
    fun isNumberInContacts(context: Context, phoneNumber: String): Boolean {
        // Normalize the phone number first
        val normalizedNumber = PhoneNumberUtils.normalize(phoneNumber)
        
        if (normalizedNumber.isEmpty()) {
            return false
        }
        
        // Use PhoneLookup for efficient number matching
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber) // Use original for lookup (Android handles normalization)
        )
        
        val projection = arrayOf(ContactsContract.PhoneLookup._ID)
        
        return try {
            context.contentResolver.query(
                uri,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                cursor.count > 0
            } ?: false
        } catch (e: Exception) {
            // If query fails (e.g., no permission), default to allowing the message
            // This is a safer default than blocking legitimate messages
            android.util.Log.e("ContactsHelper", "Error checking contacts: ${e.message}")
            true
        }
    }
    
    /**
     * Get contact name for a phone number (if exists)
     * 
     * @param context Application context
     * @param phoneNumber The phone number to look up
     * @return Contact name if found, null otherwise
     */
    fun getContactName(context: Context, phoneNumber: String): String? {
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
        
        return try {
            context.contentResolver.query(
                uri,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ContactsHelper", "Error getting contact name: ${e.message}")
            null
        }
    }
    
    /**
     * Check if we have READ_CONTACTS permission
     * 
     * @param context Application context
     * @return true if permission is granted
     */
    fun hasContactsPermission(context: Context): Boolean {
        return context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
    }
}
