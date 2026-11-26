package com.piboh.chessbot.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateVersionTest {

    @Test
    fun comparesSemanticVersions() {
        assertTrue(UpdateManager.isNewer("1.2.0", "1.1.9"))
        assertTrue(UpdateManager.isNewer("2.0.0", "1.99.99"))
        assertTrue(UpdateManager.isNewer("1.0.1", "1.0"))
        assertFalse(UpdateManager.isNewer("1.0.0", "1.0.0"))
        assertFalse(UpdateManager.isNewer("1.0.0", "1.0.1"))
    }
}
