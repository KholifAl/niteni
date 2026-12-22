package com.niteni.app.data.local

import androidx.room.TypeConverter
import com.niteni.app.data.local.entity.TransactionType

class NiteniConverters {

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return runCatching { TransactionType.valueOf(value) }
            .getOrDefault(TransactionType.EXPENSE)
    }
}
