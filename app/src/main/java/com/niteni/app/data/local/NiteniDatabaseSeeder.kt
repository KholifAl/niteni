package com.niteni.app.data.local

import com.niteni.app.data.local.entity.CategoryEntity

object NiteniDatabaseSeeder {

    fun defaultCategories(): List<CategoryEntity> = emptyList()

    @Suppress("UNUSED_PARAMETER")
    suspend fun seedIfEmpty(database: NiteniDatabase) {
        // Aplikasi dimulai dalam kondisi bersih tanpa data contoh atau template kategori.
    }
}
