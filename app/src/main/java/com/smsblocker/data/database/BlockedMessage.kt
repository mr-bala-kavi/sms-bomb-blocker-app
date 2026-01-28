package com.smsblocker.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * BlockedMessage Entity
 * 
 * Stores metadata about blocked SMS messages.
 * PRIVACY: Only stores sender number and timestamp - NEVER the message content.
 * 
 * This is used to:
 * 1. Show the blocked message count in the UI
 * 2. Allow users to see which numbers have been blocked
 * 3. Enable adding blocked numbers to the whitelist if needed
 */
@Entity(tableName = "blocked_messages")
data class BlockedMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // Sender phone number (normalized format)
    val senderNumber: String,
    
    // Timestamp when the message was blocked
    val timestamp: Long = System.currentTimeMillis()
    
    // Note: We intentionally DO NOT store the message content for privacy
)
