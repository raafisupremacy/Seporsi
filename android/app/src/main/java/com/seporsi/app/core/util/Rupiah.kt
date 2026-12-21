package com.seporsi.app.core.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

object Rupiah {

    private val symbols = DecimalFormatSymbols().apply {
        groupingSeparator = '.'
    }

    fun format(value: Long): String {
        val formatter = DecimalFormat("#,###", symbols)
        return if (value < 0) {
            "-Rp${formatter.format(-value)}"
        } else {
            "Rp${formatter.format(value)}"
        }
    }

    fun parse(input: String): Long? {
        val cleaned = input
            .trim()
            .removePrefix("Rp")
            .removePrefix("rp")
            .removePrefix("RP")
            .replace(" ", "")
            .replace(".", "")

        if (cleaned.isEmpty() || !cleaned.all { it.isDigit() }) {
            return null
        }

        return cleaned.toLongOrNull()
    }

    // "5000" -> "5.000". Dipakai untuk tampilan saat mengetik nominal; isinya tetap angka saja.
    fun groupDigits(digits: String): String =
        digits.reversed().chunked(3).joinToString(".").reversed()
}
