package com.niteni.app.data.local

import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.util.DateMetricsCalculator
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

object NiteniDatabaseSeeder {

    private val seedMutex = Mutex()

    fun defaultCategories(): List<CategoryEntity> = listOf(
        CategoryEntity(name = "Makan", type = TransactionType.EXPENSE, colorHex = "#FFE0D6", iconName = "utensils"),
        CategoryEntity(name = "Jajan", type = TransactionType.EXPENSE, colorHex = "#FFF0C2", iconName = "coffee"),
        CategoryEntity(name = "Transportasi", type = TransactionType.EXPENSE, colorHex = "#D6ECFF", iconName = "car"),
        CategoryEntity(name = "Belanja", type = TransactionType.EXPENSE, colorHex = "#E8DCFF", iconName = "bag"),
        CategoryEntity(name = "Tagihan", type = TransactionType.EXPENSE, colorHex = "#D2F6F0", iconName = "bolt"),
        CategoryEntity(name = "Gaji", type = TransactionType.INCOME, colorHex = "#DCFCE7", iconName = "wallet"),
        CategoryEntity(name = "Freelance", type = TransactionType.INCOME, colorHex = "#E4F7C5", iconName = "briefcase")
    )

    suspend fun seedIfEmpty(database: NiteniDatabase) {
        seedMutex.withLock {
            val categoryDao = database.categoryDao()
            val transactionDao = database.transactionDao()

            if (categoryDao.countCategories() > 0 || transactionDao.countTransactions() > 0) {
                return
            }

            val seedCategories = defaultCategories()

            val insertedIds = categoryDao.insertAll(seedCategories)
            val makanId = insertedIds[0]
            val jajanId = insertedIds[1]
            val transportId = insertedIds[2]
            val belanjaId = insertedIds[3]
            val tagihanId = insertedIds[4]
            val gajiId = insertedIds[5]
            val freelanceId = insertedIds[6]

            val today = LocalDate.now()
            fun dayInCurrentMonth(daysAgo: Int): Long {
                val targetDay = (today.dayOfMonth - daysAgo).coerceAtLeast(1)
                val date = today.withDayOfMonth(targetDay)
                return DateMetricsCalculator.localDateToSafeMillis(date)
            }

            val firstDayMillis = DateMetricsCalculator.localDateToSafeMillis(today.withDayOfMonth(1))

            val seedTransactions = listOf(
                TransactionEntity(
                    title = "Gaji bulanan",
                    amount = 7_500_000L,
                    type = TransactionType.INCOME,
                    categoryId = gajiId,
                    dateMillis = firstDayMillis,
                    note = "Transfer rutin bulanan"
                ),
                TransactionEntity(
                    title = "Proyek desain UI",
                    amount = 1_850_000L,
                    type = TransactionType.INCOME,
                    categoryId = freelanceId,
                    dateMillis = dayInCurrentMonth(4),
                    note = "Pelunasan desain aplikasi"
                ),
                TransactionEntity(
                    title = "Jajan air mineral",
                    amount = 5_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = jajanId,
                    dateMillis = dayInCurrentMonth(0),
                    note = "Minimarket dekat kantor"
                ),
                TransactionEntity(
                    title = "Kopi susu gula aren",
                    amount = 22_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = jajanId,
                    dateMillis = dayInCurrentMonth(0),
                    note = "Kopi sore"
                ),
                TransactionEntity(
                    title = "Makan siang warteg",
                    amount = 18_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = makanId,
                    dateMillis = dayInCurrentMonth(0),
                    note = "Nasi, orek tempe, sayur"
                ),
                TransactionEntity(
                    title = "Ojol ke kantor",
                    amount = 24_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = transportId,
                    dateMillis = dayInCurrentMonth(1),
                    note = "Perjalanan pagi"
                ),
                TransactionEntity(
                    title = "Makan malam nasi goreng",
                    amount = 28_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = makanId,
                    dateMillis = dayInCurrentMonth(1),
                    note = ""
                ),
                TransactionEntity(
                    title = "Belanja kebutuhan dapur",
                    amount = 165_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = belanjaId,
                    dateMillis = dayInCurrentMonth(2),
                    note = "Beras, telur, minyak, buah"
                ),
                TransactionEntity(
                    title = "Bayar internet bulanan",
                    amount = 320_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = tagihanId,
                    dateMillis = dayInCurrentMonth(3),
                    note = "WiFi rumah"
                ),
                TransactionEntity(
                    title = "Es teh & gorengan sore",
                    amount = 14_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = jajanId,
                    dateMillis = dayInCurrentMonth(5),
                    note = ""
                )
            )

            transactionDao.insertAll(seedTransactions)
        }
    }
}
