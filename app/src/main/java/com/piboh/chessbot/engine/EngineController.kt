package com.piboh.chessbot.engine

import android.content.Context
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

class EngineController(private val context: Context) {
    private val mutex = Mutex()
    private var uci: ChessEngine? = null
    private var uciPath: String? = null

    /** A binary shipped in jniLibs (installed by the package manager) or dropped into app storage. */
    fun localBinary(): File? = listOf(
        File(context.applicationInfo.nativeLibraryDir, "libstockfish.so"),
        File(context.filesDir, "engine/stockfish"),
    ).firstOrNull { it.isFile && it.canExecute() }

    val engineLabel: String get() = if (localBinary() != null) "uci" else FallbackEngine.name

    suspend fun analyse(fen: String, depth: Int): EngineThought = mutex.withLock {
        val binary = localBinary()
        val fromUci = binary?.let { runCatching { engineFor(it).analyse(fen, depth) }.getOrNull() }
        fromUci ?: FallbackEngine.analyse(fen, depth)
    }

    private fun engineFor(binary: File): ChessEngine {
        val cached = uci
        if (cached != null && uciPath == binary.absolutePath) return cached
        cached?.close()
        return UciEngine(binary).also {
            uci = it
            uciPath = binary.absolutePath
        }
    }

    fun close() {
        uci?.close()
        uci = null
        uciPath = null
    }
}
