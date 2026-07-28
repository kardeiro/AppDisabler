package com.kardeiro.appdisabler

import android.app.Application
import com.kardeiro.appdisabler.util.ServiceLocator

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        ServiceLocator.shizukuManager.init()
    }

    override fun onTerminate() {
        super.onTerminate()
        ServiceLocator.shizukuManager.destroy()
    }
}
