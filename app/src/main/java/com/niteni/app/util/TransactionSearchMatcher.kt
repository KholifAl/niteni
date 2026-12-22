package com.niteni.app.util

import com.niteni.app.data.local.entity.TransactionWithCategory

object TransactionSearchMatcher {

    fun matches(item: TransactionWithCategory, rawQuery: String): Boolean {
        val query = rawQuery.trim()
        if (query.isEmpty()) return true

        val tx = item.transaction
        if (tx.title.contains(query, ignoreCase = true)) return true
        if (tx.note.contains(query, ignoreCase = true)) return true
        if (item.category?.name?.contains(query, ignoreCase = true) == true) return true

        val digitsOnly = query.filter { it.isDigit() }
        if (digitsOnly.isNotEmpty()) {
            if (tx.amount.toString().contains(digitsOnly)) return true
            if (CurrencyFormatter.formatThousands(tx.amount).contains(query, ignoreCase = true)) return true
        }

        return false
    }
}
