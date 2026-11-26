package com.piboh.chessbot

import android.app.Application
import com.piboh.chessbot.core.AppGraph

class ChessBotApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}
