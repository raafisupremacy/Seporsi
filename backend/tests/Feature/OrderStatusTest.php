<?php

namespace Tests\Feature;

use App\Models\Order;
use App\Models\OrderDetail;
use App\Models\Product;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class OrderStatusTest extends TestCase
{
    use RefreshDatabase;

    private function createOrder(string $status = 'pending'): Order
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

    public function test_valid_status_transitions(): void
    {
        $order = $this->createOrder('pending');

        $this->putJson("/api/orders/{$order->id}/status", ['status' => 'processing'])
            ->assertOk()
            ->assertJsonPath('message', 'Status pesanan diperbarui')
            ->assertJsonPath('data.status', 'processing');

        $this->putJson("/api/orders/{$order->id}/status", ['status' => 'ready'])
            ->assertOk()
            ->assertJsonPath('message', 'Status pesanan diperbarui')
            ->assertJsonPath('data.status', 'ready');
    }

    public function test_invalid_transition_returns_409(): void
    {
        $order = $this->createOrder('pending');

        $this->putJson("/api/orders/{$order->id}/status", ['status' => 'ready'])
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Status pesanan tidak bisa diubah ke ready',
            ]);

        $order->update(['status' => 'ready']);

        $this->putJson("/api/orders/{$order->id}/status", ['status' => 'completed'])
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Status pesanan tidak bisa diubah ke completed',
            ]);
    }

    public function test_cancel_from_processing(): void
    {
        $order = $this->createOrder('processing');

        $this->putJson("/api/orders/{$order->id}/status", ['status' => 'cancelled'])
            ->assertOk()
            ->assertJsonPath('data.status', 'cancelled');
    }

    public function test_only_owner_can_delete_order(): void
    {
        $order = $this->createOrder('pending');

        $this->deleteJson("/api/orders/{$order->id}")
            ->assertForbidden()
            ->assertJsonPath('message', 'Anda tidak punya akses ke fitur ini');

        Sanctum::actingAs(User::where('role', 'owner')->firstOrFail());

        $this->deleteJson("/api/orders/{$order->id}")
            ->assertOk()
            ->assertExactJson([
                'status' => 'success',
                'message' => 'Pesanan berhasil dihapus',
                'data' => null,
            ]);

        $this->assertDatabaseMissing('orders', ['id' => $order->id]);
        $this->assertDatabaseCount('order_details', 0);
    }
}
