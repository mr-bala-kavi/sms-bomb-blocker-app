package com.smsblocker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * MmsReceiver - Required for Default SMS App
 * 
 * This receiver is required by Android for an app to be set as the default
 * SMS application. It handles incoming MMS messages.
 * 
 * For this SMS Bomb Blocker app, we implement basic MMS handling.
 * The same blocking logic could be applied to MMS if needed.
 * 
 * Note: MMS blocking is more complex due to the multi-part nature of MMS
 * and the WAP push delivery mechanism. For simplicity, this implementation
 * focuses primarily on SMS blocking.
 */
class MmsReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "MmsReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "MMS received: ${intent.action}")
        
        // For now, allow all MMS messages
        // MMS blocking could be implemented similarly to SMS if needed
        // but MMS sender extraction is more complex
        
        // The WAP_PUSH_DELIVER intent contains the MMS notification
        // The actual MMS content is downloaded separately
        
        // This is a minimal implementation required for default SMS app status
    }
}
