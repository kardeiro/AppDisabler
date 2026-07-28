package com.kardeiro.appdisabler.data.repository

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.kardeiro.appdisabler.domain.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val packageManager: PackageManager) {

    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val packages = packageManager.getInstalledPackages(0)
        packages.mapNotNull { packageInfo ->
            val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null
            AppInfo(
                packageName = appInfo.packageName,
                label = appInfo.loadLabel(packageManager).toString(),
                icon = appInfo.loadIcon(packageManager),
                isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                isEnabled = appInfo.enabled
            )
        }.sortedBy { it.label.lowercase() }
    }

    suspend fun getAppInfo(packageName: String): AppInfo? = withContext(Dispatchers.IO) {
        try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            AppInfo(
                packageName = appInfo.packageName,
                label = appInfo.loadLabel(packageManager).toString(),
                icon = appInfo.loadIcon(packageManager),
                isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                isEnabled = appInfo.enabled
            )
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }
}
