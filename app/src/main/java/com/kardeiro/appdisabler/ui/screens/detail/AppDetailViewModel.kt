package com.kardeiro.appdisabler.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kardeiro.appdisabler.domain.model.AppInfo
import com.kardeiro.appdisabler.shizuku.CommandResult
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AppDetailUiState(
    val appInfo: AppInfo? = null,
    val isLoading: Boolean = true,
    val isProcessing: Boolean = false,
    val resultMessage: String? = null
)

class AppDetailViewModel(private val packageName: String) : ViewModel() {

    private val appRepository = ServiceLocator.appRepository
    private val packageCommand = ServiceLocator.packageCommand

    private val _uiState = MutableStateFlow(AppDetailUiState())
    val uiState: StateFlow<AppDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadApp()
    }

    fun loadApp() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val info = appRepository.getAppInfo(packageName)
                _uiState.value = _uiState.value.copy(appInfo = info, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun toggleState() {
        viewModelScope.launch {
            val currentInfo = _uiState.value.appInfo ?: return@launch
            _uiState.value = _uiState.value.copy(isProcessing = true, resultMessage = null)
            val result: CommandResult = if (currentInfo.isEnabled) {
                packageCommand.disablePackage(packageName)
            } else {
                packageCommand.enablePackage(packageName)
            }
            _uiState.value = _uiState.value.copy(
                isProcessing = false,
                resultMessage = result.message
            )
            if (result.success) {
                loadApp()
            }
        }
    }
}
