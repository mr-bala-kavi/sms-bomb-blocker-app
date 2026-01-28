package com.smsblocker.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log

/**
 * HeadlessSmsSendService - Required for Default SMS App
 * 
 * This service is required by Android for an app to be set as the default
 * SMS application. It handles the "respond via message" feature that allows
 * rejecting incoming calls with a text message.
 * 
 * Since SMS Bomb Blocker is primarily a blocking app and not a full SMS client,
 * this is a minimal implementation that satisfies the Android requirement.
 * 
 * The service responds to RESPOND_VIA_MESSAGE intents from the system.
 */
class HeadlessSmsSendService : Service() {
    
    companion object {
        private const val TAG = "HeadlessSmsSendService"
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        // This service doesn't support binding
        return null
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "HeadlessSmsSendService started")
        
        // This would handle "respond via message" from the dialer
        // For SMS Bomb Blocker, we provide a minimal implementation
        
        intent?.let {
            val uri = it.data
            val message = it.getStringExtra(Intent.EXTRA_TEXT)
            Log.d(TAG, "Request to send message to: $uri, message: $message")
            
            // A full implementation would use SmsManager to send the message
            // For this blocking-focused app, we just acknowledge the request
        }
        
        // Stop the service after handling
        stopSelf(startId)
        
        return START_NOT_STICKY
    }
}
