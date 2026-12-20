package com.seporsi.app.feature.orders

object PaymentCalculator {

    fun change(total: Long, amount: Long): Long? {
        return if (amount < total) null else amount - total
    }

    fun quickAmounts(total: Long): List<Long> {
        if (total <= 0L) return listOf(0L)
        val next50k = ((total / 50_000L) + 1) * 50_000L
        val next100k = ((total / 100_000L) + 1) * 100_000L
        return listOf(total, next50k, next100k).distinct()
    }
}
