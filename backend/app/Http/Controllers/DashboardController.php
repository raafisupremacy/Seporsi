<?php

namespace App\Http\Controllers;

use App\Http\Resources\OrderResource;
use App\Models\Order;
use App\Support\ApiResponse;
use Carbon\CarbonImmutable;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class DashboardController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $today = CarbonImmutable::now('Asia/Jakarta');
        $start = $today->startOfDay();
        $end = $today->endOfDay();

        $countsByStatus = Order::query()
            ->whereBetween('order_date', [$start, $end])
            ->selectRaw('status, COUNT(*) as total')
            ->groupBy('status')
            ->pluck('total', 'status');

        $pending = (int) ($countsByStatus['pending'] ?? 0);
        $processing = (int) ($countsByStatus['processing'] ?? 0);
        $ready = (int) ($countsByStatus['ready'] ?? 0);
        $completed = (int) ($countsByStatus['completed'] ?? 0);
        $cancelled = (int) ($countsByStatus['cancelled'] ?? 0);

        $activeOrders = Order::query()
            ->with(['customer', 'user', 'items.product', 'transaction'])
            ->whereBetween('order_date', [$start, $end])
            ->whereIn('status', Order::ACTIVE_STATUSES)
            ->orderByDesc('order_date')
            ->orderByDesc('id')
            ->limit(5)
            ->get();

        $data = [
            'date' => $today->toDateString(),
            'orders_today' => $pending + $processing + $ready + $completed + $cancelled,
            'completed_today' => $completed,
            'cancelled_today' => $cancelled,
            'status_counts' => [
                'pending' => $pending,
                'processing' => $processing,
                'ready' => $ready,
            ],
        ];

        if ($request->user()?->role === 'owner') {
            $salesToday = Order::query()
                ->where('status', 'completed')
                ->whereBetween('order_date', [$start, $end])
                ->sum('total');

            $data['sales_today'] = (int) round((float) $salesToday);
        }

        $data['active_orders'] = OrderResource::collection($activeOrders);

        return ApiResponse::success($data, 'Ringkasan hari ini');
    }
}
