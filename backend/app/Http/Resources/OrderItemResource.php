<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class OrderItemResource extends JsonResource
{
    /**
     * @return array<string, mixed>
     */
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'product_id' => $this->product_id,
            'product_name' => $this->product?->name ?? '',
            'quantity' => (int) $this->quantity,
            'price' => (int) round((float) $this->price),
            'subtotal' => (int) round((float) $this->subtotal),
        ];
    }
}
