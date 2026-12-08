package com.example.caixadafeirinha.data.backup

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.example.caixadafeirinha.data.local.AppDatabse
import com.example.caixadafeirinha.data.local.DB_NAME
import com.example.caixadafeirinha.data.local.DB_VERSION
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

data class BackupSummary(
    val feiras: Int,
    val products: Int,
    val sales: Int,
    val images: Int = 0
)

class BackupException(message: String) : Exception(message)

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AppDatabse
) {

    suspend fun exportTo(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            // passa o que está no WAL para o arquivo principal antes de copiar
            db.query("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }

            val summary = BackupSummary(
                feiras = countWithRoom("feiras"),
                products = countWithRoom("products"),
                sales = countWithRoom("sales")
            )
            val images = imagesDir(context).listFiles()?.filter { it.isFile }.orEmpty()

            val out = context.contentResolver.openOutputStream(uri)
                ?: throw BackupException("Não foi possível criar o arquivo de backup.")
            writeBackupZip(out, context.getDatabasePath(DB_NAME), images)

            summary.copy(images = images.size)
        }
    }

    suspend fun stageRestore(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val pending = pendingDir(context)
            pending.deleteRecursively()
            val stagedImages = File(pending, IMAGES_DIR).apply { mkdirs() }
            val stagedDb = File(pending, DB_ENTRY)

            var manifest: Properties? = null
            val input = context.contentResolver.openInputStream(uri)
                ?: throw BackupException("Não foi possível abrir o arquivo.")

            ZipInputStream(input.buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    val name = entry.name
                    when {
                        entry.isDirectory -> Unit
                        name == MANIFEST -> manifest = Properties().apply { load(zip) }
                        name == DB_ENTRY -> stagedDb.outputStream().use { zip.copyTo(it) }
                        name.startsWith(IMAGES_PREFIX) -> {
                            val fileName = name.removePrefix(IMAGES_PREFIX)
                            // só aceita nome simples de arquivo (protege contra caminhos como ../)
                            if (isSafeFileName(fileName)) {
                                File(stagedImages, fileName).outputStream().use { zip.copyTo(it) }
                            }
                        }
                    }
                    zip.closeEntry()
                }
            }

            val props = manifest
                ?: throw BackupException("Este arquivo não é um backup do Caixa da Feirinha.")
            if (!stagedDb.exists()) {
                throw BackupException("O backup está incompleto: falta o banco de dados.")
            }
            val version = props.getProperty(KEY_DB_VERSION)?.toIntOrNull()
                ?: throw BackupException("Este arquivo não é um backup do Caixa da Feirinha.")
            if (version > DB_VERSION) {
                throw BackupException("Este backup veio de uma versão mais nova do app. Atualize o app antes de importar.")
            }

            val summary = validateStagedDb(stagedDb, version)
            File(pending, READY_MARKER).writeText(version.toString())
            summary.copy(images = stagedImages.listFiles()?.size ?: 0)
        }.onFailure { pendingDir(context).deleteRecursively() }
    }

    fun cancelPendingRestore() {
        pendingDir(context).deleteRecursively()
    }

    /** Fecha o app e abre de novo; a troca dos dados acontece na abertura. */
    fun restartApp() {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
        context.startActivity(Intent.makeRestartActivityTask(launch.component))
        Runtime.getRuntime().exit(0)
    }

    private fun countWithRoom(table: String): Int =
        db.query("SELECT COUNT(*) FROM `$table`", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }

    private fun validateStagedDb(file: File, expectedVersion: Int): BackupSummary {
        return runCatching {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { sql ->
                val ok = sql.rawQuery("PRAGMA quick_check", null)
                    .use { it.moveToFirst() && it.getString(0) == "ok" }
                if (!ok || sql.version != expectedVersion) error("banco inválido")

                fun count(table: String) =
                    sql.rawQuery("SELECT COUNT(*) FROM `$table`", null)
                        .use { if (it.moveToFirst()) it.getInt(0) else 0 }

                BackupSummary(count("feiras"), count("products"), count("sales"))
            }
        }.getOrElse { throw BackupException("O arquivo de backup está danificado e não pode ser usado.") }
    }

    companion object {
        private const val MANIFEST = "manifest.properties"
        private const val DB_ENTRY = "database.db"
        private const val IMAGES_DIR = "images"
        private const val IMAGES_PREFIX = "images/"
        private const val READY_MARKER = "ready"
        private const val KEY_FORMAT = "format"
        private const val KEY_DB_VERSION = "dbVersion"
        private const val KEY_CREATED_AT = "createdAt"
        private const val FORMAT = 1
        private const val KEEP_SAFETY_COPIES = 3

        private fun imagesDir(context: Context) = File(context.filesDir, "product_images")
        private fun pendingDir(context: Context) = File(context.filesDir, "pending_restore")
        private fun safetyDir(context: Context) = File(context.filesDir, "db_backups")

        private fun isSafeFileName(name: String) =
            name.isNotBlank() && !name.contains('/') && !name.contains('\\') && name != "." && name != ".."

        private fun writeBackupZip(out: OutputStream, dbFile: File, images: List<File>) {
            ZipOutputStream(out.buffered()).use { zip ->
                zip.putNextEntry(ZipEntry(MANIFEST))
                Properties().apply {
                    setProperty(KEY_FORMAT, FORMAT.toString())
                    setProperty(KEY_DB_VERSION, DB_VERSION.toString())
                    setProperty(KEY_CREATED_AT, System.currentTimeMillis().toString())
                }.store(zip, "Caixa da Feirinha - backup")
                zip.closeEntry()

                zip.putNextEntry(ZipEntry(DB_ENTRY))
                dbFile.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()

                images.forEach { img ->
                    zip.putNextEntry(ZipEntry(IMAGES_PREFIX + img.name))
                    img.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }

        private fun checkpoint(dbFile: File) {
            SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READWRITE).use { sql ->
                sql.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
            }
        }

        /**
         * Chamado em DataModule.provideDatabase, ANTES de o Room abrir o banco.
         * Se não houver importação pendente, não faz nada.
         */
        fun applyPendingRestore(context: Context) {
            val pending = pendingDir(context)
            if (!File(pending, READY_MARKER).exists()) {
                if (pending.exists()) pending.deleteRecursively() // sobra de uma importação cancelada
                return
            }

            runCatching {
                val stagedDb = File(pending, DB_ENTRY)
                val stagedImages = File(pending, IMAGES_DIR)
                val dbFile = context.getDatabasePath(DB_NAME)
                val images = imagesDir(context)

                // 1. cópia de segurança completa (banco + fotos) do que existe hoje
                if (dbFile.exists()) {
                    checkpoint(dbFile)
                    val dir = safetyDir(context).apply { mkdirs() }
                    val copy = File(dir, "antes_de_importar_${System.currentTimeMillis()}.zip")
                    copy.outputStream().use { out ->
                        writeBackupZip(out, dbFile, images.listFiles()?.filter { it.isFile }.orEmpty())
                    }
                    dir.listFiles()
                        ?.sortedByDescending { it.lastModified() }
                        ?.drop(KEEP_SAFETY_COPIES)
                        ?.forEach { it.delete() }
                }

                // 2. ajusta o caminho das fotos para a pasta deste celular
                SQLiteDatabase.openDatabase(stagedDb.path, null, SQLiteDatabase.OPEN_READWRITE).use { sql ->
                    val rows = mutableListOf<Pair<Long, String>>()
                    sql.rawQuery("SELECT rowid, imagePath FROM products WHERE imagePath IS NOT NULL", null).use { c ->
                        while (c.moveToNext()) rows += c.getLong(0) to c.getString(1)
                    }
                    sql.beginTransaction()
                    try {
                        rows.forEach { (rowId, oldPath) ->
                            val name = File(oldPath).name
                            val newPath = if (File(stagedImages, name).exists()) File(images, name).absolutePath else null
                            sql.execSQL("UPDATE products SET imagePath = ? WHERE rowid = ?", arrayOf<Any?>(newPath, rowId))
                        }
                        sql.setTransactionSuccessful()
                    } finally {
                        sql.endTransaction()
                    }
                    sql.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
                }

                // 3. troca o banco: copia primeiro para um temporário, depois substitui
                dbFile.parentFile?.mkdirs()
                val tmp = File(dbFile.path + ".restoring")
                stagedDb.copyTo(tmp, overwrite = true)
                listOf("", "-wal", "-shm", "-journal").forEach { File(dbFile.path + it).delete() }
                if (!tmp.renameTo(dbFile)) {
                    tmp.copyTo(dbFile, overwrite = true)
                    tmp.delete()
                }

                // 4. troca as fotos
                images.deleteRecursively()
                images.mkdirs()
                stagedImages.listFiles()?.forEach { it.copyTo(File(images, it.name), overwrite = true) }
            }

            pending.deleteRecursively()
        }
    }
}