package com.seporsi.app.core.network

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

private val errorGson = Gson()

suspend fun <T> safeApiCall(call: suspend () -> Response<ApiEnvelope<T>>): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.data != null) {
                ApiResult.Success(data = body.data, message = body.message)
            } else {
                ApiResult.Failure(
                    code = response.code(),
                    message = body?.message?.takeIf { it.isNotBlank() } ?: "Terjadi kesalahan pada server",
                )
            }
        } else {
            parseErrorResponse(response.code(), response.errorBody()?.string())
        }
    } catch (e: CancellationException) {
        // Request yang sengaja dibatalkan (misalnya pencarian baru) bukan kegagalan server.
        throw e
    } catch (_: IOException) {
        ApiResult.Failure(code = 0, message = "Server tidak dapat dihubungi")
    } catch (_: Exception) {
        ApiResult.Failure(code = 500, message = "Terjadi kesalahan pada server")
    }
}

suspend fun safeApiCallUnit(call: suspend () -> Response<ApiEnvelope<Any?>>): ApiResult<Unit> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            ApiResult.Success(data = Unit, message = body?.message ?: "Berhasil")
        } else {
            parseErrorResponse(response.code(), response.errorBody()?.string())
        }
    } catch (e: CancellationException) {
        // Request yang sengaja dibatalkan (misalnya pencarian baru) bukan kegagalan server.
        throw e
    } catch (_: IOException) {
        ApiResult.Failure(code = 0, message = "Server tidak dapat dihubungi")
    } catch (_: Exception) {
        ApiResult.Failure(code = 500, message = "Terjadi kesalahan pada server")
    }
}

private fun parseErrorResponse(code: Int, rawBody: String?): ApiResult.Failure {
    if (!rawBody.isNullOrBlank()) {
        try {
            val type = object : TypeToken<ApiEnvelope<Any?>>() {}.type
            val envelope: ApiEnvelope<Any?>? = errorGson.fromJson(rawBody, type)
            if (envelope != null && envelope.message.isNotBlank()) {
                return ApiResult.Failure(
                    code = code,
                    message = envelope.message,
                    fieldErrors = envelope.errors ?: emptyMap(),
                )
            }
        } catch (_: JsonSyntaxException) {
            // Fall back to default message below when server returns non-JSON body.
        }
    }

    val fallbackMessage = when (code) {
        401 -> "Sesi berakhir, silakan masuk lagi"
        403 -> "Anda tidak punya akses ke fitur ini"
        404 -> "Data tidak ditemukan"
        422 -> "Data yang dikirim belum valid"
        else -> "Terjadi kesalahan pada server"
    }

    return ApiResult.Failure(code = code, message = fallbackMessage)
}
