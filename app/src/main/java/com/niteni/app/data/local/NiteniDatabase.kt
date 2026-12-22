package com.niteni.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.niteni.app.data.local.dao.CategoryDao
import com.niteni.app.data.local.dao.TransactionDao
import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionEntity

@Database(
    entities = [CategoryEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(NiteniConverters::class)
abstract class NiteniDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: NiteniDatabase? = null

        fun getInstance(context: Context): NiteniDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NiteniDatabase::class.java,
                    "niteni_finance.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
