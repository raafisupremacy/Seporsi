package com.seporsi.app.core.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

// Menampilkan "5000" sebagai "5.000" di kolom isian tanpa mengubah nilai yang disimpan.
// OffsetMapping menjaga posisi kursor tetap benar walaupun ada titik tambahan.
class ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = Rupiah.groupDigits(text.text)

        val mapping = object : OffsetMapping {
            // Posisi di angka asli -> posisi di teks bertitik.
            override fun originalToTransformed(offset: Int): Int {
                var digitsSeen = 0
                formatted.forEachIndexed { index, char ->
                    if (digitsSeen == offset) return index
                    if (char.isDigit()) digitsSeen++
                }
                return formatted.length
            }

            // Posisi di teks bertitik -> posisi di angka asli (hitung angkanya saja).
            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset).count { it.isDigit() }
        }

        return TransformedText(AnnotatedString(formatted), mapping)
    }
}
