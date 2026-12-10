package com.aurionyx.core.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AurionyxContractTest {
    @Test
    fun contractVersionIsExplicit() {
        assertEquals("0.1", AurionyxContractVersion.VERSION)
        assertTrue(AurionyxContractVersion.MAJOR >= 0)
        assertTrue(AurionyxContractVersion.MINOR >= 0)
    }

    @Test
    fun appIdsAndHandoffActionRemainStable() {
        assertEquals("com.aurionyx.laplayer", AurionyxApps.LA_PLAYER_PACKAGE)
        assertEquals("com.aurionyx.ldock", AurionyxApps.LDOCK_PACKAGE)
        assertEquals("com.aurionyx.lafiles", AurionyxApps.LA_FILES_PACKAGE)
        assertEquals("com.aurionyx.meditation", AurionyxApps.MEDITATION_PACKAGE)
        assertEquals("com.aurionyx.laplayer.ACTION_PLAY_AT", AurionyxActions.ACTION_PLAY_AT)
        assertEquals("extra_artist", AurionyxActions.EXTRA_ARTIST)
        assertEquals("extra_duration_ms", AurionyxActions.EXTRA_DURATION_MS)
    }

    @Test
    fun titleLimitIsBounded() {
        assertEquals(160, MediaHandoff.MAX_TITLE_LENGTH)
    }
}
