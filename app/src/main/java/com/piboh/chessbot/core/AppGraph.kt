package com.piboh.chessbot.core

import android.app.Application
import com.piboh.chessbot.data.SettingsStore
import com.piboh.chessbot.engine.EngineController
import com.piboh.chessbot.update.UpdateManager

object AppGraph {
    @Volatile
    private lateinit var application: Application

    val settings: SettingsStore by lazy { SettingsStore(application) }
    val engine: EngineController by lazy { EngineController(application) }
    val updates: UpdateManager by lazy { UpdateManager(application) }

    fun init(app: Application) {
        application = app
    }
}
