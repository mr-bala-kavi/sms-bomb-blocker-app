package com.smsblocker.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * WhitelistNumber Entity
 * 
 * Stores phone numbers that should be allowed even if not in contacts.
 * Users can manually add numbers to this whitelist from:
 * 1. The whitelist management screen
 * 2. The blocked messages log (to unblock specific senders)
 */
@Entity(tableName = "whitelist_numbers")
data class WhitelistNumber(
    @PrimaryKey
    val phoneNumber: String,  // Normalized phone number
    
    // Optional label for the number
    val label: String? = null,
    
    // When the number was added to whitelist
    val addedAt: Long = System.currentTimeMillis()
)
