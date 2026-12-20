<?php

namespace App\Services;

use App\Models\Customer;
use App\Models\Order;
use App\Models\Product;
use App\Models\User;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\ValidationException;

class OrderService
{
    /**
     * @param  array<string, mixed>  $validated
     */
    public function create(User $user, array $validated): Order
    {
        return DB::transaction(function () use ($user, $validated): Order {
            $preparedItems = $this->prepareItems($validated['items']);
            $customerId = $this->resolveCustomerId(
                $validated['customer_name'] ?? null,
                $validated['customer_phone'] ?? null
            );

            $total = array_sum(array_column($preparedItems, 'subtotal'));

            $order = Order::create([
                'user_id' => $user->id,
                'customer_id' => $customerId,
                'order_date' => now('Asia/Jakarta'),
                'status' => 'pending',
                'total' => $total,
                'notes' => $this->normalizeOptionalText($validated['notes'] ?? null),
            ]);

            $order->items()->createMany($preparedItems);

            return $order->load(['customer', 'user', 'items.product', 'transaction']);
        });
    }

    /**
     * @param  array<string, mixed>  $validated
     */
    public function replaceItems(Order $order, array $validated): Order
    {
        return DB::transaction(function () use ($order, $validated): Order {
            $preparedItems = $this->prepareItems($validated['items']);
            $customerId = $this->resolveCustomerId(
                $validated['customer_name'] ?? null,
                $validated['customer_phone'] ?? null
            );

            $total = array_sum(array_column($preparedItems, 'subtotal'));

            $order->update([
                'customer_id' => $customerId,
                'total' => $total,
                'notes' => $this->normalizeOptionalText($validated['notes'] ?? null),
            ]);

            $order->items()->delete();
            $order->items()->createMany($preparedItems);

            return $order->fresh(['customer', 'user', 'items.product', 'transaction']);
        });
    }

    /**
     * @param  list<array{product_id: int, quantity: int}>  $items
     * @return list<array{product_id: int, quantity: int, price: int, subtotal: int}>
     */
    private function prepareItems(array $items): array
    {
        $productIds = array_column($items, 'product_id');
        $products = Product::whereIn('id', $productIds)->get()->keyBy('id');

        $unavailableMessages = [];
        $prepared = [];

        foreach ($items as $item) {
            /** @var Product $product */
            $product = $products->get($item['product_id']);

            if (! $product->is_available) {
                $unavailableMessages[] = "{$product->name} sedang habis";

                continue;
            }

            $price = (int) round((float) $product->price);
            $quantity = (int) $item['quantity'];

            $prepared[] = [
                'product_id' => $product->id,
                'quantity' => $quantity,
                'price' => $price,
                'subtotal' => $price * $quantity,
            ];
        }

        if ($unavailableMessages !== []) {
            throw ValidationException::withMessages([
                'items' => $unavailableMessages,
            ]);
        }

        return $prepared;
    }

    private function resolveCustomerId(?string $name, ?string $phone): ?int
    {
        $cleanName = $this->normalizeOptionalText($name);
        if ($cleanName === null) {
            return null;
        }

        $cleanPhone = $this->normalizeOptionalText($phone);

        $customer = Customer::firstOrCreate([
            'name' => $cleanName,
            'phone' => $cleanPhone,
        ]);

        return $customer->id;
    }

    private function normalizeOptionalText(?string $value): ?string
    {
        if ($value === null) {
            return null;
        }

        $trimmed = trim($value);

        return $trimmed === '' ? null : $trimmed;
    }
}
