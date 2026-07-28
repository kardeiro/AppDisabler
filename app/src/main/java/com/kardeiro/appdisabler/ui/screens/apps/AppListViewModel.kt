package com.kardeiro.appdisabler.ui.screens.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kardeiro.appdisabler.domain.model.AppInfo
import com.kardeiro.appdisabler.shizuku.CommandResult
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class AppTypeFilter { ALL, SYSTEM, USER }
enum class StatusFilter { ALL, ENABLED, DISABLED }

data class AppListUiState(
    val apps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val typeFilter: AppTypeFilter = AppTypeFilter.ALL,
    val statusFilter: StatusFilter = StatusFilter.ALL,
    val selectedPackages: Set<String> = emptySet(),
    val isSelectionMode: Boolean = false,
    val isProcessing: Boolean = false
)

class AppListViewModel : ViewModel() {

    private val appRepository = ServiceLocator.appRepository
    private val packageCommand = ServiceLocator.packageCommand

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _typeFilter = MutableStateFlow(AppTypeFilter.ALL)
    private val _statusFilter = MutableStateFlow(StatusFilter.ALL)
    private val _isLoading = MutableStateFlow(true)
    private val _selectedPackages = MutableStateFlow<Set<String>>(emptySet())
    private val _isSelectionMode = MutableStateFlow(false)
    private val _isProcessing = MutableStateFlow(false)
    private val _isSearchVisible = MutableStateFlow(false)

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent: SharedFlow<String> = _snackbarEvent.asSharedFlow()

    private val _uiState = MutableStateFlow(AppListUiState())
    val uiState: StateFlow<AppListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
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
                },
                combine(_selectedPackages, _isSelectionMode, _isProcessing) { selected, selMode, processing ->
                    Triple(selected, selMode, processing)
                }
            ) { filteredApps, selectionState ->
                AppListUiState(
                    apps = filteredApps,
                    isLoading = _isLoading.value,
                    searchQuery = _searchQuery.value,
                    isSearchVisible = _isSearchVisible.value,
                    typeFilter = _typeFilter.value,
                    statusFilter = _statusFilter.value,
                    selectedPackages = selectionState.first,
                    isSelectionMode = selectionState.second,
                    isProcessing = selectionState.third
                )
            }.collect { state ->
                _uiState.value = state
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

    fun toggleSearchVisibility() {
        _isSearchVisible.value = !_isSearchVisible.value
        if (!_isSearchVisible.value) {
            _searchQuery.value = ""
        }
    }

    fun setTypeFilter(filter: AppTypeFilter) {
        _typeFilter.value = filter
    }

    fun setStatusFilter(filter: StatusFilter) {
        _statusFilter.value = filter
    }

    fun startSelection(packageName: String) {
        _isSelectionMode.value = true
        _selectedPackages.value = setOf(packageName)
    }

    fun toggleSelection(packageName: String) {
        val current = _selectedPackages.value.toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        _selectedPackages.value = current
        if (current.isEmpty()) {
            _isSelectionMode.value = false
        }
    }

    fun addToSelection(packageName: String) {
        val current = _selectedPackages.value.toMutableSet()
        current.add(packageName)
        _selectedPackages.value = current
    }

    fun selectRange(packageNames: List<String>) {
        val current = _selectedPackages.value.toMutableSet()
        current.addAll(packageNames)
        _selectedPackages.value = current
    }

    fun clearSelection() {
        _selectedPackages.value = emptySet()
        _isSelectionMode.value = false
    }

    fun enableSelected() {
        val packages = _selectedPackages.value.toList()
        if (packages.isEmpty()) return
        viewModelScope.launch {
            _isProcessing.value = true
            var successCount = 0
            var failCount = 0
            val failures = mutableListOf<String>()
            packages.forEach { pkg ->
                val result = packageCommand.enablePackage(pkg)
                if (result.success) successCount++ else {
                    failCount++
                    failures.add(result.message)
                }
            }
            _isProcessing.value = false
            _allApps.value = appRepository.getInstalledApps()
            clearSelection()
            val msg = when {
                failCount == 0 -> "$successCount app(s) ativado(s) com sucesso"
                successCount == 0 -> "Falha ao ativar $failCount app(s): ${failures.first()}"
                else -> "$successCount ativado(s), $failCount falha(s): ${failures.first()}"
            }
            _snackbarEvent.emit(msg)
        }
    }

    fun disableSelected() {
        val packages = _selectedPackages.value.toList()
        if (packages.isEmpty()) return
        viewModelScope.launch {
            _isProcessing.value = true
            var successCount = 0
            var failCount = 0
            val failures = mutableListOf<String>()
            packages.forEach { pkg ->
                val result = packageCommand.disablePackage(pkg)
                if (result.success) successCount++ else {
                    failCount++
                    failures.add(result.message)
                }
            }
            _isProcessing.value = false
            _allApps.value = appRepository.getInstalledApps()
            clearSelection()
            val msg = when {
                failCount == 0 -> "$successCount app(s) desativado(s) com sucesso"
                successCount == 0 -> "Falha ao desativar $failCount app(s): ${failures.first()}"
                else -> "$successCount desativado(s), $failCount falha(s): ${failures.first()}"
            }
            _snackbarEvent.emit(msg)
        }
    }

    fun togglePackageState(packageName: String, enable: Boolean) {
        viewModelScope.launch {
            _isProcessing.value = true
            val result = if (enable) {
                packageCommand.enablePackage(packageName)
            } else {
                packageCommand.disablePackage(packageName)
            }
            _isProcessing.value = false
            _allApps.value = appRepository.getInstalledApps()
            _snackbarEvent.emit(result.message)
        }
    }
}
