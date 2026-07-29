package com.kardeiro.appdisabler.ui.screens.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kardeiro.appdisabler.domain.model.Profile
import com.kardeiro.appdisabler.shizuku.CommandResult
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileListUiState(
    val profiles: List<Profile> = emptyList(),
    val isLoading: Boolean = true,
    val isApplying: Boolean = false,
    val applyProgress: Float = 0f,
    val applyResults: List<CommandResult> = emptyList(),
    val applyingProfileName: String? = null
)

class ProfileListViewModel : ViewModel() {

    private val profileRepository = ServiceLocator.profileRepository
    private val packageCommand = ServiceLocator.packageCommand

    private val _uiState = MutableStateFlow(ProfileListUiState())
    val uiState: StateFlow<ProfileListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            profileRepository.getAllProfiles().collect { profiles ->
                _uiState.value = _uiState.value.copy(profiles = profiles, isLoading = false)
            }
        }
    }

    fun deleteProfile(id: Long) {
        viewModelScope.launch {
            profileRepository.deleteProfile(id)
        }
    }

    fun applyProfile(profile: Profile, enable: Boolean) {
        if (_uiState.value.isApplying) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isApplying = true,
                applyProgress = 0f,
                applyResults = emptyList(),
                applyingProfileName = profile.name
            )
            val results = mutableListOf<CommandResult>()
            val total = profile.packageNames.size
            profile.packageNames.forEachIndexed { index, pkg ->
                val result = if (enable) {
                    packageCommand.enablePackage(pkg)
                } else {
                    packageCommand.disablePackage(pkg)
                }
                results.add(result)
                _uiState.value = _uiState.value.copy(
                    applyProgress = (index + 1).toFloat() / total,
                    applyResults = results.toList()
                )
            }
            _uiState.value = _uiState.value.copy(
                isApplying = false,
                applyingProfileName = null
            )
        }
    }
}
