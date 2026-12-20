package com.seporsi.app.feature.menu

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.ApiService
import com.seporsi.app.core.network.dto.AvailabilityRequestDto
import com.seporsi.app.core.network.dto.ProductDto
import com.seporsi.app.core.network.safeApiCall
import com.seporsi.app.core.network.safeApiCallUnit
import com.seporsi.app.core.util.Rupiah
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

data class MenuForm(
    val name: String,
    val price: String,
    val categoryId: Long?,
    val description: String,
    val isAvailable: Boolean,
)

interface MenuRepository {
    suspend fun list(
        search: String? = null,
        categoryId: Long? = null,
        availableOnly: Boolean = false,
    ): ApiResult<List<ProductDto>>
    suspend fun get(id: Long): ApiResult<ProductDto>
    suspend fun setAvailability(id: Long, available: Boolean): ApiResult<ProductDto>
    suspend fun save(id: Long?, form: MenuForm, image: File?): ApiResult<ProductDto>
    suspend fun delete(id: Long): ApiResult<Unit>
}

class NetworkMenuRepository(
    private val api: ApiService,
) : MenuRepository {

    private val plainText = "text/plain".toMediaType()

    override suspend fun list(
        search: String?,
        categoryId: Long?,
        availableOnly: Boolean,
    ): ApiResult<List<ProductDto>> {
        return safeApiCall {
            api.getProducts(
                search = search?.takeIf { it.isNotBlank() },
                categoryId = categoryId,
                available = if (availableOnly) 1 else null,
            )
        }
    }

    override suspend fun get(id: Long): ApiResult<ProductDto> {
        return safeApiCall { api.getProduct(id) }
    }

    override suspend fun setAvailability(id: Long, available: Boolean): ApiResult<ProductDto> {
        return safeApiCall {
            api.updateProductAvailability(id, AvailabilityRequestDto(isAvailable = available))
        }
    }

    override suspend fun save(id: Long?, form: MenuForm, image: File?): ApiResult<ProductDto> {
        val parsedPrice = Rupiah.parse(form.price)?.toString() ?: form.price.trim()
        val nameBody = form.name.trim().toRequestBody(plainText)
        val priceBody = parsedPrice.toRequestBody(plainText)
        val categoryBody = (form.categoryId?.toString() ?: "").toRequestBody(plainText)
        val descriptionBody = form.description.trim().toRequestBody(plainText)
        val availableBody = (if (form.isAvailable) "1" else "0").toRequestBody(plainText)

        val imagePart = image?.let { file ->
            val mediaType = when (file.extension.lowercase()) {
                "png" -> "image/png"
                "webp" -> "image/webp"
                else -> "image/jpeg"
            }.toMediaType()
            MultipartBody.Part.createFormData("image", file.name, file.asRequestBody(mediaType))
        }

        return if (id == null) {
            safeApiCall {
                api.createProduct(
                    name = nameBody,
                    price = priceBody,
                    categoryId = categoryBody,
                    description = descriptionBody,
                    isAvailable = availableBody,
                    image = imagePart,
                )
            }
        } else {
            val methodBody = "PUT".toRequestBody(plainText)
            safeApiCall {
                api.updateProduct(
                    id = id,
                    method = methodBody,
                    name = nameBody,
                    price = priceBody,
                    categoryId = categoryBody,
                    description = descriptionBody,
                    isAvailable = availableBody,
                    image = imagePart,
                )
            }
        }
    }

    override suspend fun delete(id: Long): ApiResult<Unit> {
        return safeApiCallUnit { api.deleteProduct(id) }
    }
}
