package com.nuwa.mesh.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nuwa.mesh.core.network.MeshRepository
import com.nuwa.mesh.core.network.NetworkService
import com.nuwa.mesh.data.IdentityDataStore
import com.nuwa.mesh.data.NetworkMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val identityStore = IdentityDataStore(application)
    
    // واجهة المستخدم تراقب هذا المستودع
    val messages = MeshRepository.messages
    
    val networkMode: StateFlow<NetworkMode> = identityStore.networkModeFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NetworkMode.LIMITED)

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        // نرسل عبر NetworkService لأنها تقوم بتحديث MeshRepository داخلياً
        NetworkService.getInstance().sendMessage(text)
    }

    fun triggerSos() {
        sendMessage("🆘 EMERGENCY SOS: I need help!")
    }

    fun toggleNetworkMode() {
        viewModelScope.launch {
            val currentMode = networkMode.value
            val newMode = if (currentMode == NetworkMode.FULL) NetworkMode.LIMITED else NetworkMode.FULL
            identityStore.setNetworkMode(newMode)
        }
    }
}
