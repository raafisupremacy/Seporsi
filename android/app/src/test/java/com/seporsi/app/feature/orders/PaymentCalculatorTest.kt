package com.seporsi.app.feature.orders

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaymentCalculatorTest {

    @Test
    fun change_and_quick_amounts() {
        assertEquals(20000L, PaymentCalculator.change(30000, 50000))
        assertEquals(0L, PaymentCalculator.change(30000, 30000))
        assertNull(PaymentCalculator.change(30000, 20000))
        assertEquals(listOf(30000L, 50000L, 100000L), PaymentCalculator.quickAmounts(30000))
        assertEquals(listOf(50000L, 100000L), PaymentCalculator.quickAmounts(50000))
    }
}
