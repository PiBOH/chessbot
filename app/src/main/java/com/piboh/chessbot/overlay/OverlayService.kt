package com.piboh.chessbot.overlay

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.os.IBinder
import android.provider.Settings as AndroidSettings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.piboh.chessbot.MainActivity
import com.piboh.chessbot.R
import com.piboh.chessbot.capture.ScreenCaptureService
import com.piboh.chessbot.core.AnalysisCoordinator
import com.piboh.chessbot.core.SessionBus
import com.piboh.chessbot.ui.ChessBotTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Two overlay windows: a touchable bar and a non-touchable arrow layer above the board. */
class OverlayService : Service() {

    companion object {
        private const val CHANNEL_ID = "overlay"
        private const val NOTIFICATION_ID = 42

        fun start(context: Context) {
            if (!AndroidSettings.canDrawOverlays(context)) return
            ContextCompat.startForegroundService(context, Intent(context, OverlayService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayService::class.java))
            ScreenCaptureService.stop(context)
            SessionBus.reset()
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private lateinit var owner: OverlayOwner
    private lateinit var coordinator: AnalysisCoordinator
    private var barView: ComposeView? = null
    private var barParams: WindowManager.LayoutParams? = null
    private var arrowLayer: ArrowLayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WindowManager::class.java)
        owner = OverlayOwner().apply { create() }
        coordinator = AnalysisCoordinator(this).apply { start(scope) }
        addOverlays()
        observeHint()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, notification())
        return START_STICKY
    }

    private fun addOverlays() {
        val arrow = ArrowLayer(this)
        arrowLayer = arrow
        val arrowParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        val bar = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                ChessBotTheme {
                    OverlayBar(onStop = ::stopMatch, onDrag = ::dragBar, onDragEnd = ::settleBar)
                }
            }
        }
        barView = bar
        // Wrap content, not full width: the bar is a movable chip that never hides a whole rank.
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
        barParams = params

        val added = runCatching {
            windowManager.addView(arrow, arrowParams)
            windowManager.addView(bar, params)
        }
        if (added.isFailure) {
            stopSelf()
            return
        }
        bar.post(::placeBarAtBottom)
    }

    private fun screenBounds(): Rect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.currentWindowMetrics.bounds
        } else {
            Rect(0, 0, resources.displayMetrics.widthPixels, resources.displayMetrics.heightPixels)
        }

    /** Top centre: every chess app puts its primary button at the bottom, where the bar would block it. */
    private fun placeBarAtBottom() {
        val params = barParams ?: return
        val view = barView ?: return
        val bounds = screenBounds()
        val margin = (8 * resources.displayMetrics.density).roundToInt()
        params.x = ((bounds.width() - view.width) / 2).coerceAtLeast(0)
        params.y = statusBarHeight() + margin
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun statusBarHeight(): Int {
        val id = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (id > 0) resources.getDimensionPixelSize(id) else (24 * resources.displayMetrics.density).roundToInt()
    }

    /** The whole bar follows the finger; only an actual drag moves the window. */
    private fun dragBar(dx: Float, dy: Float) {
        val params = barParams ?: return
        val view = barView ?: return
        params.x += dx.roundToInt()
        params.y += dy.roundToInt()
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun settleBar() {
        val params = barParams ?: return
        val view = barView ?: return
        val bounds = screenBounds()
        params.x = params.x.coerceIn(0, (bounds.width() - view.width).coerceAtLeast(0))
        params.y = params.y.coerceIn(
            statusBarHeight(),
            (bounds.height() - view.height).coerceAtLeast(statusBarHeight()),
        )
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun stopMatch() {
        ScreenCaptureService.stop(this)
        stopSelf()
    }

    private fun observeHint() {
        scope.launch {
            combine(SessionBus.hint, SessionBus.board) { hint, board -> hint to board }
                .collect { (hint, board) ->
                    arrowLayer?.apply {
                        this.hint = hint
                        this.geometry = board
                        invalidate()
                    }
                }
        }
    }

    private fun notification(): android.app.Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.category_overlay), NotificationManager.IMPORTANCE_LOW),
        )
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.home_running))
            .setOngoing(true)
            .setContentIntent(contentIntent)
            .build()
    }

    override fun onDestroy() {
        coordinator.stop()
        barView?.let { runCatching { windowManager.removeView(it) } }
        arrowLayer?.let { runCatching { windowManager.removeView(it) } }
        barView = null
        barParams = null
        arrowLayer = null
        owner.destroy()
        scope.cancel()
        super.onDestroy()
    }
}

/** Minimal lifecycle for a ComposeView that lives in a service window. */
private class OverlayOwner : LifecycleOwner, SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val controller = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = controller.savedStateRegistry

    fun create() {
        controller.performAttach()
        controller.performRestore(null)
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
    }
}
