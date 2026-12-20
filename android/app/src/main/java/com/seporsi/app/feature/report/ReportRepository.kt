package com.seporsi.app.feature.report

import com.seporsi.app.core.network.ApiResult
import com.seporsi.app.core.network.ApiService
import com.seporsi.app.core.network.dto.SalesReportDto
import com.seporsi.app.core.network.safeApiCall

interface ReportRepository {
    suspend fun getSalesReport(period: String, date: String? = null): ApiResult<SalesReportDto>
}

class NetworkReportRepository(
    private val api: ApiService,
) : ReportRepository {
    override suspend fun getSalesReport(period: String, date: String?): ApiResult<SalesReportDto> {
        return safeApiCall { api.getSalesReport(period = period, date = date) }
    }
}
