package com.seporsi.app.core.util

object Validators {

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun required(v: String, label: String): String? {
        return if (v.trim().isEmpty()) "$label wajib diisi" else null
    }

    fun email(v: String): String? {
        val trimmed = v.trim()
        if (trimmed.isEmpty()) return "Email wajib diisi"
        if (!emailRegex.matches(trimmed)) return "Format email belum benar"
        return null
    }

    fun password(v: String): String? {
        if (v.isEmpty()) return "Password wajib diisi"
        if (v.length < 8) return "Password minimal 8 karakter"
        return null
    }

    fun passwordConfirmation(password: String, confirmation: String): String? {
        if (confirmation.isEmpty()) return "Ulangi password wajib diisi"
        if (password != confirmation) return "Konfirmasi password tidak sama"
        return null
    }
}
