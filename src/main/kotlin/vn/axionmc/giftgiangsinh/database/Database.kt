package vn.axionmc.giftgiangsinh.database

import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.sql.Connection
import java.sql.DriverManager
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class Database(private val plugin: JavaPlugin, private val fileName: String, private val backupFolder: String) {

    private lateinit var connection: Connection
    val executor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "GiftGiangSinh-Database").apply { isDaemon = true }
    }

    private val file: File = File(plugin.dataFolder, fileName)

    fun open() {
        plugin.dataFolder.mkdirs()
        connection = DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}")
        connection.createStatement().use { statement ->
            statement.execute(
                """
                CREATE TABLE IF NOT EXISTS claims (
                    uuid TEXT PRIMARY KEY,
                    player_name TEXT NOT NULL,
                    status TEXT NOT NULL,
                    claimed_at INTEGER NOT NULL,
                    next_claim_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            statement.execute("CREATE INDEX IF NOT EXISTS idx_claims_status ON claims(status)")
        }
    }

    fun connection(): Connection = connection

    fun close() {
        if (this::connection.isInitialized && !connection.isClosed) {
            connection.close()
        }
        executor.shutdown()
    }

    fun backup(): File? {
        if (!file.exists()) {
            return null
        }
        val folder = File(plugin.dataFolder, backupFolder)
        folder.mkdirs()
        val timestamp = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").format(
            Instant.now().atZone(java.time.ZoneId.systemDefault())
        )
        val target = File(folder, "backup-$timestamp.db")
        return try {
            Files.copy(file.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            target
        } catch (ex: Exception) {
            null
        }
    }

    fun fileSizeBytes(): Long = if (file.exists()) file.length() else 0L
}
