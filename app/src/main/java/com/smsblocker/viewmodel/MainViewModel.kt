package com.smsblocker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.smsblocker.data.database.BlockedMessage
import com.smsblocker.data.database.WhitelistNumber
import com.smsblocker.data.repository.BlockerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * MainViewModel - MVVM ViewModel for the SMS Bomb Blocker UI
 * 
 * Manages UI state for:
 * - Blocking toggle state
 * - Blocked message count and list
 * - Whitelist management
 * - Permission states
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = BlockerRepository(application)
    
    // ==================== Blocking State ====================
    
    /**
     * Flow of whether blocking is enabled
     */
    val isBlockingEnabled: StateFlow<Boolean> = repository.isBlockingEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )
    
    /**
     * Toggle blocking on/off
     */
    fun toggleBlocking(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBlockingEnabled(enabled)
        }
    }
    
    // ==================== Blocked Messages ====================
    
    /**
     * Flow of blocked message count
     */
    val blockedCount: StateFlow<Int> = repository.blockedCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    
    /**
     * Flow of blocked messages list
     */
    val blockedMessages: StateFlow<List<BlockedMessage>> = repository.blockedMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    /**
     * Clear blocked message history
     */
    fun clearBlockedHistory() {
        viewModelScope.launch {
            repository.clearBlockedHistory()
        }
    }
    
    // ==================== Whitelist ====================
    
    /**
     * Flow of whitelisted numbers
     */
    val whitelistedNumbers: StateFlow<List<WhitelistNumber>> = repository.whitelistedNumbers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    /**
     * Add a number to whitelist
     */
    fun addToWhitelist(phoneNumber: String, label: String? = null) {
        viewModelScope.launch {
            repository.addToWhitelist(phoneNumber, label)
        }
    }
    
    /**
     * Remove a number from whitelist
     */
    fun removeFromWhitelist(phoneNumber: String) {
        viewModelScope.launch {
            repository.removeFromWhitelist(phoneNumber)
        }
    }
    
    // ==================== UI State ====================
    
    /**
     * Current screen state
     */
    private val _currentScreen = MutableStateFlow(Screen.Main)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()
    
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }
    
    /**
     * Dialog state for adding to whitelist
     */
    private val _showAddWhitelistDialog = MutableStateFlow(false)
    val showAddWhitelistDialog: StateFlow<Boolean> = _showAddWhitelistDialog.asStateFlow()
    
    fun showAddWhitelistDialog() {
        _showAddWhitelistDialog.value = true
    }
    
    fun hideAddWhitelistDialog() {
        _showAddWhitelistDialog.value = false
    }
    
    /**
     * Available screens
     */
    enum class Screen {
        Main,
        Whitelist,
        BlockedLog
    }
}
