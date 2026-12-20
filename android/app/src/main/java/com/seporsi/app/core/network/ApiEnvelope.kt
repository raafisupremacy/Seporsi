package com.seporsi.app.core.network

data class ApiEnvelope<T>(
    val status: String = "",
    val message: String = "",
    val data: T? = null,
    val errors: Map<String, List<String>>? = null,
)
