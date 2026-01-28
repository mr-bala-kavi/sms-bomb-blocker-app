package com.smsblocker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for BlockedMessage entity
 * 
 * Provides methods to:
 * - Insert new blocked message records
 * - Query blocked messages for display
 * - Get count for statistics
 * - Clear history
 */
@Dao
interface BlockedMessageDao {
    
    /**
     * Insert a new blocked message record
     * Called when an SMS from unknown sender is blocked
     */
    @Insert
    suspend fun insert(blockedMessage: BlockedMessage)
    
    /**
     * Get all blocked messages ordered by most recent first
     * Used to display the blocked message log in the UI
     */
    @Query("SELECT * FROM blocked_messages ORDER BY timestamp DESC")
    fun getAllBlockedMessages(): Flow<List<BlockedMessage>>
    
    /**
     * Get count of blocked messages
     * Displayed as a statistic in the main UI
     */
    @Query("SELECT COUNT(*) FROM blocked_messages")
    fun getBlockedCount(): Flow<Int>
    
    /**
     * Get count for a specific number
     * Useful to see how many times a particular spammer has tried
     */
    @Query("SELECT COUNT(*) FROM blocked_messages WHERE senderNumber = :number")
    suspend fun getCountForNumber(number: String): Int
    
    /**
     * Clear all blocked message history
     * User privacy action to remove all logs
     */
    @Query("DELETE FROM blocked_messages")
    suspend fun clearAll()
    
    /**
     * Delete old records (older than specified timestamp)
     * Could be used for automatic cleanup
     */
    @Query("DELETE FROM blocked_messages WHERE timestamp < :olderThan")
    suspend fun deleteOlderThan(olderThan: Long)
}
