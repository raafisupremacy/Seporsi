<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class OrderResource extends JsonResource
{
    /**
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        $total = (int) round((float) $this->total);
        $transaction = null;

        if ($this->transaction) {
            $amount = (int) round((float) $this->transaction->amount);
            $transaction = [
                'payment_method' => $this->transaction->payment_method,
                'amount' => $amount,
                'change' => max(0, $amount - $total),
                'payment_status' => $this->transaction->payment_status,
                'paid_at' => $this->transaction->created_at?->timezone('Asia/Jakarta')->toIso8601String(),
            ];
        }

        return [
            'id' => $this->id,
            'order_date' => $this->order_date?->timezone('Asia/Jakarta')->toIso8601String(),
            'status' => $this->status,
            'total' => $total,
            'notes' => $this->notes,
            'customer' => $this->customer ? [
                'id' => $this->customer->id,
                'name' => $this->customer->name,
                'phone' => $this->customer->phone,
            ] : null,
            'user' => $this->user ? [
                'id' => $this->user->id,
                'name' => $this->user->name,
            ] : null,
            'items' => OrderItemResource::collection($this->items),
            'total_quantity' => (int) $this->items->sum('quantity'),
            'transaction' => $transaction,
        ];
    }
}
