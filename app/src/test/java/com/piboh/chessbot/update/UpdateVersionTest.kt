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

    @Test
    fun comparesPrereleasesAndChannels() {
        assertTrue(UpdateManager.isNewer("0.2.0-nightly", "0.1.0-nightly"))
        assertTrue(UpdateManager.isNewer("1.0.0", "1.0.0-nightly"))
        assertTrue(UpdateManager.isNewer("1.0.0-rc", "1.0.0-beta"))
        assertFalse(UpdateManager.isNewer("1.0.0-nightly", "1.0.0"))
        assertFalse(UpdateManager.isNewer("0.1.0-nightly", "0.1.0-nightly"))
    }
}
