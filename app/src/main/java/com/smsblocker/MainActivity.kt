package com.smsblocker

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Telephony
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smsblocker.ui.compose.BlockedLogScreen
import com.smsblocker.ui.compose.MainScreen
import com.smsblocker.ui.compose.WhitelistScreen
import com.smsblocker.ui.compose.theme.Background
import com.smsblocker.ui.compose.theme.SmsBombBlockerTheme
import com.smsblocker.viewmodel.MainViewModel

/**
 * MainActivity - Entry point for SMS Bomb Blocker
 * 
 * Handles:
 * - Permission requests (SMS, Contacts)
 * - Default SMS app setup
 * - Navigation between screens
 * 
 * IMPORTANT: This app must be set as the default SMS app to block messages.
 */
class MainActivity : ComponentActivity() {
    
    // Permission request launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            checkAndRequestDefaultSmsApp()
        }
    }
    
    // Default SMS app request launcher
    private val defaultSmsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Check if we're now the default SMS app
        val isDefault = Telephony.Sms.getDefaultSmsPackage(this) == packageName
        if (isDefault) {
            // Successfully set as default SMS app
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check and request permissions
        checkAndRequestPermissions()
        
        setContent {
            SmsBombBlockerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    SmsBombBlockerAppContent()
                }
            }
        }
    }
    
    /**
     * Check if required permissions are granted and request if not
     */
    private fun checkAndRequestPermissions() {
        val requiredPermissions = arrayOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_CONTACTS
        )
        
        val permissionsToRequest = requiredPermissions.filter { permission ->
            ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()
        
        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest)
        } else {
            checkAndRequestDefaultSmsApp()
        }
    }
    
    /**
     * Check if app is the default SMS app and request if not
     * 
     * Android requires an app to be the default SMS handler to intercept
     * and block SMS messages effectively.
     */
    private fun checkAndRequestDefaultSmsApp() {
        val currentDefault = Telephony.Sms.getDefaultSmsPackage(this)
        
        if (currentDefault != packageName) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Use RoleManager for Android 10+
                val roleManager = getSystemService(RoleManager::class.java)
                if (roleManager.isRoleAvailable(RoleManager.ROLE_SMS) &&
                    !roleManager.isRoleHeld(RoleManager.ROLE_SMS)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS)
                    defaultSmsLauncher.launch(intent)
                }
            } else {
                // Use intent for older Android versions
                val intent = Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT)
                intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, packageName)
                defaultSmsLauncher.launch(intent)
            }
        }
    }
}

/**
 * Main Composable App with Navigation
 */
@Composable
fun SmsBombBlockerAppContent() {
    val viewModel: MainViewModel = viewModel()
    
    // Collect state from ViewModel
    val isBlockingEnabled by viewModel.isBlockingEnabled.collectAsState()
    val blockedCount by viewModel.blockedCount.collectAsState()
    val blockedMessages by viewModel.blockedMessages.collectAsState()
    val whitelistedNumbers by viewModel.whitelistedNumbers.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()
    
    // Navigation between screens
    when (currentScreen) {
        MainViewModel.Screen.Main -> {
            MainScreen(
                isBlockingEnabled = isBlockingEnabled,
                blockedCount = blockedCount,
                blockedMessages = blockedMessages,
                onToggleBlocking = { viewModel.toggleBlocking(it) },
                onNavigateToWhitelist = { viewModel.navigateTo(MainViewModel.Screen.Whitelist) },
                onNavigateToBlockedLog = { viewModel.navigateTo(MainViewModel.Screen.BlockedLog) },
                onClearHistory = { viewModel.clearBlockedHistory() }
            )
        }
        
        MainViewModel.Screen.Whitelist -> {
            WhitelistScreen(
                whitelistedNumbers = whitelistedNumbers,
                onAddNumber = { number, label -> viewModel.addToWhitelist(number, label) },
                onRemoveNumber = { viewModel.removeFromWhitelist(it) },
                onNavigateBack = { viewModel.navigateTo(MainViewModel.Screen.Main) }
            )
        }
        
        MainViewModel.Screen.BlockedLog -> {
            BlockedLogScreen(
                blockedMessages = blockedMessages,
                onAddToWhitelist = { viewModel.addToWhitelist(it) },
                onClearHistory = { viewModel.clearBlockedHistory() },
                onNavigateBack = { viewModel.navigateTo(MainViewModel.Screen.Main) }
            )
        }
    }
}
