package com.farouktouil.farouktouil.core.data.local.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_49_50 = object : Migration(49, 50) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Create a new table without the maxQuantity column
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS `products_new` (
                `productId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                `name` TEXT NOT NULL, 
                `label` TEXT NOT NULL, 
                `pricePerAmount` REAL NOT NULL, 
                `quantity` INTEGER NOT NULL, 
                `minQuantity` INTEGER NOT NULL, 
                `structureName` TEXT, 
                `assignedPersonnelId` INTEGER, 
                `assignedPersonnelName` TEXT, 
                `barcode` TEXT NOT NULL
            )
        """.trimIndent())

        // Copy data from old table to new table, excluding maxQuantity
        database.execSQL("""
            INSERT INTO `products_new` 
            (`productId`, `name`, `label`, `pricePerAmount`, `quantity`, `minQuantity`, 
             `structureName`, `assignedPersonnelId`, `assignedPersonnelName`, `barcode`)
            SELECT 
                `productId`, `name`, `label`, `pricePerAmount`, `quantity`, `minQuantity`, 
                `structureName`, `assignedPersonnelId`, `assignedPersonnelName`, `barcode`
            FROM `products`
        """.trimIndent())

        // Remove the old table
        database.execSQL("DROP TABLE `products`")
        
        // Rename the new table
        database.execSQL("ALTER TABLE `products_new` RENAME TO `products`")
    }
}
