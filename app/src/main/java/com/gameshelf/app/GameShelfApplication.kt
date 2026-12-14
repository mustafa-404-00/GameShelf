package com.gameshelf.app

import android.app.Application
import com.gameshelf.app.di.AppContainer

class GameShelfApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
