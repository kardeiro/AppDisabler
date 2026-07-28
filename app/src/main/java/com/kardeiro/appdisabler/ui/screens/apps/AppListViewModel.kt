package com.kardeiro.appdisabler.ui.screens.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kardeiro.appdisabler.domain.model.AppInfo
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class AppTypeFilter { ALL, SYSTEM, USER }
enum class StatusFilter { ALL, ENABLED, DISABLED }

data class AppListUiState(
    val apps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val typeFilter: AppTypeFilter = AppTypeFilter.ALL,
    val statusFilter: StatusFilter = StatusFilter.ALL
)

class AppListViewModel : ViewModel() {

    private val appRepository = ServiceLocator.appRepository

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _typeFilter = MutableStateFlow(AppTypeFilter.ALL)
    private val _statusFilter = MutableStateFlow(StatusFilter.ALL)
    private val _isLoading = MutableStateFlow(true)

    private val _uiState = MutableStateFlow(AppListUiState())
    val uiState: StateFlow<AppListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_allApps, _searchQuery, _typeFilter, _statusFilter) { apps, query, type, status ->
                apps.filter { app ->
                    val matchesSearch = app.label.contains(query, ignoreCase = true) ||
                        app.packageName.contains(query, ignoreCase = true)
                    val matchesType = when (type) {
                        AppTypeFilter.ALL -> true
                        AppTypeFilter.SYSTEM -> app.isSystemApp
                        AppTypeFilter.USER -> !app.isSystemApp
                    }
                    val matchesStatus = when (status) {
                        StatusFilter.ALL -> true
                        StatusFilter.ENABLED -> app.isEnabled
                        StatusFilter.DISABLED -> !app.isEnabled
                    }
                    matchesSearch && matchesType && matchesStatus
                }
            }.collect { filtered ->
                _uiState.value = AppListUiState(
                    apps = filtered,
                    isLoading = _isLoading.value,
                    searchQuery = _searchQuery.value,
                    typeFilter = _typeFilter.value,
                    statusFilter = _statusFilter.value
                )
            }
        }
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _isLoading.value = true
            _allApps.value = appRepository.getInstalledApps()
            _isLoading.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTypeFilter(filter: AppTypeFilter) {
        _typeFilter.value = filter
    }

    fun setStatusFilter(filter: StatusFilter) {
        _statusFilter.value = filter
    }
}
