package com.aurionyx.core.contract

/** Version of the public inter-app contract, independent of each app's release version. */
object AurionyxContractVersion {
    const val MAJOR: Int = 0
    const val MINOR: Int = 1
    const val VERSION: String = "$MAJOR.$MINOR"
}

/** Stable Android application IDs for the AURIONYX ecosystem. */
object AurionyxApps {
    const val LA_PLAYER_PACKAGE = "com.aurionyx.laplayer"
    const val LDOCK_PACKAGE = "com.aurionyx.ldock"
    const val LA_FILES_PACKAGE = "com.aurionyx.lafiles"
    const val MEDITATION_PACKAGE = "com.aurionyx.meditation"
}

/** Public activity handoff contract. Legacy service implementation actions are intentionally omitted. */
object AurionyxActions {
    const val ACTION_PLAY_AT = "com.aurionyx.laplayer.ACTION_PLAY_AT"
    const val EXTRA_TRACK_URI = "extra_track_uri"
    const val EXTRA_TRACK_TITLE = "extra_track_title"
    const val EXTRA_ARTIST = "extra_artist"
    const val EXTRA_DURATION_MS = "extra_duration_ms"
    const val EXTRA_POSITION_MS = "extra_position_ms"
}
