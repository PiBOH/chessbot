package com.piboh.chessbot.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File

/**
 * Speaks UCI to a binary already on the device (nativeLibraryDir/libstockfish.so or a file the user
 * placed in app storage). Nothing is downloaded.
 */
class UciEngine(private val binary: File) : ChessEngine {
    override val name: String = binary.name.removePrefix("lib").removeSuffix(".so")

    private val mutex = Mutex()
    private var process: Process? = null
    private var reader: BufferedReader? = null
    private var writer: BufferedWriter? = null

    private fun start() {
        val started = ProcessBuilder(binary.absolutePath).redirectErrorStream(true).start()
        process = started
        reader = started.inputStream.bufferedReader()
        writer = started.outputStream.bufferedWriter()
        write("uci")
        awaitToken("uciok")
        write("isready")
        awaitToken("readyok")
    }

    private fun write(command: String) {
        writer?.run {
            write(command)
            newLine()
            flush()
        }
    }

    private fun awaitToken(token: String): Boolean {
        val input = reader ?: return false
        repeat(64) {
            val line = input.readLine() ?: return false
            if (line.startsWith(token)) return true
        }
        return false
    }

    override suspend fun analyse(fen: String, depth: Int): EngineThought = mutex.withLock {
        withContext(Dispatchers.IO) {
            if (process?.isAlive != true) start()
            write("position fen $fen")
            write("go depth ${depth.coerceIn(1, 30)} movetime 2000")

            var evalCp = 0
            var mateIn: Int? = null
            var reachedDepth = 0
            var pv = ""
            while (true) {
                val line = reader?.readLine() ?: break
                if (line.startsWith("info") && line.contains(" score ")) {
                    val tokens = line.split(" ")
                    tokens.indexOf("depth").takeIf { it >= 0 }?.let { index ->
                        tokens.getOrNull(index + 1)?.toIntOrNull()?.let { reachedDepth = it }
                    }
                    tokens.indexOf("score").takeIf { it >= 0 }?.let { index ->
                        when (tokens.getOrNull(index + 1)) {
                            "cp" -> tokens.getOrNull(index + 2)?.toIntOrNull()?.let { evalCp = it }
                            "mate" -> {
                                mateIn = tokens.getOrNull(index + 2)?.toIntOrNull()
                                evalCp = if ((mateIn ?: 0) > 0) 100_000 else -100_000
                            }
                        }
                    }
                    tokens.indexOf("pv").takeIf { it >= 0 }?.let { index ->
                        pv = tokens.drop(index + 1).joinToString(" ")
                    }
                }
                if (line.startsWith("bestmove")) {
                    val best = line.split(" ").getOrNull(1)?.takeIf { it != "(none)" }
                    return@withContext EngineThought(evalCp, mateIn, reachedDepth, best, pv, name)
                }
            }
            EngineThought(evalCp, mateIn, reachedDepth, null, pv, name)
        }
    }

    override fun close() {
        runCatching { write("quit") }
        process?.destroy()
        process = null
        reader = null
        writer = null
    }
}
