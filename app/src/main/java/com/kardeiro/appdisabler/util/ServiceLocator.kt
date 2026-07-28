package com.kardeiro.appdisabler.util

import android.content.Context
import android.content.SharedPreferences
import com.kardeiro.appdisabler.data.db.AppDatabase
import com.kardeiro.appdisabler.data.repository.AppRepository
import com.kardeiro.appdisabler.data.repository.ProfileRepository
import com.kardeiro.appdisabler.shizuku.PackageCommand
import com.kardeiro.appdisabler.shizuku.ShizukuManager

object ServiceLocator {

    lateinit var shizukuManager: ShizukuManager
        private set

    lateinit var packageCommand: PackageCommand
        private set

    lateinit var appRepository: AppRepository
        private set

    lateinit var profileRepository: ProfileRepository
        private set

    lateinit var prefs: SharedPreferences
        private set

    fun init(context: Context) {
        shizukuManager = ShizukuManager()
        packageCommand = PackageCommand()
        appRepository = AppRepository(context.packageManager)
        val db = AppDatabase.getInstance(context)
        profileRepository = ProfileRepository(db.profileDao())
        prefs = context.getSharedPreferences("app_disabler_prefs", Context.MODE_PRIVATE)
    }
}
