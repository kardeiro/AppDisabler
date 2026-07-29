package com.kardeiro.appdisabler.ui.screens.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kardeiro.appdisabler.util.ServiceLocator
import kotlinx.coroutines.flow.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class SettingsUiState(
    val isShizukuAvailable: Boolean = false,
    val isPermissionGranted: Boolean = false,
    val themeMode: String = "system"
)

@Serializable
data class ExportProfile(
    val name: String,
    val packageNames: List<String>
)

@Serializable
data class ExportData(
    val version: Int = 1,
    val profiles: List<ExportProfile>
)

class SettingsViewModel : ViewModel() {

    private val shizukuManager = ServiceLocator.shizukuManager
    private val profileRepository = ServiceLocator.profileRepository
    private val prefs = ServiceLocator.prefs

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _messageEvent = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val messageEvent: SharedFlow<String> = _messageEvent.asSharedFlow()

    init {
        _uiState.value = SettingsUiState(
            isShizukuAvailable = shizukuManager.isAvailable.value,
            isPermissionGranted = shizukuManager.isPermissionGranted.value,
            themeMode = prefs.getString("theme_mode", "system") ?: "system"
        )
    }

    fun setThemeMode(mode: String) {
        prefs.edit().putString("theme_mode", mode).apply()
        _uiState.value = _uiState.value.copy(themeMode = mode)
    }

    fun exportProfiles(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val profiles = profileRepository.getAllProfiles().first()
                val exportData = ExportData(
                    profiles = profiles.map { p ->
                        ExportProfile(name = p.name, packageNames = p.packageNames)
                    }
                )
                val json = Json { prettyPrint = true }.encodeToString(exportData)
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(json.toByteArray())
                }
                _messageEvent.emit("${profiles.size} perfil(is) exportado(s) com sucesso")
            } catch (e: Exception) {
                _messageEvent.emit("Erro ao exportar: ${e.message}")
            }
        }
    }

    fun importProfiles(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader().readText()
                } ?: throw Exception("Arquivo vazio")
                val importData = Json.decodeFromString<ExportData>(json)
                val packageNameRegex = Regex("^[a-zA-Z0-9._]+$")
                var count = 0
                importData.profiles.forEach { profile ->
                    val valid = profile.packageNames.all { it.matches(packageNameRegex) }
                    if (!valid) throw IllegalArgumentException("Nome de pacote inválido encontrado no arquivo")
                    profileRepository.saveProfile(profile.name, profile.packageNames)
                    count++
                }
                _messageEvent.emit("$count perfil(is) importado(s) com sucesso")
            } catch (e: Exception) {
                _messageEvent.emit("Erro ao importar: ${e.message}")
            }
        }
    }
}
