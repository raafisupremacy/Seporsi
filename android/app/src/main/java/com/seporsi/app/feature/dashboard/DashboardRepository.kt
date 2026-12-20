package com.seporsi.app.feature.dashboard

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.ApiService
import com.seporsi.app.core.network.dto.DashboardDto
import com.seporsi.app.core.network.safeApiCall

interface DashboardRepository {
    suspend fun getDashboard(): ApiResult<DashboardDto>
}

class NetworkDashboardRepository(
    private val api: ApiService,
) : DashboardRepository {
    override suspend fun getDashboard(): ApiResult<DashboardDto> {
        return safeApiCall { api.getDashboard() }
    }
}
