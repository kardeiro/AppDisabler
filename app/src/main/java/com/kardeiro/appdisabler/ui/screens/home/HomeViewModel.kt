package com.kardeiro.appdisabler.ui.screens.home

import androidx.lifecycle.ViewModel
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel : ViewModel() {

    private val shizukuManager = ServiceLocator.shizukuManager

    val isShizukuAvailable: StateFlow<Boolean> = shizukuManager.isAvailable
    val isPermissionGranted: StateFlow<Boolean> = shizukuManager.isPermissionGranted

    fun requestPermission() {
        shizukuManager.requestPermission()
    }

    fun refreshShizukuStatus() {
        shizukuManager.checkPermission()
    }
}
