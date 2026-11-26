package com.piboh.chessbot.engine

/** Engine choice from the settings screen: built-in, a local UCI binary, or an AI endpoint. */
data class EngineConfig(
    val mode: String = MODE_BUILTIN,
    val apiUrl: String = "",
    val apiModel: String = "",
    val apiKey: String = "",
) {
    companion object {
        const val MODE_BUILTIN = "builtin"
        const val MODE_UCI = "uci"
        const val MODE_API = "api"
    }
}
