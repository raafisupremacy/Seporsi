package com.seporsi.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RupiahTest {

    @Test
    fun format_uses_dot_thousands_without_space() {
        assertEquals("Rp15.000", Rupiah.format(15000))
        assertEquals("Rp1.245.000", Rupiah.format(1245000))
        assertEquals("Rp0", Rupiah.format(0))
    }

    @Test
    fun parse_accepts_dots_and_prefix() {
        assertEquals(50000L, Rupiah.parse("50.000"))
        assertEquals(50000L, Rupiah.parse("Rp 50.000"))
        assertNull(Rupiah.parse(""))
        assertNull(Rupiah.parse("abc"))
    }
}
