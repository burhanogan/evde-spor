package com.example.evdespor

import android.app.Application
import com.example.evdespor.di.AppContainer

class EvdeSporApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
