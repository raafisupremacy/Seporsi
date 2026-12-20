<?php

namespace Tests\Feature;

use App\Models\Order;
use App\Models\OrderDetail;
use App\Models\Product;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class TransactionTest extends TestCase
{
    use RefreshDatabase;

    private function createOrder(string $status = 'ready'): Order
    {
        $this->seed();
        $employee = User::where('role', 'employee')->firstOrFail();
        $product = Product::where('name', 'Nasi ayam goreng')->firstOrFail();

        $order = Order::create([
            'user_id' => $employee->id,
            'order_date' => now('Asia/Jakarta'),
            'status' => $status,
            'total' => 30000,
        ]);

        OrderDetail::create([
            'order_id' => $order->id,
            'product_id' => $product->id,
            'quantity' => 2,
            'price' => 15000,
            'subtotal' => 30000,
        ]);

        Sanctum::actingAs($employee);

        return $order;
    }

    public function test_cash_payment_completes_order_with_change(): void
    {
        $order = $this->createOrder('ready');

        $this->postJson("/api/orders/{$order->id}/transaction", [
            'payment_method' => 'cash',
            'amount' => 50000,
        ])
            ->assertCreated()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('message', 'Pembayaran dicatat. Pesanan selesai.')
            ->assertJsonPath('data.status', 'completed')
            ->assertJsonPath('data.transaction.payment_method', 'cash')
            ->assertJsonPath('data.transaction.amount', 50000)
            ->assertJsonPath('data.transaction.change', 20000)
            ->assertJsonPath('data.transaction.payment_status', 'paid');
    }

    public function test_qris_amount_is_stored_as_total(): void
    {
        $order = $this->createOrder('ready');

        $this->postJson("/api/orders/{$order->id}/transaction", [
            'payment_method' => 'qris',
            'amount' => 999999,
        ])
            ->assertCreated()
            ->assertJsonPath('data.status', 'completed')
            ->assertJsonPath('data.transaction.payment_method', 'qris')
            ->assertJsonPath('data.transaction.amount', 30000)
            ->assertJsonPath('data.transaction.change', 0);
    }

    public function test_payment_rejected_when_not_ready_or_already_paid(): void
    {
        $order = $this->createOrder('processing');

        $this->postJson("/api/orders/{$order->id}/transaction", [
            'payment_method' => 'cash',
            'amount' => 30000,
        ])
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Pesanan belum siap dibayar',
            ]);

        $order->update(['status' => 'ready']);

        $this->postJson("/api/orders/{$order->id}/transaction", [
            'payment_method' => 'cash',
            'amount' => 30000,
        ])->assertCreated();

        $this->postJson("/api/orders/{$order->id}/transaction", [
            'payment_method' => 'cash',
            'amount' => 30000,
        ])
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Pesanan sudah dibayar',
            ]);

        $this->assertDatabaseCount('transactions', 1);
    }

    public function test_payment_amount_less_than_total_returns_422(): void
    {
        $order = $this->createOrder('ready');

        $this->postJson("/api/orders/{$order->id}/transaction", [
            'payment_method' => 'cash',
            'amount' => 20000,
        ])
            ->assertStatus(422)
            ->assertJsonPath('errors.amount.0', 'Nominal kurang dari total');

        $this->assertDatabaseCount('transactions', 0);
    }
}
