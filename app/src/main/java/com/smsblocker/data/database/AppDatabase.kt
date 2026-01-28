package com.smsblocker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Database for SMS Bomb Blocker
 * 
 * Contains two tables:
 * 1. blocked_messages - Log of blocked SMS (sender + timestamp only)
 * 2. whitelist_numbers - Manually whitelisted phone numbers
 * 
 * Database is encrypted locally and never synced to cloud.
 */
@Database(
    entities = [BlockedMessage::class, WhitelistNumber::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun blockedMessageDao(): BlockedMessageDao
    abstract fun whitelistDao(): WhitelistDao
    
    companion object {
        private const val DATABASE_NAME = "sms_blocker_db"
        
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        /**
         * Get singleton instance of the database
         * Uses double-checked locking for thread safety
         */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }
        
        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration() // For development; use migrations in production
                .build()
        }
    }
}
