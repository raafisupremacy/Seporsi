<?php

namespace Tests\Feature;

use App\Models\Order;
use App\Models\Product;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class OrderTest extends TestCase
{
    use RefreshDatabase;

    private function actingAsEmployee(): User
    {
        $this->seed();
        $employee = User::where('role', 'employee')->firstOrFail();
        Sanctum::actingAs($employee);

        return $employee;
    }

    public function test_create_order_calculates_total_from_current_prices(): void
    {
        $this->actingAsEmployee();

        $nasiAyam = Product::where('name', 'Nasi ayam goreng')->firstOrFail();
        $esTeh = Product::where('name', 'Es teh manis')->firstOrFail();

        $response = $this->postJson('/api/orders', [
            'customer_name' => 'Bu Rina',
            'customer_phone' => null,
            'notes' => 'Tidak pedas',
            'items' => [
                ['product_id' => $nasiAyam->id, 'quantity' => 2],
                ['product_id' => $esTeh->id, 'quantity' => 1],
            ],
        ]);

        $response->assertCreated()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('message', 'Pesanan berhasil dibuat')
            ->assertJsonPath('data.status', 'pending')
            ->assertJsonPath('data.total', 34000)
            ->assertJsonPath('data.total_quantity', 3)
            ->assertJsonPath('data.notes', 'Tidak pedas')
            ->assertJsonPath('data.items.0.product_name', 'Nasi ayam goreng')
            ->assertJsonPath('data.items.0.price', 15000)
            ->assertJsonPath('data.items.0.subtotal', 30000)
            ->assertJsonPath('data.customer.name', 'Bu Rina')
            ->assertJsonPath('data.user.name', 'Karyawan Satu')
            ->assertJsonPath('data.transaction', null);

        $this->assertIsInt($response->json('data.total'));
    }

    public function test_order_total_does_not_change_when_menu_price_changes(): void
    {
        $this->actingAsEmployee();

        $nasiAyam = Product::where('name', 'Nasi ayam goreng')->firstOrFail();
        $esTeh = Product::where('name', 'Es teh manis')->firstOrFail();

        $orderId = $this->postJson('/api/orders', [
            'items' => [
                ['product_id' => $nasiAyam->id, 'quantity' => 2],
                ['product_id' => $esTeh->id, 'quantity' => 1],
            ],
        ])->assertCreated()->json('data.id');

        $nasiAyam->update(['price' => 17000]);

        $this->getJson("/api/orders/{$orderId}")
            ->assertOk()
            ->assertJsonPath('data.total', 34000)
            ->assertJsonPath('data.items.0.price', 15000);
    }

    public function test_create_order_rejects_unavailable_product_without_partial_rows(): void
    {
        $this->actingAsEmployee();

        $nasiIkan = Product::where('name', 'Nasi ikan')->firstOrFail();
        $nasiIkan->update(['is_available' => false]);

        $this->postJson('/api/orders', [
            'customer_name' => 'Pak Budi',
            'items' => [
                ['product_id' => $nasiIkan->id, 'quantity' => 1],
            ],
        ])
            ->assertStatus(422)
            ->assertJsonPath('errors.items.0', 'Nasi ikan sedang habis');

        $this->assertDatabaseCount('orders', 0);
        $this->assertDatabaseCount('order_details', 0);
    }

    public function test_create_order_rejects_empty_and_duplicate_items(): void
    {
        $this->actingAsEmployee();

        $nasiAyam = Product::where('name', 'Nasi ayam goreng')->firstOrFail();

        $this->postJson('/api/orders', [
            'items' => [],
        ])
            ->assertStatus(422)
            ->assertJsonPath('errors.items.0', 'Pilih minimal satu menu');

        $this->postJson('/api/orders', [
            'items' => [
                ['product_id' => $nasiAyam->id, 'quantity' => 1],
                ['product_id' => $nasiAyam->id, 'quantity' => 2],
            ],
        ])
            ->assertStatus(422);
    }

    public function test_list_orders_defaults_to_today_and_sorts_active_first(): void
    {
        Carbon::setTestNow('2026-12-19 13:00:00');
        $employee = $this->actingAsEmployee();

        Order::create([
            'user_id' => $employee->id,
            'order_date' => Carbon::parse('2026-12-19 12:30:00', 'Asia/Jakarta'),
            'status' => 'completed',
            'total' => 15000,
        ]);

        Order::create([
            'user_id' => $employee->id,
            'order_date' => Carbon::parse('2026-12-19 12:00:00', 'Asia/Jakarta'),
            'status' => 'pending',
            'total' => 10000,
        ]);

        Order::create([
            'user_id' => $employee->id,
            'order_date' => Carbon::parse('2026-12-18 12:00:00', 'Asia/Jakarta'),
            'status' => 'pending',
            'total' => 20000,
        ]);

        $this->getJson('/api/orders')
            ->assertOk()
            ->assertJsonCount(2, 'data')
            ->assertJsonPath('data.0.status', 'pending')
            ->assertJsonPath('data.1.status', 'completed');

        Carbon::setTestNow();
    }

    public function test_list_orders_search_by_customer_or_number(): void
    {
        $this->actingAsEmployee();

        $nasiAyam = Product::where('name', 'Nasi ayam goreng')->firstOrFail();

        $orderId = $this->postJson('/api/orders', [
            'customer_name' => 'Bu Rina',
            'items' => [['product_id' => $nasiAyam->id, 'quantity' => 1]],
        ])->assertCreated()->json('data.id');

        $this->postJson('/api/orders', [
            'customer_name' => 'Pak Joko',
            'items' => [['product_id' => $nasiAyam->id, 'quantity' => 1]],
        ])->assertCreated();

        $this->getJson('/api/orders?search=rina')
            ->assertOk()
            ->assertJsonCount(1, 'data')
            ->assertJsonPath('data.0.customer.name', 'Bu Rina');

        $this->getJson("/api/orders?search=%23{$orderId}")
            ->assertOk()
            ->assertJsonCount(1, 'data')
            ->assertJsonPath('data.0.id', $orderId);
    }

    public function test_list_orders_rejects_invalid_date(): void
    {
        $this->actingAsEmployee();

        $this->getJson('/api/orders?date=abc')
            ->assertStatus(422)
            ->assertJsonPath('errors.date.0', 'Format tanggal harus YYYY-MM-DD');
    }

    public function test_update_items_only_when_pending(): void
    {
        $this->actingAsEmployee();

        $nasiAyam = Product::where('name', 'Nasi ayam goreng')->firstOrFail();
        $esTeh = Product::where('name', 'Es teh manis')->firstOrFail();

        $orderId = $this->postJson('/api/orders', [
            'customer_name' => 'Bu Rina',
            'items' => [['product_id' => $nasiAyam->id, 'quantity' => 2]],
        ])->assertCreated()->json('data.id');

        $this->putJson("/api/orders/{$orderId}", [
            'customer_name' => 'Bu Rina',
            'notes' => 'Sambal pisah',
            'items' => [
                ['product_id' => $nasiAyam->id, 'quantity' => 1],
                ['product_id' => $esTeh->id, 'quantity' => 2],
            ],
        ])
            ->assertOk()
            ->assertJsonPath('message', 'Pesanan berhasil diubah')
            ->assertJsonPath('data.total', 23000)
            ->assertJsonPath('data.total_quantity', 3);

        Order::whereKey($orderId)->update(['status' => 'processing']);

        $this->putJson("/api/orders/{$orderId}", [
            'items' => [['product_id' => $nasiAyam->id, 'quantity' => 1]],
        ])
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Pesanan hanya bisa diubah saat Menunggu',
            ]);
    }
}
