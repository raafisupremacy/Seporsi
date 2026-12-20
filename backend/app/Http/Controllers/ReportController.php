<?php

namespace App\Http\Controllers;

use App\Services\SalesReportService;
use App\Support\ApiResponse;
use Carbon\CarbonImmutable;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class ReportController extends Controller
{
    public function __construct(
        private readonly SalesReportService $salesReportService
    ) {}

    public function sales(Request $request): JsonResponse
    {
        $validated = $request->validate(
            [
                'period' => ['required', 'string', 'in:daily,weekly,monthly'],
                'date' => ['nullable', 'date_format:Y-m-d'],
            ],
            [
                'period.required' => 'Periode laporan wajib dipilih',
                'period.in' => 'Periode laporan tidak valid',
                'date.date_format' => 'Format tanggal harus YYYY-MM-DD',
            ]
        );

        $date = ! empty($validated['date'])
            ? CarbonImmutable::createFromFormat('Y-m-d', $validated['date'], 'Asia/Jakarta')
            : CarbonImmutable::now('Asia/Jakarta');

        $report = $this->salesReportService->build($validated['period'], $date);

        return ApiResponse::success($report, 'Laporan penjualan');
    }
}
