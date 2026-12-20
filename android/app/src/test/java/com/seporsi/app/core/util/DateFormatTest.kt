package com.seporsi.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DateFormatTest {

    @Test
    fun date_and_time_in_indonesian() {
        assertEquals("12.40", DateFormat.time("2026-12-19T12:40:00+07:00"))
        assertEquals("Sab, 19 Des 2026", DateFormat.date("2026-12-19T12:40:00+07:00"))
        assertEquals("Sab, 19 Des 2026", DateFormat.dateOnly("2026-12-19"))
    }
}
