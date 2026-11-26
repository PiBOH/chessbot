package com.piboh.chessbot.assistant

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import android.service.voice.VoiceInteractionSession
import com.piboh.chessbot.MainActivity
import com.piboh.chessbot.core.ActivationGate
import com.piboh.chessbot.core.MatchStatus
import com.piboh.chessbot.core.SessionBus
import com.piboh.chessbot.overlay.OverlayService

/**
 * The long-press opens the floating bar when a match is already running, otherwise the app itself so
 * screen capture can be granted. Debounced at 1300 ms.
 */
class ChessAssistantSession(context: Context) : VoiceInteractionSession(context) {

    override fun onShow(args: Bundle?, showFlags: Int) {
        super.onShow(args, showFlags)
        if (!ActivationGate.allow()) {
            hide()
            return
        }
        val app = context.applicationContext
        val running = SessionBus.status.value != MatchStatus.IDLE
        val openedBar = AndroidSettings.canDrawOverlays(app) && running &&
            runCatching { OverlayService.start(app) }.isSuccess
        if (!openedBar) {
            app.startActivity(
                Intent(app, MainActivity::class.java).addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP,
                ),
            )
        }
        hide()
    }
}
