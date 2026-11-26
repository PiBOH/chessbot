package com.piboh.chessbot.engine

import com.piboh.chessbot.engine.chess.Position
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Optional AI engine: any OpenAI-compatible chat completions endpoint, local (Ollama, LM Studio) or
 * remote. Off unless the user configures it; the position is sent only to that endpoint.
 */
object ApiEngine {

    private const val SYSTEM =
        "You are a chess engine. Reply with the best move in UCI notation only, like e2e4 or e7e8q. " +
            "No explanation."

    suspend fun analyse(fen: String, config: EngineConfig): EngineThought? = withContext(Dispatchers.IO) {
        if (config.apiUrl.isBlank()) return@withContext null
        runCatching {
            val connection = (URL(config.apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 60_000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                if (config.apiKey.isNotBlank()) setRequestProperty("Authorization", "Bearer ${config.apiKey}")
            }
            val payload = JSONObject().apply {
                put("model", config.apiModel)
                put("temperature", 0)
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", SYSTEM))
                    put(JSONObject().put("role", "user").put("content", fen))
                })
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray()) }
            if (connection.responseCode !in 200..299) return@runCatching null
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            val content = JSONObject(text)
                .getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content")
            val candidate = Regex("[a-h][1-8][a-h][1-8][qrbn]?", RegexOption.IGNORE_CASE)
                .find(content)?.value?.lowercase()
                ?: return@runCatching null
            // A language model can answer with a move that does not exist: only play a legal one.
            val position = Position.fromFen(fen) ?: return@runCatching null
            val legal = position.legalMoves().firstOrNull {
                it.toUci() == candidate || it.toUci().take(4) == candidate.take(4)
            } ?: return@runCatching null
            EngineThought(bestMove = legal.toUci(), pv = legal.toUci(), engineName = "api")
        }.getOrNull()
    }
}
