package com.seporsi.app

import android.content.Context
import com.seporsi.app.core.network.ApiService
import com.seporsi.app.core.network.AuthInterceptor
import com.seporsi.app.core.session.SessionManager
import com.seporsi.app.core.session.SessionStore
import com.seporsi.app.feature.auth.AuthRepository
import com.seporsi.app.feature.auth.NetworkAuthRepository
import com.seporsi.app.feature.dashboard.DashboardRepository
import com.seporsi.app.feature.dashboard.NetworkDashboardRepository
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {

    val sessionStore: SessionManager = SessionStore(context.applicationContext)

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor { runBlocking { sessionStore.currentToken() } })
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }
        )
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)

    val authRepository: AuthRepository = NetworkAuthRepository(apiService)
    val dashboardRepository: DashboardRepository = NetworkDashboardRepository(apiService)
}
