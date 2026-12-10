package com.aurionyx.core.contract

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri

/** A media handoff that has passed the receiving-side validation rules. */
data class ValidatedMediaHandoff(
    val uri: Uri,
    val mimeType: String,
    val title: String?,
    val artist: String?,
    val durationMs: Long,
    val positionMs: Long
)

/**
 * Creates and validates the stable LAPlayer activity handoff.
 *
 * The receiver must still validate incoming intents independently; sender-side helpers
 * are not a security boundary.
 */
object MediaHandoff {
    const val MAX_TITLE_LENGTH = 160
    const val MAX_ARTIST_LENGTH = 120

    fun createIntent(
        context: Context,
        contentUri: Uri,
        mimeType: String,
        title: String? = null,
        artist: String? = null,
        durationMs: Long = 0L,
        positionMs: Long = 0L
    ): Intent {
        require(contentUri.scheme == ContentResolver.SCHEME_CONTENT) {
            "Only content:// URIs can be shared."
        }
        val normalizedMimeType = mimeType.trim().lowercase()
        require(normalizedMimeType.startsWith("audio/")) {
            "Only audio MIME types are supported."
        }
        require(durationMs >= 0L) { "Duration must not be negative." }
        require(positionMs >= 0L) { "Position must not be negative." }

        return Intent(AurionyxActions.ACTION_PLAY_AT).apply {
            setPackage(AurionyxApps.LA_PLAYER_PACKAGE)
            setDataAndType(contentUri, normalizedMimeType)
            putExtra(AurionyxActions.EXTRA_TRACK_URI, contentUri.toString())
            title?.trim()?.take(MAX_TITLE_LENGTH)?.takeIf { it.isNotEmpty() }?.let {
                putExtra(AurionyxActions.EXTRA_TRACK_TITLE, it)
            }
            artist?.trim()?.take(MAX_ARTIST_LENGTH)?.takeIf { it.isNotEmpty() }?.let {
                putExtra(AurionyxActions.EXTRA_ARTIST, it)
            }
            putExtra(AurionyxActions.EXTRA_DURATION_MS, durationMs)
            putExtra(AurionyxActions.EXTRA_POSITION_MS, positionMs)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /**
     * Parses an untrusted incoming intent. A null or non-audio provider MIME type is rejected.
     * The caller must separately handle the temporary URI grant lifecycle.
     */
    fun parse(
        intent: Intent,
        contentResolver: ContentResolver
    ): Result<ValidatedMediaHandoff> = runCatching {
        require(intent.action == AurionyxActions.ACTION_PLAY_AT) { "Unsupported action." }

        val uriText = intent.getStringExtra(AurionyxActions.EXTRA_TRACK_URI)
        val uri = uriText?.let(Uri::parse) ?: intent.data
            ?: error("Missing media URI.")

        require(uri.scheme == ContentResolver.SCHEME_CONTENT) {
            "Only content:// URIs are accepted."
        }

        val mimeType = contentResolver.getType(uri)
            ?.trim()
            ?.lowercase()
            ?: error("The content provider did not supply a MIME type.")
        require(mimeType.startsWith("audio/")) {
            "The URI does not identify audio content."
        }

        contentResolver.openFileDescriptor(uri, "r")?.use { }
            ?: error("The media URI is not readable.")

        val position = intent.getLongExtra(AurionyxActions.EXTRA_POSITION_MS, 0L)
        val duration = intent.getLongExtra(AurionyxActions.EXTRA_DURATION_MS, 0L)
        require(position >= 0L) { "Position must not be negative." }
        require(duration >= 0L) { "Duration must not be negative." }

        val title = intent.getStringExtra(AurionyxActions.EXTRA_TRACK_TITLE)
            ?.trim()
            ?.take(MAX_TITLE_LENGTH)
            ?.takeIf { it.isNotEmpty() }
        val artist = intent.getStringExtra(AurionyxActions.EXTRA_ARTIST)
            ?.trim()
            ?.take(MAX_ARTIST_LENGTH)
            ?.takeIf { it.isNotEmpty() }

        ValidatedMediaHandoff(uri, mimeType, title, artist, duration, position)
    }
}
