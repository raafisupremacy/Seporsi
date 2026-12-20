package com.seporsi.app.core.network.dto

import com.google.gson.annotations.SerializedName

data class OrderCustomerDto(
    val id: Long,
    val name: String,
    val phone: String? = null,
)

data class OrderUserDto(
    val id: Long,
    val name: String,
)

data class OrderItemDto(
    val id: Long,
    @SerializedName("product_id")
    val productId: Long,
    @SerializedName("product_name")
    val productName: String,
    val quantity: Int,
    val price: Long,
    val subtotal: Long,
)

data class TransactionDto(
    @SerializedName("payment_method")
    val paymentMethod: String,
    val amount: Long,
    val change: Long,
    @SerializedName("payment_status")
    val paymentStatus: String,
    @SerializedName("paid_at")
    val paidAt: String,
)

data class OrderDto(
    val id: Long,
    @SerializedName("order_date")
    val orderDate: String,
    val status: String,
    val total: Long,
    val notes: String? = null,
    val customer: OrderCustomerDto? = null,
    val user: OrderUserDto? = null,
    val items: List<OrderItemDto> = emptyList(),
    @SerializedName("total_quantity")
    val totalQuantity: Int = 0,
    val transaction: TransactionDto? = null,
)

data class OrderItemRequestDto(
    @SerializedName("product_id")
    val productId: Long,
    val quantity: Int,
)

data class OrderRequestDto(
    @SerializedName("customer_name")
    val customerName: String? = null,
    @SerializedName("customer_phone")
    val customerPhone: String? = null,
    val notes: String? = null,
    val items: List<OrderItemRequestDto>,
)

data class UpdateStatusRequestDto(
    val status: String,
)

data class TransactionRequestDto(
    @SerializedName("payment_method")
    val paymentMethod: String,
    val amount: Long,
)
