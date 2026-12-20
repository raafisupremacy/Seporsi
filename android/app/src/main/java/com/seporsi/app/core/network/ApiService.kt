package com.seporsi.app.core.network

import com.seporsi.app.core.network.dto.AvailabilityRequestDto
import com.seporsi.app.core.network.dto.CategoryDto
import com.seporsi.app.core.network.dto.CategoryRequestDto
import com.seporsi.app.core.network.dto.DashboardDto
import com.seporsi.app.core.network.dto.LoginDto
import com.seporsi.app.core.network.dto.LoginRequestDto
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.network.dto.OrderRequestDto
import com.seporsi.app.core.network.dto.ProductDto
import com.seporsi.app.core.network.dto.RegisterRequestDto
import com.seporsi.app.core.network.dto.SalesReportDto
import com.seporsi.app.core.network.dto.TransactionRequestDto
import com.seporsi.app.core.network.dto.UpdateStatusRequestDto
import com.seporsi.app.core.network.dto.UpdateUserRoleRequestDto
import com.seporsi.app.core.network.dto.UserDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("register")
    suspend fun register(@Body body: RegisterRequestDto): Response<ApiEnvelope<UserDto>>

    @POST("login")
    suspend fun login(@Body body: LoginRequestDto): Response<ApiEnvelope<LoginDto>>

    @POST("logout")
    suspend fun logout(): Response<ApiEnvelope<Any?>>

    @GET("dashboard")
    suspend fun getDashboard(): Response<ApiEnvelope<DashboardDto>>

    @GET("categories")
    suspend fun getCategories(): Response<ApiEnvelope<List<CategoryDto>>>

    @POST("categories")
    suspend fun createCategory(@Body body: CategoryRequestDto): Response<ApiEnvelope<CategoryDto>>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: Long,
        @Body body: CategoryRequestDto,
    ): Response<ApiEnvelope<CategoryDto>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Long): Response<ApiEnvelope<Any?>>

    @GET("products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Long? = null,
        @Query("available") available: Int? = null,
    ): Response<ApiEnvelope<List<ProductDto>>>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Long): Response<ApiEnvelope<ProductDto>>

    @Multipart
    @POST("products")
    suspend fun createProduct(
        @Part("name") name: RequestBody,
        @Part("price") price: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("is_available") isAvailable: RequestBody,
        @Part image: MultipartBody.Part?,
    ): Response<ApiEnvelope<ProductDto>>

    @Multipart
    @POST("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @Part("_method") method: RequestBody,
        @Part("name") name: RequestBody,
        @Part("price") price: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("description") description: RequestBody?,
        @Part("is_available") isAvailable: RequestBody,
        @Part image: MultipartBody.Part?,
    ): Response<ApiEnvelope<ProductDto>>

    @PUT("products/{id}/availability")
    suspend fun updateProductAvailability(
        @Path("id") id: Long,
        @Body body: AvailabilityRequestDto,
    ): Response<ApiEnvelope<ProductDto>>

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: Long): Response<ApiEnvelope<Any?>>

    @GET("orders")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null,
        @Query("date") date: String? = null,
    ): Response<ApiEnvelope<List<OrderDto>>>

    @GET("orders/{id}")
    suspend fun getOrder(@Path("id") id: Long): Response<ApiEnvelope<OrderDto>>

    @POST("orders")
    suspend fun createOrder(@Body body: OrderRequestDto): Response<ApiEnvelope<OrderDto>>

    @PUT("orders/{id}")
    suspend fun updateOrder(
        @Path("id") id: Long,
        @Body body: OrderRequestDto,
    ): Response<ApiEnvelope<OrderDto>>

    @PUT("orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: Long,
        @Body body: UpdateStatusRequestDto,
    ): Response<ApiEnvelope<OrderDto>>

    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Long): Response<ApiEnvelope<Any?>>

    @POST("orders/{id}/transaction")
    suspend fun createTransaction(
        @Path("id") id: Long,
        @Body body: TransactionRequestDto,
    ): Response<ApiEnvelope<OrderDto>>

    @GET("reports/sales")
    suspend fun getSalesReport(
        @Query("period") period: String,
        @Query("date") date: String? = null,
    ): Response<ApiEnvelope<SalesReportDto>>

    @GET("users")
    suspend fun getUsers(): Response<ApiEnvelope<List<UserDto>>>

    @PUT("users/{id}")
    suspend fun updateUserRole(
        @Path("id") id: Long,
        @Body body: UpdateUserRoleRequestDto,
    ): Response<ApiEnvelope<UserDto>>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: Long): Response<ApiEnvelope<Any?>>
}
