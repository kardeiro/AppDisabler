package com.kardeiro.appdisabler.shizuku

import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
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
                if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                    return@withContext CommandResult(
                        packageName = packageName,
                        success = false,
                        message = "Permissão do Shizuku não concedida"
                    )
                }
                val args = if (enable) {
                    arrayOf("pm", "enable", packageName)
                } else {
                    arrayOf("pm", "disable-user", "--user", "0", packageName)
                }
                val process = Shizuku.newProcess(args, null, null)
                try {
                    val exitCode = withTimeout(10_000L) { process.waitFor() }
                    if (exitCode == 0) {
                        CommandResult(
                            packageName = packageName,
                            success = true,
                            message = if (enable) "App ativado com sucesso" else "App desativado com sucesso"
                        )
                    } else {
                        CommandResult(
                            packageName = packageName,
                            success = false,
                            message = "Erro ao executar comando (código $exitCode)"
                        )
                    }
                } catch (e: TimeoutCancellationException) {
                    process.destroy()
                    CommandResult(
                        packageName = packageName,
                        success = false,
                        message = "Comando excedeu o tempo limite"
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
