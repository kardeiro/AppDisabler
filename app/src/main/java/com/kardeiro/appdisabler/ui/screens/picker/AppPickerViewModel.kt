package com.kardeiro.appdisabler.ui.screens.picker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kardeiro.appdisabler.domain.model.AppInfo
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class PickerTab { ALL, SYSTEM, USER }

data class AppPickerUiState(
    val apps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedTab: PickerTab = PickerTab.ALL,
    val selectedPackages: Set<String> = emptySet(),
    val alreadyAdded: Set<String> = emptySet()
)

class AppPickerViewModel : ViewModel() {

    private val appRepository = ServiceLocator.appRepository
    private val prefs = ServiceLocator.prefs

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _selectedTab = MutableStateFlow(PickerTab.ALL)
    private val _isLoading = MutableStateFlow(true)
    private val _selectedPackages = MutableStateFlow<Set<String>>(emptySet())
    private val _alreadyAdded = MutableStateFlow<Set<String>>(emptySet())

    private val _uiState = MutableStateFlow(AppPickerUiState())
    val uiState: StateFlow<AppPickerUiState> = _uiState.asStateFlow()

    init {
        _alreadyAdded.value = prefs.getStringSet("added_packages", emptySet()) ?: emptySet()

        viewModelScope.launch {
            combine(
                combine(_allApps, _searchQuery, _selectedTab, _isLoading) { apps, query, tab, loading ->
                    val filtered = apps.filter { app ->
                        val matchesSearch = app.label.contains(query, ignoreCase = true) ||
                            app.packageName.contains(query, ignoreCase = true)
                        val matchesTab = when (tab) {
                            PickerTab.ALL -> true
                            PickerTab.SYSTEM -> app.isSystemApp
                            PickerTab.USER -> !app.isSystemApp
                        }
                        matchesSearch && matchesTab
                    }
                    Pair(filtered, loading)
                },
                combine(_selectedPackages, _alreadyAdded) { selected, added ->
                    Pair(selected, added)
                }
            ) { filterResult, selectionResult ->
                AppPickerUiState(
                    apps = filterResult.first,
                    isLoading = filterResult.second,
                    searchQuery = _searchQuery.value,
                    selectedTab = _selectedTab.value,
                    selectedPackages = selectionResult.first,
                    alreadyAdded = selectionResult.second
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
        loadApps()
    }

    private fun loadApps() {
        viewModelScope.launch {
            _isLoading.value = true
            _allApps.value = appRepository.getInstalledApps()
            _isLoading.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTab(tab: PickerTab) {
        _selectedTab.value = tab
    }

    fun toggleSelection(packageName: String) {
        val current = _selectedPackages.value.toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        _selectedPackages.value = current
    }

    fun getSelectedPackages(): List<String> = _selectedPackages.value.toList()
}
