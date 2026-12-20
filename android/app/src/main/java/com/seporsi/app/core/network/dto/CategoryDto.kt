package com.seporsi.app.core.network.dto

import com.google.gson.annotations.SerializedName

data class CategoryDto(
    val id: Long,
    val name: String,
    @SerializedName("products_count")
    val productsCount: Int = 0,
)

data class CategoryRequestDto(
    val name: String,
)
