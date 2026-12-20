package com.seporsi.app.core.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.Locale

object DateFormat {

    private val jakartaZone = ZoneId.of("Asia/Jakarta")

    fun time(iso: String): String {
        return try {
            val dt = OffsetDateTime.parse(iso).atZoneSameInstant(jakartaZone)
            String.format(Locale.US, "%02d.%02d", dt.hour, dt.minute)
        } catch (_: Exception) {
            iso
        }
    }

    fun date(iso: String): String {
        return try {
            val dt = OffsetDateTime.parse(iso).atZoneSameInstant(jakartaZone)
            formatLocalDate(dt.toLocalDate())
        } catch (_: Exception) {
            iso
        }
    }

    fun dateOnly(yyyyMmDd: String): String {
        return try {
            val localDate = LocalDate.parse(yyyyMmDd)
            formatLocalDate(localDate)
        } catch (_: Exception) {
            yyyyMmDd
        }
    }

    private fun formatLocalDate(date: LocalDate): String {
        val dayName = when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> "Sen"
            DayOfWeek.TUESDAY -> "Sel"
            DayOfWeek.WEDNESDAY -> "Rab"
            DayOfWeek.THURSDAY -> "Kam"
            DayOfWeek.FRIDAY -> "Jum"
            DayOfWeek.SATURDAY -> "Sab"
            DayOfWeek.SUNDAY -> "Min"
        }
        val monthName = when (date.month) {
            Month.JANUARY -> "Jan"
            Month.FEBRUARY -> "Feb"
            Month.MARCH -> "Mar"
            Month.APRIL -> "Apr"
            Month.MAY -> "Mei"
            Month.JUNE -> "Jun"
            Month.JULY -> "Jul"
            Month.AUGUST -> "Agu"
            Month.SEPTEMBER -> "Sep"
            Month.OCTOBER -> "Okt"
            Month.NOVEMBER -> "Nov"
            Month.DECEMBER -> "Des"
        }
        return "$dayName, ${date.dayOfMonth} $monthName ${date.year}"
    }
}
