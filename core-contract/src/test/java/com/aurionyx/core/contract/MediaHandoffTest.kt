package com.aurionyx.core.contract

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class MediaHandoffTest {

    @Test
    fun createsExplicitReadOnlyAudioHandoffWithCompleteMetadata() {
        val uri = Uri.parse("content://media/external/audio/media/42")
        val intent = MediaHandoff.createIntent(
            context = RuntimeEnvironment.getApplication(),
            contentUri = uri,
            mimeType = " AUDIO/MPEG ",
            title = "  Example track  ",
            artist = "  Example artist  ",
            durationMs = 240_000L,
            positionMs = 12_000L
        )

        assertEquals(AurionyxActions.ACTION_PLAY_AT, intent.action)
        assertEquals(AurionyxApps.LA_PLAYER_PACKAGE, intent.getPackage())
        assertEquals(uri, intent.data)
        assertEquals("audio/mpeg", intent.type)
        assertEquals(uri.toString(), intent.getStringExtra(AurionyxActions.EXTRA_TRACK_URI))
        assertEquals("Example track", intent.getStringExtra(AurionyxActions.EXTRA_TRACK_TITLE))
        assertEquals("Example artist", intent.getStringExtra(AurionyxActions.EXTRA_ARTIST))
        assertEquals(240_000L, intent.getLongExtra(AurionyxActions.EXTRA_DURATION_MS, -1L))
        assertEquals(12_000L, intent.getLongExtra(AurionyxActions.EXTRA_POSITION_MS, -1L))
        assertTrue(intent.flags and android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertFalse(intent.flags and android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0)
        assertFalse(intent.flags and android.content.Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION != 0)
    }

    @Test
    fun trimsAndBoundsOptionalMetadata() {
        val longTitle = "T".repeat(MediaHandoff.MAX_TITLE_LENGTH + 20)
        val longArtist = "A".repeat(MediaHandoff.MAX_ARTIST_LENGTH + 20)
        val intent = MediaHandoff.createIntent(
            context = RuntimeEnvironment.getApplication(),
            contentUri = Uri.parse("content://media/external/audio/media/7"),
            mimeType = "audio/flac",
            title = longTitle,
            artist = longArtist
        )

        assertEquals(MediaHandoff.MAX_TITLE_LENGTH, intent.getStringExtra(AurionyxActions.EXTRA_TRACK_TITLE)?.length)
        assertEquals(MediaHandoff.MAX_ARTIST_LENGTH, intent.getStringExtra(AurionyxActions.EXTRA_ARTIST)?.length)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsFileUris() {
        MediaHandoff.createIntent(
            context = RuntimeEnvironment.getApplication(),
            contentUri = Uri.parse("file:///storage/emulated/0/Music/track.mp3"),
            mimeType = "audio/mpeg"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonAudioMimeTypes() {
        MediaHandoff.createIntent(
            context = RuntimeEnvironment.getApplication(),
            contentUri = Uri.parse("content://media/external/audio/media/42"),
            mimeType = "text/plain"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeDuration() {
        MediaHandoff.createIntent(
            context = RuntimeEnvironment.getApplication(),
            contentUri = Uri.parse("content://media/external/audio/media/42"),
            mimeType = "audio/mpeg",
            durationMs = -1L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativePosition() {
        MediaHandoff.createIntent(
            context = RuntimeEnvironment.getApplication(),
            contentUri = Uri.parse("content://media/external/audio/media/42"),
            mimeType = "audio/mpeg",
            positionMs = -1L
        )
    }
    @Test
    fun parserRejectsUnsupportedActions() {
        val result = MediaHandoff.parse(
            Intent("com.example.UNSUPPORTED"),
            RuntimeEnvironment.getApplication().contentResolver
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun parserRejectsMissingAndNonContentUris() {
        val resolver = RuntimeEnvironment.getApplication().contentResolver
        val missing = MediaHandoff.parse(Intent(AurionyxActions.ACTION_PLAY_AT), resolver)
        val fileUri = Intent(AurionyxActions.ACTION_PLAY_AT).apply {
            data = Uri.parse("file:///storage/emulated/0/Music/track.mp3")
        }
        val nonContent = MediaHandoff.parse(fileUri, resolver)

        assertTrue(missing.isFailure)
        assertTrue(nonContent.isFailure)
    }

    @Test
    fun parserRejectsContentUrisWithoutProviderMimeType() {
        val intent = Intent(AurionyxActions.ACTION_PLAY_AT).apply {
            data = Uri.parse("content://unknown.aurionyx.test/audio/1")
        }
        val result = MediaHandoff.parse(
            intent,
            RuntimeEnvironment.getApplication().contentResolver
        )

        assertTrue(result.isFailure)
    }

}
