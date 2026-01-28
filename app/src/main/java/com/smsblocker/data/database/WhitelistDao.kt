package com.smsblocker.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for WhitelistNumber entity
 * 
 * Provides methods to manage the whitelist of allowed phone numbers.
 */
@Dao
interface WhitelistDao {
    
    /**
     * Add a number to the whitelist
     * Uses REPLACE strategy to update existing entries
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(whitelistNumber: WhitelistNumber)
    
    /**
     * Remove a number from the whitelist
     */
    @Delete
    suspend fun delete(whitelistNumber: WhitelistNumber)
    
    /**
     * Remove a number by phone number string
     */
    @Query("DELETE FROM whitelist_numbers WHERE phoneNumber = :phoneNumber")
    suspend fun deleteByNumber(phoneNumber: String)
    
    /**
     * Check if a number is whitelisted
     * Used during SMS blocking decision
     */
    @Query("SELECT EXISTS(SELECT 1 FROM whitelist_numbers WHERE phoneNumber = :phoneNumber)")
    suspend fun isWhitelisted(phoneNumber: String): Boolean
    
    /**
     * Get all whitelisted numbers
     * Used to display the whitelist in the UI
     */
    @Query("SELECT * FROM whitelist_numbers ORDER BY addedAt DESC")
    fun getAllWhitelistedNumbers(): Flow<List<WhitelistNumber>>
    
    /**
     * Get count of whitelisted numbers
     */
    @Query("SELECT COUNT(*) FROM whitelist_numbers")
    fun getWhitelistCount(): Flow<Int>
    
    /**
     * Clear entire whitelist
     */
    @Query("DELETE FROM whitelist_numbers")
    suspend fun clearAll()
}
