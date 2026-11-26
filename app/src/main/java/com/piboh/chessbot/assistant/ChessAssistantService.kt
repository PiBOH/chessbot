package com.piboh.chessbot.assistant

import android.service.voice.VoiceInteractionService

/** Registered as the digital assistant so the long-press shortcut can reach the app. */
class ChessAssistantService : VoiceInteractionService() {
    override fun onReady() {
        super.onReady()
    }
}
