package com.seporsi.app.core.network

import com.seporsi.app.core.network.dto.LoginRequestDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class SafeApiCallTest {

    private lateinit var server: MockWebServer
    private lateinit var api: ApiService
    private var currentToken: String? = null

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor { currentToken })
            .build()

        api = Retrofit.Builder()
            .baseUrl(server.url("/api/"))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun success_envelope_maps_to_success() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "status": "success",
                      "message": "Berhasil masuk",
                      "data": {
                        "token": "t",
                        "user": { "id": 1, "name": "Ibu Siti", "email": "pemilik@seporsi.test", "role": "owner" }
                      }
                    }
                    """.trimIndent()
                )
        )

        val result = safeApiCall { api.login(LoginRequestDto("pemilik@seporsi.test", "password")) }

        assertTrue(result is ApiResult.Success)
        val success = result as ApiResult.Success
        assertEquals("t", success.data.token)
        assertEquals("Berhasil masuk", success.message)
    }

    @Test
    fun validation_error_maps_field_errors() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(422)
                .setBody(
                    """
                    {
                      "status": "error",
                      "message": "Data yang dikirim belum valid",
                      "errors": { "price": ["Harga harus lebih dari 0"] }
                    }
                    """.trimIndent()
                )
        )

        val result = safeApiCall { api.login(LoginRequestDto("a", "b")) }

        assertTrue(result is ApiResult.Failure)
        val failure = result as ApiResult.Failure
        assertEquals(422, failure.code)
        assertEquals(listOf("Harga harus lebih dari 0"), failure.fieldErrors["price"])
    }

    @Test
    fun unauthorized_keeps_code_401() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"status":"error","message":"Sesi berakhir, silakan masuk lagi"}""")
        )

        val result = safeApiCall { api.getDashboard() }

        assertTrue(result is ApiResult.Failure)
        val failure = result as ApiResult.Failure
        assertEquals(401, failure.code)
        assertEquals("Sesi berakhir, silakan masuk lagi", failure.message)
    }

    @Test
    fun network_failure_maps_to_code_zero() = runTest {
        server.shutdown()

        val result = safeApiCall { api.getDashboard() }

        assertTrue(result is ApiResult.Failure)
        val failure = result as ApiResult.Failure
        assertEquals(0, failure.code)
        assertEquals("Server tidak dapat dihubungi", failure.message)
    }

    @Test
    fun non_json_error_body_falls_back() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setBody("<html><body>Server Error</body></html>")
        )

        val result = safeApiCall { api.getDashboard() }

        assertTrue(result is ApiResult.Failure)
        val failure = result as ApiResult.Failure
        assertEquals(500, failure.code)
        assertEquals("Terjadi kesalahan pada server", failure.message)
    }

    @Test
    fun auth_interceptor_adds_bearer_and_accept_headers() = runTest {
        currentToken = "t"
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"status":"success","message":"Daftar kategori","data":[]}""")
        )

        safeApiCall { api.getCategories() }

        val recorded = server.takeRequest(2, TimeUnit.SECONDS)
        assertNotNull(recorded)
        assertEquals("Bearer t", recorded!!.getHeader("Authorization"))
        assertEquals("application/json", recorded.getHeader("Accept"))
    }

    @Test
    fun cancelled_call_is_not_reported_as_failure() = runTest {
        var result: ApiResult<String>? = null
        var thrown: Throwable? = null

        try {
            result = safeApiCall { throw CancellationException("dibatalkan") }
        } catch (e: CancellationException) {
            thrown = e
        }

        assertNull(result)
        assertNotNull(thrown)
    }
}
