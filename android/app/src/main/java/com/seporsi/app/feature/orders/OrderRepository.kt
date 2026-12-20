package com.seporsi.app.feature.orders

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.ApiService
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.network.dto.OrderItemRequestDto
import com.seporsi.app.core.network.dto.OrderRequestDto
import com.seporsi.app.core.network.dto.TransactionRequestDto
import com.seporsi.app.core.network.dto.UpdateStatusRequestDto
import com.seporsi.app.core.network.safeApiCall
import com.seporsi.app.core.network.safeApiCallUnit

data class OrderItemBody(
    val productId: Long,
    val quantity: Int,
)

data class OrderBody(
    val customerName: String?,
    val customerPhone: String?,
    val notes: String?,
    val items: List<OrderItemBody>,
)

interface OrderRepository {
    suspend fun list(status: String? = null, search: String? = null, date: String? = null): ApiResult<List<OrderDto>>
    suspend fun get(id: Long): ApiResult<OrderDto>
    suspend fun create(body: OrderBody): ApiResult<OrderDto>
    suspend fun update(id: Long, body: OrderBody): ApiResult<OrderDto>
    suspend fun updateStatus(id: Long, status: String): ApiResult<OrderDto>
    suspend fun delete(id: Long): ApiResult<Unit>
    suspend fun pay(id: Long, method: String, amount: Long): ApiResult<OrderDto>
}

class NetworkOrderRepository(
    private val api: ApiService,
) : OrderRepository {

    override suspend fun list(
        status: String?,
        search: String?,
        date: String?,
    ): ApiResult<List<OrderDto>> {
        return safeApiCall {
            api.getOrders(
                status = status?.takeIf { it.isNotBlank() },
                search = search?.takeIf { it.isNotBlank() },
                date = date?.takeIf { it.isNotBlank() },
            )
        }
    }

    override suspend fun get(id: Long): ApiResult<OrderDto> {
        return safeApiCall { api.getOrder(id) }
    }

    override suspend fun create(body: OrderBody): ApiResult<OrderDto> {
        return safeApiCall { api.createOrder(body.toDto()) }
    }

    override suspend fun update(id: Long, body: OrderBody): ApiResult<OrderDto> {
        return safeApiCall { api.updateOrder(id, body.toDto()) }
    }

    override suspend fun updateStatus(id: Long, status: String): ApiResult<OrderDto> {
        return safeApiCall { api.updateOrderStatus(id, UpdateStatusRequestDto(status)) }
    }

    override suspend fun delete(id: Long): ApiResult<Unit> {
        return safeApiCallUnit { api.deleteOrder(id) }
    }

    override suspend fun pay(id: Long, method: String, amount: Long): ApiResult<OrderDto> {
        return safeApiCall {
            api.createTransaction(id, TransactionRequestDto(paymentMethod = method, amount = amount))
        }
    }

    private fun OrderBody.toDto(): OrderRequestDto {
        return OrderRequestDto(
            customerName = customerName?.trim()?.takeIf { it.isNotEmpty() },
            customerPhone = customerPhone?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            items = items.map { OrderItemRequestDto(productId = it.productId, quantity = it.quantity) },
        )
    }
}
