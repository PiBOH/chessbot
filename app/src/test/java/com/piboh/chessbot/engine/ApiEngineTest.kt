package com.piboh.chessbot.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class ApiEngineTest {

    @Test
    fun completesTheChatCompletionsPath() {
        // The port of a local model server is what people paste; the rest of the path is added.
        assertEquals(
            "http://127.0.0.1:11434/v1/chat/completions",
            ApiEngine.completionsUrl("http://127.0.0.1:11434"),
        )
        assertEquals(
            "http://127.0.0.1:11434/v1/chat/completions",
            ApiEngine.completionsUrl("  http://127.0.0.1:11434/  "),
        )
        assertEquals(
            "http://127.0.0.1:1234/v1/chat/completions",
            ApiEngine.completionsUrl("http://127.0.0.1:1234/v1"),
        )
        // Ollama's own path is mapped to the OpenAI-compatible endpoint it also serves.
        assertEquals(
            "http://127.0.0.1:11434/v1/chat/completions",
            ApiEngine.completionsUrl("http://127.0.0.1:11434/api/chat"),
        )
        assertEquals(
            "https://api.example.com/v1/chat/completions",
            ApiEngine.completionsUrl("https://api.example.com/v1/chat/completions"),
        )
        assertEquals("", ApiEngine.completionsUrl("   "))
    }
}
