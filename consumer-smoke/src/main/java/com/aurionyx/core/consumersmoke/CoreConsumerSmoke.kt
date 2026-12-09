package com.aurionyx.core.consumersmoke

import com.aurionyx.core.contract.AurionyxActions
import com.aurionyx.core.contract.AurionyxApps
import com.aurionyx.core.contract.AurionyxContractVersion

/**
 * Compile-time proof that a separate Android app can resolve and consume the published Core API.
 */
object CoreConsumerSmoke {
    const val CONTRACT_VERSION = AurionyxContractVersion.VERSION
    const val PLAYER_PACKAGE = AurionyxApps.LA_PLAYER_PACKAGE
    const val PLAY_ACTION = AurionyxActions.ACTION_PLAY_AT
}
