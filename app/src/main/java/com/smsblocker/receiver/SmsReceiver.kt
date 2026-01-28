package com.smsblocker.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.smsblocker.data.repository.BlockerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * SmsReceiver - Core SMS Blocking Component
 * 
 * This BroadcastReceiver intercepts incoming SMS messages BEFORE they reach
 * the default SMS app. It checks if the sender is in the user's contacts
 * and blocks the message if the sender is unknown.
 * 
 * KEY POINTS:
 * 1. Registered with highest priority (999) in AndroidManifest.xml
 * 2. Calls abortBroadcast() to prevent blocked messages from reaching inbox
 * 3. Only logs sender number and timestamp - NEVER the message content
 * 4. Works completely offline
 * 
 * BLOCKING LOGIC:
 * - If blocking is disabled → Allow message
 * - If sender is in contacts → Allow message
 * - If sender is whitelisted → Allow message
 * - Otherwise → Block message
 */
class SmsReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "SmsReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        // Only handle SMS_RECEIVED and SMS_DELIVER intents
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION &&
            intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) {
            return
        }
        
        Log.d(TAG, "SMS received, checking if should block...")
        
        // Extract SMS messages from the intent
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        
        if (messages.isNullOrEmpty()) {
            Log.w(TAG, "No messages found in intent")
            return
        }
        
        // Get the sender's phone number from the first message PDU
        val senderNumber = messages[0].originatingAddress
        
        if (senderNumber.isNullOrBlank()) {
            Log.w(TAG, "No sender number found, allowing message")
            return
        }
        
        Log.d(TAG, "SMS from: $senderNumber")
        
        // Create repository to check blocking logic
        val repository = BlockerRepository(context)
        
        // Use the pending result to allow async processing
        val pendingResult = goAsync()
        
        // Check if message should be blocked (async)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val shouldBlock = repository.shouldBlockMessage(senderNumber)
                
                if (shouldBlock) {
                    Log.i(TAG, "BLOCKING SMS from unknown sender: $senderNumber")
                    
                    // Log the blocked message (only sender + timestamp, NOT content)
                    repository.logBlockedMessage(senderNumber)
                    
                    // ABORT the broadcast to prevent the SMS from reaching the inbox
                    // This is the key action that blocks the message
                    abortBroadcast()
                } else {
                    Log.d(TAG, "ALLOWING SMS from: $senderNumber (in contacts or whitelisted)")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error checking if should block: ${e.message}")
                // On error, allow the message (safer default)
            } finally {
                // Always finish the pending result
                pendingResult.finish()
            }
        }
    }
}
