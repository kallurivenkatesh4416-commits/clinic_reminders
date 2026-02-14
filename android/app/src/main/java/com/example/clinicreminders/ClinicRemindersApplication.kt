package com.example.clinicreminders

import android.app.Application

class ClinicRemindersApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
