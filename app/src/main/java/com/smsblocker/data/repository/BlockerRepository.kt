package com.smsblocker.data.repository

import android.content.Context
import com.smsblocker.data.database.AppDatabase
import com.smsblocker.data.database.BlockedMessage
import com.smsblocker.data.database.WhitelistNumber
import com.smsblocker.data.preferences.PreferencesManager
import com.smsblocker.util.ContactsHelper
import com.smsblocker.util.PhoneNumberUtils
import kotlinx.coroutines.flow.Flow

/**
 * BlockerRepository
 * 
 * Central repository for all SMS blocking data operations.
 * Following MVVM architecture, this is the single source of truth
 * for blocked messages, whitelist, and blocking settings.
 */
class BlockerRepository(context: Context) {
    
    private val database = AppDatabase.getInstance(context)
    private val blockedMessageDao = database.blockedMessageDao()
    private val whitelistDao = database.whitelistDao()
    val preferencesManager = PreferencesManager(context)
    private val appContext = context.applicationContext
    
    // ==================== Blocking Settings ====================
    
    /**
     * Flow of whether blocking is enabled
     */
    val isBlockingEnabled: Flow<Boolean> = preferencesManager.isBlockingEnabled
    
    /**
     * Toggle blocking on/off
     */
    suspend fun setBlockingEnabled(enabled: Boolean) {
        preferencesManager.setBlockingEnabled(enabled)
    }
    
    // ==================== Blocked Messages ====================
    
    /**
     * Flow of all blocked messages for display
     */
    val blockedMessages: Flow<List<BlockedMessage>> = blockedMessageDao.getAllBlockedMessages()
    
    /**
     * Flow of blocked message count
     */
    val blockedCount: Flow<Int> = blockedMessageDao.getBlockedCount()
    
    /**
     * Log a blocked message (called when SMS is blocked)
     * Only stores sender and timestamp - NOT the message content
     */
    suspend fun logBlockedMessage(senderNumber: String) {
        val normalizedNumber = PhoneNumberUtils.normalize(senderNumber)
        blockedMessageDao.insert(
            BlockedMessage(senderNumber = normalizedNumber)
        )
    }
    
    /**
     * Clear all blocked message history
     */
    suspend fun clearBlockedHistory() {
        blockedMessageDao.clearAll()
    }
    
    // ==================== Whitelist ====================
    
    /**
     * Flow of all whitelisted numbers
     */
    val whitelistedNumbers: Flow<List<WhitelistNumber>> = whitelistDao.getAllWhitelistedNumbers()
    
    /**
     * Flow of whitelist count
     */
    val whitelistCount: Flow<Int> = whitelistDao.getWhitelistCount()
    
    /**
     * Add a number to the whitelist
     */
    suspend fun addToWhitelist(phoneNumber: String, label: String? = null) {
        val normalizedNumber = PhoneNumberUtils.normalize(phoneNumber)
        whitelistDao.insert(
            WhitelistNumber(phoneNumber = normalizedNumber, label = label)
        )
    }
    
    /**
     * Remove a number from the whitelist
     */
    suspend fun removeFromWhitelist(phoneNumber: String) {
        val normalizedNumber = PhoneNumberUtils.normalize(phoneNumber)
        whitelistDao.deleteByNumber(normalizedNumber)
    }
    
    /**
     * Check if a number is whitelisted
     */
    suspend fun isWhitelisted(phoneNumber: String): Boolean {
        val normalizedNumber = PhoneNumberUtils.normalize(phoneNumber)
        return whitelistDao.isWhitelisted(normalizedNumber)
    }
    
    /**
     * Clear entire whitelist
     */
    suspend fun clearWhitelist() {
        whitelistDao.clearAll()
    }
    
    // ==================== Blocking Decision ====================
    
    /**
     * Determine if an SMS should be blocked
     * 
     * Logic:
     * 1. If blocking is disabled → ALLOW
     * 2. If number is in contacts → ALLOW
     * 3. If number is whitelisted → ALLOW
     * 4. Otherwise → BLOCK
     * 
     * @param senderNumber The phone number of the SMS sender
     * @return true if the message should be BLOCKED
     */
    suspend fun shouldBlockMessage(senderNumber: String): Boolean {
        // Check if blocking is enabled
        if (!preferencesManager.isBlockingEnabledSync()) {
            return false
        }
        
        // Check if number is in contacts
        if (ContactsHelper.isNumberInContacts(appContext, senderNumber)) {
            return false
        }
        
        // Check if number is whitelisted
        if (isWhitelisted(senderNumber)) {
            return false
        }
        
        // Not in contacts and not whitelisted → BLOCK
        return true
    }
}
