package com.smsblocker

import android.app.Application
import com.smsblocker.data.database.AppDatabase

/**
 * SMS Bomb Blocker Application Class
 * 
 * Initializes the Room database singleton for the entire application.
 * This ensures the database is created lazily and shared across all components.
 */
class SmsBombBlockerApp : Application() {
    
    // Lazy initialization of Room database
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
    
    companion object {
        private lateinit var instance: SmsBombBlockerApp
        
        fun getInstance(): SmsBombBlockerApp = instance
    }
}
