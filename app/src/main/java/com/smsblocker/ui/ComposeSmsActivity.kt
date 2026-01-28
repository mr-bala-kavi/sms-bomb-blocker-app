package com.smsblocker.ui

import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.smsblocker.ui.compose.theme.*

/**
 * ComposeSmsActivity - Required for Default SMS App
 * 
 * This activity handles the SMS compose intent (smsto:, sms:) that allows
 * other apps to send SMS through this app.
 * 
 * Required by Android to be set as the default SMS app.
 * 
 * For SMS Bomb Blocker, this is a minimal implementation since the app's
 * primary purpose is blocking, not composing messages.
 */
class ComposeSmsActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Extract phone number from intent data (smsto:number or sms:number)
        val phoneNumber = intent?.data?.schemeSpecificPart ?: ""
        val messageBody = intent?.getStringExtra("sms_body") ?: ""
        
        setContent {
            SmsBombBlockerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    ComposeSmsScreen(
                        initialPhoneNumber = phoneNumber,
                        initialMessage = messageBody,
                        onSend = { number, message ->
                            sendSms(number, message)
                        },
                        onCancel = { finish() }
                    )
                }
            }
        }
    }
    
    /**
     * Send SMS using SmsManager
     */
    private fun sendSms(phoneNumber: String, message: String) {
        try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(
                phoneNumber,
                null,
                message,
                null,
                null
            )
            Toast.makeText(this, "Message sent", Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to send message: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeSmsScreen(
    initialPhoneNumber: String,
    initialMessage: String,
    onSend: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var phoneNumber by remember { mutableStateOf(initialPhoneNumber) }
    var message by remember { mutableStateOf(initialMessage) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Compose Message",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Cancel",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { 
                            if (phoneNumber.isNotBlank() && message.isNotBlank()) {
                                onSend(phoneNumber, message)
                            }
                        },
                        enabled = phoneNumber.isNotBlank() && message.isNotBlank()
                    ) {
                        Icon(
                            Icons.Filled.Send,
                            contentDescription = "Send",
                            tint = if (phoneNumber.isNotBlank() && message.isNotBlank()) Accent else TextMuted
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryDark
                )
            )
        },
        containerColor = Background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Phone Number Field
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("To", color = TextSecondary) },
                placeholder = { Text("Enter phone number", color = TextMuted) },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Filled.Phone, contentDescription = null, tint = TextSecondary)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Message Field
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Message", color = TextSecondary) },
                placeholder = { Text("Type your message", color = TextMuted) },
                minLines = 4,
                maxLines = 8,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (phoneNumber.isNotBlank() && message.isNotBlank()) {
                            onSend(phoneNumber, message)
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Primary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = Accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "SMS Bomb Blocker is primarily designed for blocking spam. Use your regular SMS app for conversations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Send Button
            Button(
                onClick = {
                    if (phoneNumber.isNotBlank() && message.isNotBlank()) {
                        onSend(phoneNumber, message)
                    }
                },
                enabled = phoneNumber.isNotBlank() && message.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor = PrimaryDark,
                    disabledContainerColor = SurfaceLight,
                    disabledContentColor = TextMuted
                )
            ) {
                Icon(Icons.Filled.Send, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Message", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
