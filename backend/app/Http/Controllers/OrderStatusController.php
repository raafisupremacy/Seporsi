<?php

namespace App\Http\Controllers;

use App\Http\Requests\UpdateOrderStatusRequest;
use App\Http\Resources\OrderResource;
use App\Models\Order;
use App\Support\ApiResponse;
use Illuminate\Http\JsonResponse;

class OrderStatusController extends Controller
{
    public function update(UpdateOrderStatusRequest $request, Order $order): JsonResponse
    {
        $nextStatus = $request->validated('status');

        if (! $order->canTransitionTo($nextStatus)) {
            return ApiResponse::error("Status pesanan tidak bisa diubah ke {$nextStatus}", 409);
        }

        $order->update(['status' => $nextStatus]);
        $order->load(['customer', 'user', 'items.product', 'transaction']);

        return ApiResponse::success(new OrderResource($order), 'Status pesanan diperbarui');
    }
}
