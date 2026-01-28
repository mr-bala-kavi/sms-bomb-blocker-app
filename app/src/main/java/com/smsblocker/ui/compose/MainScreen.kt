package com.smsblocker.ui.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smsblocker.data.database.BlockedMessage
import com.smsblocker.ui.compose.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * MainScreen - Primary UI for SMS Bomb Blocker
 * 
 * Displays:
 * - Large blocking toggle with visual feedback
 * - Blocked message counter with statistics
 * - Navigation to whitelist and blocked log
 * - Privacy notice
 */
@Composable
fun MainScreen(
    isBlockingEnabled: Boolean,
    blockedCount: Int,
    blockedMessages: List<BlockedMessage>,
    onToggleBlocking: (Boolean) -> Unit,
    onNavigateToWhitelist: () -> Unit,
    onNavigateToBlockedLog: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header
        AppHeader()
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Main Blocking Toggle
        BlockingToggleCard(
            isEnabled = isBlockingEnabled,
            onToggle = onToggleBlocking
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Statistics Card
        StatisticsCard(
            blockedCount = blockedCount,
            recentBlocks = blockedMessages.take(3)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ActionButton(
                icon = Icons.Outlined.CheckCircle,
                label = "Whitelist",
                onClick = onNavigateToWhitelist,
                modifier = Modifier.weight(1f)
            )
            ActionButton(
                icon = Icons.Outlined.Block,
                label = "Blocked Log",
                onClick = onNavigateToBlockedLog,
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Privacy Notice
        PrivacyNotice()
    }
}

@Composable
private fun AppHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Shield Icon
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Primary, PrimaryLight)
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = Accent
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "SMS Bomb Blocker",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        
        Text(
            text = "Block spam from unknown numbers",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun BlockingToggleCard(
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isEnabled) Success.copy(alpha = 0.15f) else Error.copy(alpha = 0.15f),
        animationSpec = tween(300),
        label = "bgColor"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isEnabled) Success else Error,
        animationSpec = tween(300),
        label = "borderColor"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isEnabled) 1f else 0.95f,
        animationSpec = tween(300),
        label = "scale"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .border(2.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        color = if (isEnabled) Success.copy(alpha = 0.2f) else Error.copy(alpha = 0.2f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Filled.Security else Icons.Filled.SecurityUpdate,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = if (isEnabled) Success else Error
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = if (isEnabled) "Protection Active" else "Protection Disabled",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isEnabled) Success else Error
            )
            
            Text(
                text = if (isEnabled) 
                    "Unknown senders are being blocked" 
                else 
                    "All messages are allowed through",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Toggle Switch
            Switch(
                checked = isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Success,
                    checkedTrackColor = Success.copy(alpha = 0.5f),
                    uncheckedThumbColor = Error,
                    uncheckedTrackColor = Error.copy(alpha = 0.3f)
                ),
                modifier = Modifier.scale(1.5f)
            )
        }
    }
}

@Composable
private fun StatisticsCard(
    blockedCount: Int,
    recentBlocks: List<BlockedMessage>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Messages Blocked",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = blockedCount.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = Accent
                    )
                }
                
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Blocked.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = null,
                        tint = Blocked,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            
            if (recentBlocks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = CardBorder.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "Recent blocks",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                recentBlocks.forEach { blocked ->
                    RecentBlockItem(blocked)
                }
            }
        }
    }
}

@Composable
private fun RecentBlockItem(blocked: BlockedMessage) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Phone,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = TextMuted
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = blocked.senderNumber,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Text(
            text = dateFormat.format(Date(blocked.timestamp)),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
    }
}

@Composable
private fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp),
                tint = Accent
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun PrivacyNotice() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Primary.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = Accent
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "100% Offline • No data uploaded • Privacy first",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
