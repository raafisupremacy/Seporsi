<?php

namespace App\Http\Controllers;

use App\Http\Requests\StoreOrderRequest;
use App\Http\Resources\OrderResource;
use App\Models\Order;
use App\Services\OrderService;
use App\Support\ApiResponse;
use Carbon\CarbonImmutable;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class OrderController extends Controller
{
    public function __construct(
        private readonly OrderService $orderService
    ) {}

    public function index(Request $request): JsonResponse
    {
        $validated = $request->validate(
            ['date' => ['nullable', 'date_format:Y-m-d']],
            ['date.date_format' => 'Format tanggal harus YYYY-MM-DD']
        );

        $date = ! empty($validated['date'])
            ? CarbonImmutable::createFromFormat('Y-m-d', $validated['date'], 'Asia/Jakarta')
            : CarbonImmutable::now('Asia/Jakarta');

        $query = Order::query()
            ->with(['customer', 'user', 'items.product', 'transaction'])
            ->whereBetween('order_date', [$date->startOfDay(), $date->endOfDay()]);

        $status = trim((string) $request->query('status', ''));
        if ($status !== '' && in_array($status, Order::STATUSES, true)) {
            $query->where('status', $status);
        }

        $search = trim((string) $request->query('search', ''));
        if ($search !== '') {
            $cleanId = ltrim($search, '#');
            $lowerSearch = mb_strtolower($search);

            $query->where(function ($sub) use ($cleanId, $lowerSearch) {
                $sub->whereHas('customer', function ($customerQuery) use ($lowerSearch) {
                    $customerQuery->whereRaw('LOWER(name) LIKE ?', ['%'.$lowerSearch.'%']);
                });

                if ($cleanId !== '' && ctype_digit($cleanId)) {
                    $sub->orWhere('id', (int) $cleanId);
                }
            });
        }

        $orders = $query
            ->orderByRaw("CASE WHEN status IN ('pending','processing','ready') THEN 0 WHEN status = 'completed' THEN 1 ELSE 2 END ASC")
            ->orderByDesc('order_date')
            ->orderByDesc('id')
            ->get();

        return ApiResponse::success(OrderResource::collection($orders), 'Daftar pesanan');
    }

    public function show(Order $order): JsonResponse
    {
        $order->load(['customer', 'user', 'items.product', 'transaction']);

        return ApiResponse::success(new OrderResource($order), 'Detail pesanan');
    }

    public function store(StoreOrderRequest $request): JsonResponse
    {
        $order = $this->orderService->create($request->user(), $request->validated());

        return ApiResponse::success(
            new OrderResource($order),
            'Pesanan berhasil dibuat',
            201
        );
    }

    public function update(StoreOrderRequest $request, Order $order): JsonResponse
    {
        if ($order->status !== 'pending') {
            return ApiResponse::error('Pesanan hanya bisa diubah saat Menunggu', 409);
        }

        $order = $this->orderService->replaceItems($order, $request->validated());

        return ApiResponse::success(
            new OrderResource($order),
            'Pesanan berhasil diubah'
        );
    }

    public function destroy(Order $order): JsonResponse
    {
        $order->delete();

        return ApiResponse::success(null, 'Pesanan berhasil dihapus');
    }
}
