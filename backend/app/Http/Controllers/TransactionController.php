<?php

namespace App\Http\Controllers;

use App\Http\Requests\StoreTransactionRequest;
use App\Http\Resources\OrderResource;
use App\Models\Order;
use App\Support\ApiResponse;
use Illuminate\Http\JsonResponse;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\ValidationException;

class TransactionController extends Controller
{
    public function store(StoreTransactionRequest $request, Order $order): JsonResponse
    {
        if ($order->transaction()->exists()) {
            return ApiResponse::error('Pesanan sudah dibayar', 409);
        }

        if ($order->status !== 'ready') {
            return ApiResponse::error('Pesanan belum siap dibayar', 409);
        }

        $method = $request->validated('payment_method');
        $inputAmount = (int) $request->validated('amount');
        $total = (int) round((float) $order->total);

        if ($method === 'cash' && $inputAmount < $total) {
            throw ValidationException::withMessages([
                'amount' => ['Nominal kurang dari total'],
            ]);
        }

        $storedAmount = $method === 'cash' ? $inputAmount : $total;

        DB::transaction(function () use ($order, $method, $storedAmount): void {
            $order->transaction()->create([
                'payment_method' => $method,
                'amount' => $storedAmount,
                'payment_status' => 'paid',
            ]);

            $order->update(['status' => 'completed']);
        });

        $order->refresh()->load(['customer', 'user', 'items.product', 'transaction']);

        return ApiResponse::success(
            new OrderResource($order),
            'Pembayaran dicatat. Pesanan selesai.',
            201
        );
    }
}
