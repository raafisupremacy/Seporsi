package com.seporsi.app.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class OrderStatusTest {

    @Test
    fun status_labels() {
        assertEquals("Menunggu", OrderStatus.from("pending").label)
        assertEquals("Diproses", OrderStatus.from("processing").label)
        assertEquals("Siap diambil", OrderStatus.from("ready").label)
        assertEquals("Selesai", OrderStatus.from("completed").label)
        assertEquals("Dibatalkan", OrderStatus.from("cancelled").label)
    }
}
