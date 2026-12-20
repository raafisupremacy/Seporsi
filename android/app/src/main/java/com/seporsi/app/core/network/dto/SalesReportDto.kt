package com.seporsi.app.core.network.dto

import com.google.gson.annotations.SerializedName

data class TopProductDto(
    @SerializedName("product_id")
    val productId: Long,
    val name: String,
    val quantity: Int,
    val revenue: Long,
)

data class PaymentMethodSummaryDto(
    val cash: Long = 0,
    val qris: Long = 0,
    val transfer: Long = 0,
)

data class ChartPointDto(
    val label: String,
    val revenue: Long,
)

data class SalesReportDto(
    val period: String,
    @SerializedName("start_date")
    val startDate: String,
    @SerializedName("end_date")
    val endDate: String,
    @SerializedName("total_revenue")
    val totalRevenue: Long = 0,
    @SerializedName("orders_completed")
    val ordersCompleted: Int = 0,
    @SerializedName("orders_cancelled")
    val ordersCancelled: Int = 0,
    @SerializedName("top_products")
    val topProducts: List<TopProductDto> = emptyList(),
    @SerializedName("by_payment_method")
    val byPaymentMethod: PaymentMethodSummaryDto = PaymentMethodSummaryDto(),
    val chart: List<ChartPointDto> = emptyList(),
)
