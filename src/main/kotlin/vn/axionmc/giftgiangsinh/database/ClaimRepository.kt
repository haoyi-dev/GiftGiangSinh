package vn.axionmc.giftgiangsinh.database

import vn.axionmc.giftgiangsinh.model.ClaimRecord
import vn.axionmc.giftgiangsinh.model.ClaimStatus
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

class ClaimRepository(private val database: Database) {

    private val cache = ConcurrentHashMap<UUID, ClaimRecord>()
    private val locks = ConcurrentHashMap<UUID, Any>()

    fun preload(): CompletableFuture<Void> {
        return CompletableFuture.runAsync({
            database.connection().createStatement().use { statement ->
                val result = statement.executeQuery("SELECT * FROM claims")
                while (result.next()) {
                    val uuid = UUID.fromString(result.getString("uuid"))
                    cache[uuid] = ClaimRecord(
                        uuid = uuid,
                        playerName = result.getString("player_name"),
                        status = ClaimStatus.valueOf(result.getString("status")),
                        claimedAt = result.getLong("claimed_at"),
                        nextClaimAt = result.getLong("next_claim_at"),
                    )
                }
            }
        }, database.executor)
    }

    fun lockFor(uuid: UUID): Any = locks.computeIfAbsent(uuid) { Any() }

    fun getCached(uuid: UUID): ClaimRecord? = cache[uuid]

    fun has(uuid: UUID): Boolean = cache.containsKey(uuid)

    fun reserve(uuid: UUID, name: String): CompletableFuture<Boolean> {
        return CompletableFuture.supplyAsync({
            synchronized(lockFor(uuid)) {
                val existing = cache[uuid]
                if (existing != null && existing.status != ClaimStatus.FAILED) {
                    return@supplyAsync false
                }
                val now = System.currentTimeMillis()
                val record = ClaimRecord(uuid, name, ClaimStatus.PENDING, now, 0L)
                upsert(record)
                cache[uuid] = record
                true
            }
        }, database.executor)
    }

    fun finalizeClaim(uuid: UUID, name: String, nextClaimAt: Long): CompletableFuture<Void> {
        return CompletableFuture.runAsync({
            synchronized(lockFor(uuid)) {
                val record = ClaimRecord(uuid, name, ClaimStatus.CLAIMED, System.currentTimeMillis(), nextClaimAt)
                upsert(record)
                cache[uuid] = record
            }
        }, database.executor)
    }

    fun markFailed(uuid: UUID, name: String): CompletableFuture<Void> {
        return CompletableFuture.runAsync({
            synchronized(lockFor(uuid)) {
                val record = ClaimRecord(uuid, name, ClaimStatus.FAILED, System.currentTimeMillis(), 0L)
                upsert(record)
                cache[uuid] = record
            }
        }, database.executor)
    }

    fun reset(uuid: UUID): CompletableFuture<Boolean> {
        return CompletableFuture.supplyAsync({
            synchronized(lockFor(uuid)) {
                database.connection().prepareStatement("DELETE FROM claims WHERE uuid = ?").use { statement ->
                    statement.setString(1, uuid.toString())
                    val changed = statement.executeUpdate()
                    cache.remove(uuid)
                    changed > 0
                }
            }
        }, database.executor)
    }

    fun resetAll(): CompletableFuture<Int> {
        return CompletableFuture.supplyAsync({
            database.connection().createStatement().use { statement ->
                val changed = statement.executeUpdate("DELETE FROM claims")
                cache.clear()
                changed
            }
        }, database.executor)
    }

    fun countClaimed(): CompletableFuture<Int> {
        return CompletableFuture.supplyAsync({
            database.connection().prepareStatement(
                "SELECT COUNT(*) AS total FROM claims WHERE status = ?"
            ).use { statement ->
                statement.setString(1, ClaimStatus.CLAIMED.name)
                val result = statement.executeQuery()
                if (result.next()) result.getInt("total") else 0
            }
        }, database.executor)
    }

    fun topClaimed(limit: Int): CompletableFuture<List<ClaimRecord>> {
        return CompletableFuture.supplyAsync({
            database.connection().prepareStatement(
                "SELECT * FROM claims WHERE status = ? ORDER BY claimed_at ASC LIMIT ?"
            ).use { statement ->
                statement.setString(1, ClaimStatus.CLAIMED.name)
                statement.setInt(2, limit)
                val result = statement.executeQuery()
                val list = mutableListOf<ClaimRecord>()
                while (result.next()) {
                    list.add(
                        ClaimRecord(
                            uuid = UUID.fromString(result.getString("uuid")),
                            playerName = result.getString("player_name"),
                            status = ClaimStatus.valueOf(result.getString("status")),
                            claimedAt = result.getLong("claimed_at"),
                            nextClaimAt = result.getLong("next_claim_at"),
                        )
                    )
                }
                list
            }
        }, database.executor)
    }

    private fun upsert(record: ClaimRecord) {
        database.connection().prepareStatement(
            """
            INSERT INTO claims (uuid, player_name, status, claimed_at, next_claim_at)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT(uuid) DO UPDATE SET
                player_name = excluded.player_name,
                status = excluded.status,
                claimed_at = excluded.claimed_at,
                next_claim_at = excluded.next_claim_at
            """.trimIndent()
        ).use { statement ->
            statement.setString(1, record.uuid.toString())
            statement.setString(2, record.playerName)
            statement.setString(3, record.status.name)
            statement.setLong(4, record.claimedAt)
            statement.setLong(5, record.nextClaimAt)
            statement.executeUpdate()
        }
    }
}
