package com.example.caixadafeirinha.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v1 -> v2
 *  - feiras: local, status (ACTIVE/CLOSED) e data de encerramento
 *  - sales: desconto da linha e id do carrinho (agrupa a venda)
 *  - novas tabelas: notes, orders, order_items
 *
 * Só ADICIONA coisas: nenhum dado existente é apagado ou alterado.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // feiras
        db.execSQL("ALTER TABLE `feiras` ADD COLUMN `location` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `feiras` ADD COLUMN `status` TEXT NOT NULL DEFAULT 'ACTIVE'")
        db.execSQL("ALTER TABLE `feiras` ADD COLUMN `closedAt` INTEGER")

        // sales
        db.execSQL("ALTER TABLE `sales` ADD COLUMN `discountCents` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `sales` ADD COLUMN `cartId` TEXT")

        // notes
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `notes` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`content` TEXT NOT NULL, " +
                    "`isPinned` INTEGER NOT NULL, " +
                    "`createdAt` INTEGER NOT NULL, " +
                    "`updatedAt` INTEGER NOT NULL)"
        )

        // orders
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `orders` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`feiraId` INTEGER, " +
                    "`customerName` TEXT NOT NULL, " +
                    "`origin` TEXT NOT NULL, " +
                    "`originDetail` TEXT NOT NULL, " +
                    "`payDate` INTEGER, " +
                    "`status` TEXT NOT NULL, " +
                    "`notes` TEXT NOT NULL, " +
                    "`createdAt` INTEGER NOT NULL, " +
                    "`soldAt` INTEGER, " +
                    "FOREIGN KEY(`feiraId`) REFERENCES `feiras`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_orders_feiraId` ON `orders` (`feiraId`)")

        // order_items
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `order_items` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`orderId` INTEGER NOT NULL, " +
                    "`productId` INTEGER, " +
                    "`productName` TEXT NOT NULL, " +
                    "`quantity` INTEGER NOT NULL, " +
                    "`unitPriceCents` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`orderId`) REFERENCES `orders`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                    "FOREIGN KEY(`productId`) REFERENCES `products`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_orderId` ON `order_items` (`orderId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_order_items_productId` ON `order_items` (`productId`)")
    }
}

/** Toda migration nova entra aqui. NUNCA use fallbackToDestructiveMigration: apagaria os dados da feira. */
val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2)
