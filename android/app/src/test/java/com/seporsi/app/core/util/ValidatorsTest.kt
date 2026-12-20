package com.seporsi.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test
    fun validators_messages() {
        assertEquals("Format email belum benar", Validators.email("andi@seporsi"))
        assertNull(Validators.email("andi@seporsi.test"))
        assertEquals("Email wajib diisi", Validators.email(""))
        assertEquals("Password minimal 8 karakter", Validators.password("1234567"))
        assertNull(Validators.password("12345678"))
        assertEquals("Nama wajib diisi", Validators.required("   ", "Nama"))
        assertNull(Validators.required("Andi", "Nama"))
    }
}
