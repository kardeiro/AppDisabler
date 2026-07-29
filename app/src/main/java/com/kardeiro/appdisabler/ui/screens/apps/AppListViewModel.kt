package com.kardeiro.appdisabler.ui.screens.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kardeiro.appdisabler.domain.model.AppInfo
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class AppListUiState(
    val apps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val selectedPackages: Set<String> = emptySet(),
    val isSelectionMode: Boolean = false,
    val isProcessing: Boolean = false,
    val showBottomSheet: Boolean = false
)

class AppListViewModel : ViewModel() {

    private val appRepository = ServiceLocator.appRepository
    private val packageCommand = ServiceLocator.packageCommand
    private val prefs = ServiceLocator.prefs

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _addedPackages = MutableStateFlow<Set<String>>(emptySet())
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(true)
    private val _selectedPackages = MutableStateFlow<Set<String>>(emptySet())
    private val _isSelectionMode = MutableStateFlow(false)
    private val _isProcessing = MutableStateFlow(false)
    private val _isSearchVisible = MutableStateFlow(false)
    private val _showBottomSheet = MutableStateFlow(false)

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent: SharedFlow<String> = _snackbarEvent.asSharedFlow()

    private val _uiState = MutableStateFlow(AppListUiState())
    val uiState: StateFlow<AppListUiState> = _uiState.asStateFlow()

    init {
        val saved = prefs.getStringSet("added_packages", emptySet()) ?: emptySet()
        _addedPackages.value = saved

        viewModelScope.launch {
            combine(
                combine(_allApps, _addedPackages, _searchQuery, _isLoading) { apps, added, query, loading ->
                    val addedApps = apps.filter { it.packageName in added }
                    val filtered = addedApps.filter { app ->
                        app.label.contains(query, ignoreCase = true) ||
                            app.packageName.contains(query, ignoreCase = true)
                    }
                    Pair(filtered, loading)
                },
                combine(_selectedPackages, _isSelectionMode, _isProcessing, _showBottomSheet) { selected, selMode, processing, sheet ->
                    data class SelState(val s: Set<String>, val m: Boolean, val p: Boolean, val b: Boolean)
                    SelState(selected, selMode, processing, sheet)
                }
            ) { filterResult, sel ->
                AppListUiState(
                    apps = filterResult.first,
                    isLoading = filterResult.second,
                    searchQuery = _searchQuery.value,
                    isSearchVisible = _isSearchVisible.value,
                    selectedPackages = sel.s,
                    isSelectionMode = sel.m,
                    isProcessing = sel.p,
                    showBottomSheet = sel.b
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

    fun addApps(packageNames: List<String>) {
        val current = _addedPackages.value.toMutableSet()
        current.addAll(packageNames)
        _addedPackages.value = current
        prefs.edit().putStringSet("added_packages", current).apply()
    }

    fun removeApp(packageName: String) {
        val current = _addedPackages.value.toMutableSet()
        current.remove(packageName)
        _addedPackages.value = current
        prefs.edit().putStringSet("added_packages", current).apply()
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

    fun setSelection(packages: Set<String>) {
        _selectedPackages.value = packages
        _isSelectionMode.value = packages.isNotEmpty()
    }

    fun clearSelection() {
        _selectedPackages.value = emptySet()
        _isSelectionMode.value = false
        _showBottomSheet.value = false
    }

    fun showSheet() {
        if (_selectedPackages.value.isNotEmpty()) {
            _showBottomSheet.value = true
        }
    }

    fun dismissSheet() {
        _showBottomSheet.value = false
    }

    fun freezeSelected() {
        val packages = _selectedPackages.value.toList()
        if (packages.isEmpty()) return
        viewModelScope.launch {
            _showBottomSheet.value = false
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
                failCount == 0 -> "$successCount app(s) congelado(s) com sucesso"
                successCount == 0 -> "Falha ao congelar $failCount app(s): ${failures.first()}"
                else -> "$successCount congelado(s), $failCount falha(s): ${failures.first()}"
            }
            _snackbarEvent.emit(msg)
        }
    }

    fun unfreezeSelected() {
        val packages = _selectedPackages.value.toList()
        if (packages.isEmpty()) return
        viewModelScope.launch {
            _showBottomSheet.value = false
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
                failCount == 0 -> "$successCount app(s) descongelado(s) com sucesso"
                successCount == 0 -> "Falha ao descongelar $failCount app(s): ${failures.first()}"
                else -> "$successCount descongelado(s), $failCount falha(s): ${failures.first()}"
            }
            _snackbarEvent.emit(msg)
        }
    }

    fun enableSelected() {
        unfreezeSelected()
    }

    fun disableSelected() {
        freezeSelected()
    }
}
