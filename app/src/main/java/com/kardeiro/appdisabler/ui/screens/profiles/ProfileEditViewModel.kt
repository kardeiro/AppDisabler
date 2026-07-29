package com.kardeiro.appdisabler.ui.screens.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kardeiro.appdisabler.domain.model.AppInfo
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileEditUiState(
    val profileName: String = "",
    val allApps: List<AppInfo> = emptyList(),
    val selectedPackages: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

class ProfileEditViewModel(private val profileId: Long) : ViewModel() {

    private val appRepository = ServiceLocator.appRepository
    private val profileRepository = ServiceLocator.profileRepository

    private val _uiState = MutableStateFlow(ProfileEditUiState())
    val uiState: StateFlow<ProfileEditUiState> = _uiState.asStateFlow()

    val isNewProfile: Boolean get() = profileId == -1L

    init {
        viewModelScope.launch {
            try {
                val apps = appRepository.getInstalledApps()
                _uiState.value = _uiState.value.copy(allApps = apps, isLoading = false)

                if (!isNewProfile) {
                    try {
                        val profile = profileRepository.getProfileById(profileId)
                        if (profile != null) {
                            _uiState.value = _uiState.value.copy(
                                profileName = profile.name,
                                selectedPackages = profile.packageNames.toSet()
                            )
                        }
                    } catch (e: Exception) {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun setName(name: String) {
        _uiState.value = _uiState.value.copy(profileName = name)
    }

    fun togglePackage(packageName: String) {
        val current = _uiState.value.selectedPackages.toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        _uiState.value = _uiState.value.copy(selectedPackages = current)
    }

    fun save() {
        val state = _uiState.value
        if (state.profileName.isBlank() || state.profileName.trim().length > 50) return
        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true)
            if (isNewProfile) {
                profileRepository.saveProfile(state.profileName, state.selectedPackages.toList())
            } else {
                profileRepository.updateProfile(profileId, state.profileName, state.selectedPackages.toList())
            }
            _uiState.value = _uiState.value.copy(isSaving = false, saved = true)
        }
    }
}
