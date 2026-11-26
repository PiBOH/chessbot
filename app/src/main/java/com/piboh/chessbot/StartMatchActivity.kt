package com.piboh.chessbot

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * No-UI entry point for the launcher shortcut and for key remappers: opens the app and walks the
 * user through what a match still needs (display over other apps, then screen capture consent).
 */
class StartMatchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(
            Intent(this, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_START_MATCH, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        )
        finish()
    }
}
