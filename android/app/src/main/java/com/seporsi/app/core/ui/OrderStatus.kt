package com.seporsi.app.core.ui

import androidx.compose.ui.graphics.Color
import com.seporsi.app.core.ui.theme.Abu100
import com.seporsi.app.core.ui.theme.Abu700
import com.seporsi.app.core.ui.theme.Biru100
import com.seporsi.app.core.ui.theme.Biru800
import com.seporsi.app.core.ui.theme.Hijau100
import com.seporsi.app.core.ui.theme.Hijau800
import com.seporsi.app.core.ui.theme.Kunyit100
import com.seporsi.app.core.ui.theme.Kunyit900
import com.seporsi.app.core.ui.theme.Merah100
import com.seporsi.app.core.ui.theme.Merah700

enum class OrderStatus(
    val api: String,
    val label: String,
    val containerColor: Color,
    val contentColor: Color,
) {
    PENDING("pending", "Menunggu", Kunyit100, Kunyit900),
    PROCESSING("processing", "Diproses", Biru100, Biru800),
    READY("ready", "Siap diambil", Hijau100, Hijau800),
    COMPLETED("completed", "Selesai", Abu100, Abu700),
    CANCELLED("cancelled", "Dibatalkan", Merah100, Merah700);

    companion object {
        fun from(api: String): OrderStatus {
            return entries.firstOrNull { it.api == api } ?: PENDING
        }
    }
}
