package com.seporsi.app.core.network.dto

import com.google.gson.annotations.SerializedName

data class StatusCountsDto(
    val pending: Int = 0,
    val processing: Int = 0,
    val ready: Int = 0,
)

data class DashboardDto(
    val date: String,
    @SerializedName("orders_today")
    val ordersToday: Int = 0,
    @SerializedName("completed_today")
    val completedToday: Int = 0,
    @SerializedName("cancelled_today")
    val cancelledToday: Int = 0,
    @SerializedName("status_counts")
    val statusCounts: StatusCountsDto = StatusCountsDto(),
    @SerializedName("sales_today")
    val salesToday: Long? = null,
    @SerializedName("active_orders")
    val activeOrders: List<OrderDto> = emptyList(),
)
