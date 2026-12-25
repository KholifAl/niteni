package com.niteni.app.data.repository

import androidx.room.withTransaction
import com.niteni.app.data.local.NiteniDatabase
import com.niteni.app.data.local.NiteniDatabaseSeeder
import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.util.BackupCategoryRecord
import com.niteni.app.util.BackupTransactionRecord
import com.niteni.app.util.CategoryCatalog
import com.niteni.app.util.NiteniBackupPayload
import kotlinx.coroutines.flow.Flow

class NiteniRepository(
    private val database: NiteniDatabase
) {
    private val categoryDao = database.categoryDao()
    private val transactionDao = database.transactionDao()

    suspend fun ensureSeeded() {
        NiteniDatabaseSeeder.seedIfEmpty(database)
    }

    fun observeAllCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAllCategories()

    fun observeCategoryById(id: Long): Flow<CategoryEntity?> = categoryDao.observeCategoryById(id)

    fun observeTransactionsInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<TransactionWithCategory>> = transactionDao.observeByDateRange(startMillis, endMillis)

    fun observeCategoryTransactionsInRange(
        categoryId: Long,
        startMillis: Long,
        endMillis: Long
    ): Flow<List<TransactionWithCategory>> =
        transactionDao.observeByCategoryAndDateRange(categoryId, startMillis, endMillis)

    fun observeAllTransactions(): Flow<List<TransactionWithCategory>> =
        transactionDao.observeAllTransactions()

    suspend fun saveTransactionWithSmartCategory(
        editingTransactionId: Long?,
        title: String,
        amount: Long,
        type: TransactionType,
        categoryNameInput: String,
        dateMillis: Long,
        note: String
    ) {
        val cleanTitle = title.trim().ifBlank {
            if (type == TransactionType.EXPENSE) "Pengeluaran" else "Pemasukan"
        }
        val cleanCategoryName = categoryNameInput.trim().ifBlank { "Lainnya" }

        val existingCategory = categoryDao.findByNameIgnoreCase(cleanCategoryName, type)
        val resolvedCategoryId = if (existingCategory != null) {
            existingCategory.id
        } else {
            val allHexes = categoryDao.getAllCategoriesOnce().map { it.colorHex }
            val newCategory = CategoryEntity(
                name = cleanCategoryName.replaceFirstChar { ch ->
                    if (ch.isLowerCase()) ch.titlecase() else ch.toString()
                },
                type = type,
                colorHex = CategoryCatalog.pickNextPastelHex(allHexes, type),
                iconName = CategoryCatalog.inferIconForCategoryName(cleanCategoryName, type)
            )
            categoryDao.insert(newCategory)
        }

        val entity = TransactionEntity(
            id = editingTransactionId ?: 0L,
            title = cleanTitle,
            amount = amount,
            type = type,
            categoryId = resolvedCategoryId,
            dateMillis = dateMillis,
            note = note.trim()
        )

        if (editingTransactionId != null && editingTransactionId > 0L) {
            transactionDao.update(entity)
        } else {
            transactionDao.insert(entity)
        }
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }

    suspend fun createCategory(
        name: String,
        type: TransactionType,
        colorHex: String,
        iconName: String
    ): Boolean {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return false
        val existing = categoryDao.findByNameIgnoreCase(cleanName, type)
        if (existing != null) return false
        categoryDao.insert(
            CategoryEntity(
                name = cleanName,
                type = type,
                colorHex = colorHex,
                iconName = iconName
            )
        )
        return true
    }

    suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.update(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        categoryDao.delete(category)
    }

    suspend fun buildBackupPayload(userName: String): NiteniBackupPayload {
        val categories = categoryDao.getAllCategoriesOnce().map { cat ->
            BackupCategoryRecord(
                id = cat.id,
                name = cat.name,
                type = cat.type,
                colorHex = cat.colorHex,
                iconName = cat.iconName
            )
        }
        val transactions = transactionDao.getAllTransactionsOnce().map { tx ->
            BackupTransactionRecord(
                id = tx.id,
                title = tx.title,
                amount = tx.amount,
                type = tx.type,
                categoryId = tx.categoryId,
                dateMillis = tx.dateMillis,
                note = tx.note
            )
        }
        return NiteniBackupPayload(
            schemaVersion = 1,
            exportedAtMillis = System.currentTimeMillis(),
            userName = userName,
            categories = categories,
            transactions = transactions
        )
    }

    suspend fun restoreFromBackup(payload: NiteniBackupPayload) {
        database.withTransaction {
            transactionDao.deleteAll()
            categoryDao.deleteAll()

            val idMap = HashMap<Long, Long>(payload.categories.size)
            for (cat in payload.categories) {
                val newId = categoryDao.insert(
                    CategoryEntity(
                        id = 0L,
                        name = cat.name,
                        type = cat.type,
                        colorHex = cat.colorHex,
                        iconName = cat.iconName
                    )
                )
                idMap[cat.id] = newId
            }

            if (payload.transactions.isNotEmpty()) {
                val restoredTransactions = payload.transactions.map { tx ->
                    TransactionEntity(
                        id = 0L,
                        title = tx.title,
                        amount = tx.amount,
                        type = tx.type,
                        categoryId = tx.categoryId?.let { idMap[it] },
                        dateMillis = tx.dateMillis,
                        note = tx.note
                    )
                }
                transactionDao.insertAll(restoredTransactions)
            }
        }
    }

    suspend fun deleteAllData(restoreDefaultCategories: Boolean = false) {
        database.withTransaction {
            transactionDao.deleteAll()
            categoryDao.deleteAll()
            if (restoreDefaultCategories) {
                categoryDao.insertAll(NiteniDatabaseSeeder.defaultCategories())
            }
        }
    }
}
