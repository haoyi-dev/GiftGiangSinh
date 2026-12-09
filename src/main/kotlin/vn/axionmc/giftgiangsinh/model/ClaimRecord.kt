package vn.axionmc.giftgiangsinh.model

import java.util.UUID

enum class ClaimStatus {
    NONE,
    PENDING,
    CLAIMED,
    FAILED,
}

data class ClaimRecord(
    val uuid: UUID,
    val playerName: String,
    val status: ClaimStatus,
    val claimedAt: Long,
    val nextClaimAt: Long,
)
