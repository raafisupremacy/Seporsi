package com.seporsi.app.core.network.dto

import com.google.gson.annotations.SerializedName

data class ProductCategoryDto(
    val id: Long,
    val name: String,
)

data class ProductDto(
    val id: Long,
    @SerializedName("category_id")
    val categoryId: Long,
    val category: ProductCategoryDto? = null,
    val name: String,
    val price: Long,
    val description: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("is_available")
    val isAvailable: Boolean = true,
)

data class AvailabilityRequestDto(
    @SerializedName("is_available")
    val isAvailable: Boolean,
)
