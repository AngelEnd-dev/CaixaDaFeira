package com.example.caixadafeirinha.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

/**
 * Rede de segurança: antes de o Room migrar o banco para uma versão nova,
 * guarda uma cópia do arquivo em files/db_backups/ (mantém as 3 mais recentes).
 * Qualquer falha aqui é ignorada: o app nunca deixa de abrir por causa do backup.
 */
object DatabaseSafetyBackup {

    private const val KEEP = 3

    fun backupBeforeMigration(context: Context, dbName: String, targetVersion: Int) {
        runCatching {
            val dbFile = context.getDatabasePath(dbName)
            if (!dbFile.exists()) return

            // Força o conteúdo do WAL para o arquivo principal e lê a versão atual.
            val currentVersion = SQLiteDatabase
                .openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READWRITE)
                .use { db ->
                    db.rawQuery("PRAGMA wal_checkpoint(FULL)", null).use { it.moveToFirst() }
                    db.version
                }

            if (currentVersion <= 0 || currentVersion >= targetVersion) return

            val dir = File(context.filesDir, "db_backups").apply { mkdirs() }
            val copy = File(dir, "caixa_v${currentVersion}_${System.currentTimeMillis()}.db")
            dbFile.copyTo(copy, overwrite = true)

            dir.listFiles()
                ?.sortedByDescending { it.lastModified() }
                ?.drop(KEEP)
                ?.forEach { it.delete() }
        }
    }
}
