package com.kardeiro.appdisabler.shizuku

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

data class CommandResult(
    val packageName: String,
    val success: Boolean,
    val message: String
)

class PackageCommand {

    suspend fun setPackageState(packageName: String, enable: Boolean): CommandResult =
        withContext(Dispatchers.IO) {
            try {
                val state = if (enable) "enable" else "disable-user --user 0"
                val process = Shizuku.newProcess(
                    arrayOf("sh", "-c", "pm $state $packageName"),
                    null,
                    null
                )
                val exitCode = process.waitFor()
                if (exitCode == 0) {
                    CommandResult(
                        packageName = packageName,
                        success = true,
                        message = if (enable) "App ativado com sucesso" else "App desativado com sucesso"
                    )
                } else {
                    val error = process.errorStream.bufferedReader().readText()
                    CommandResult(
                        packageName = packageName,
                        success = false,
                        message = "Erro ao executar comando: $error"
                    )
                }
            } catch (e: Exception) {
                CommandResult(
                    packageName = packageName,
                    success = false,
                    message = "Falha: ${e.message}"
                )
            }
        }

    suspend fun enablePackage(packageName: String): CommandResult =
        setPackageState(packageName, true)

    suspend fun disablePackage(packageName: String): CommandResult =
        setPackageState(packageName, false)
}
