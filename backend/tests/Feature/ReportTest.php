<?php

namespace Tests\Feature;

use App\Models\Order;
use App\Models\OrderDetail;
use App\Models\Product;
use App\Models\Transaction;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class ReportTest extends TestCase
{
    use RefreshDatabase;

    protected function tearDown(): void
    {
        Carbon::setTestNow();
        parent::tearDown();
    }

    private function actingAsOwner(): User
    {
        $this->seed();
        $owner = User::where('role', 'owner')->firstOrFail();
        Sanctum::actingAs($owner);

        return $owner;
    }

    private function createCompletedOrder(User $user, string $dateTime, array $items, string $method = 'cash'): Order
    {
        $total = 0;
        foreach ($items as [$product, $qty]) {
            $total += (int) round((float) $product->price) * $qty;
        }

        $order = Order::create([
            'user_id' => $user->id,
            'order_date' => Carbon::parse($dateTime, 'Asia/Jakarta'),
            'status' => 'completed',
            'total' => $total,
        ]);

        foreach ($items as [$product, $qty]) {
            $price = (int) round((float) $product->price);
            OrderDetail::create([
                'order_id' => $order->id,
                'product_id' => $product->id,
                'quantity' => $qty,
                'price' => $price,
                'subtotal' => $price * $qty,
            ]);
        }

        Transaction::create([
            'order_id' => $order->id,
            'payment_method' => $method,
            'amount' => $method === 'cash' ? $total + 10000 : $total,
            'payment_status' => 'paid',
        ]);

        return $order;
    }

    public function test_daily_report_totals_and_chart(): void
    {
        Carbon::setTestNow(Carbon::parse('2026-12-19 13:00:00', 'Asia/Jakarta'));
        $owner = $this->actingAsOwner();

        $nasiAyam = Product::where('name', 'Nasi ayam goreng')->firstOrFail();
        $esTeh = Product::where('name', 'Es teh manis')->firstOrFail();

        $this->createCompletedOrder($owner, '2026-12-19 12:15:00', [[$nasiAyam, 2]], 'cash');
        $this->createCompletedOrder($owner, '2026-12-19 19:20:00', [[$esTeh, 3]], 'qris');

        $response = $this->getJson('/api/reports/sales?period=daily&date=2026-12-19')
            ->assertOk()
            ->assertJsonPath('data.period', 'daily')
            ->assertJsonPath('data.start_date', '2026-12-19')
            ->assertJsonPath('data.end_date', '2026-12-19')
            ->assertJsonPath('data.total_revenue', 42000)
            ->assertJsonPath('data.orders_completed', 2)
            ->assertJsonPath('data.orders_cancelled', 0)
            ->assertJsonPath('data.by_payment_method.cash', 30000)
            ->assertJsonPath('data.by_payment_method.qris', 12000)
            ->assertJsonPath('data.by_payment_method.transfer', 0)
            ->assertJsonCount(14, 'data.chart');

        $chart = collect($response->json('data.chart'))->keyBy('label');
        $this->assertSame('08', $response->json('data.chart.0.label'));
        $this->assertSame('21', $response->json('data.chart.13.label'));
        $this->assertSame(30000, $chart['12']['revenue']);
        $this->assertSame(12000, $chart['19']['revenue']);
    }

    public function test_weekly_report_range_is_monday_to_sunday(): void
    {
        $owner = $this->actingAsOwner();
        $nasiAyam = Product::where('name', 'Nasi ayam goreng')->firstOrFail();

        $this->createCompletedOrder($owner, '2026-12-14 10:00:00', [[$nasiAyam, 1]], 'transfer');
        $this->createCompletedOrder($owner, '2026-12-19 12:00:00', [[$nasiAyam, 2]], 'cash');

        $response = $this->getJson('/api/reports/sales?period=weekly&date=2026-12-19')
            ->assertOk()
            ->assertJsonPath('data.period', 'weekly')
            ->assertJsonPath('data.start_date', '2026-12-14')
            ->assertJsonPath('data.end_date', '2026-12-20')
            ->assertJsonPath('data.total_revenue', 45000)
            ->assertJsonCount(7, 'data.chart')
            ->assertJsonPath('data.chart.0.label', 'Sen')
            ->assertJsonPath('data.chart.0.revenue', 15000)
            ->assertJsonPath('data.chart.5.label', 'Sab')
            ->assertJsonPath('data.chart.5.revenue', 30000);

        $this->assertSame('Min', $response->json('data.chart.6.label'));
    }

    public function test_monthly_report_has_one_bar_per_day(): void
    {
        $this->actingAsOwner();

        $this->getJson('/api/reports/sales?period=monthly&date=2026-12-19')
            ->assertOk()
            ->assertJsonPath('data.period', 'monthly')
            ->assertJsonPath('data.start_date', '2026-12-01')
            ->assertJsonPath('data.end_date', '2026-12-31')
            ->assertJsonCount(31, 'data.chart')
            ->assertJsonPath('data.chart.0.label', '1')
            ->assertJsonPath('data.chart.30.label', '31');
    }

    public function test_report_counts_only_completed_and_uses_order_price(): void
    {
        $owner = $this->actingAsOwner();
        $nasiAyam = Product::where('name', 'Nasi ayam goreng')->firstOrFail();

        $this->createCompletedOrder($owner, '2026-12-19 11:00:00', [[$nasiAyam, 2]], 'cash');

        Order::create([
            'user_id' => $owner->id,
            'order_date' => Carbon::parse('2026-12-19 12:00:00', 'Asia/Jakarta'),
            'status' => 'cancelled',
            'total' => 50000,
        ]);

        Order::create([
            'user_id' => $owner->id,
            'order_date' => Carbon::parse('2026-12-19 12:30:00', 'Asia/Jakarta'),
            'status' => 'pending',
            'total' => 25000,
        ]);

        $nasiAyam->update(['price' => 25000]);

        $this->getJson('/api/reports/sales?period=daily&date=2026-12-19')
            ->assertOk()
            ->assertJsonPath('data.total_revenue', 30000)
            ->assertJsonPath('data.orders_completed', 1)
            ->assertJsonPath('data.orders_cancelled', 1)
            ->assertJsonPath('data.top_products.0.revenue', 30000);
    }

    public function test_empty_period_returns_zeros(): void
    {
        $this->actingAsOwner();

        $this->getJson('/api/reports/sales?period=daily&date=2026-12-19')
            ->assertOk()
            ->assertJsonPath('data.total_revenue', 0)
            ->assertJsonPath('data.orders_completed', 0)
            ->assertJsonPath('data.orders_cancelled', 0)
            ->assertJsonPath('data.top_products', [])
            ->assertJsonPath('data.by_payment_method', [
                'cash' => 0,
                'qris' => 0,
                'transfer' => 0,
            ]);
    }

    public function test_top_products_limited_to_five_sorted_by_quantity(): void
    {
        $owner = $this->actingAsOwner();
        $products = Product::orderBy('id')->get();

        $items = [
            [$products[0], 10],
            [$products[1], 8],
            [$products[2], 6],
            [$products[3], 5],
            [$products[4], 4],
            [$products[5], 2],
            [$products[6], 1],
        ];

        $this->createCompletedOrder($owner, '2026-12-19 12:00:00', $items, 'cash');

        $this->getJson('/api/reports/sales?period=daily&date=2026-12-19')
            ->assertOk()
            ->assertJsonCount(5, 'data.top_products')
            ->assertJsonPath('data.top_products.0.product_id', $products[0]->id)
            ->assertJsonPath('data.top_products.0.quantity', 10)
            ->assertJsonPath('data.top_products.4.product_id', $products[4]->id)
            ->assertJsonPath('data.top_products.4.quantity', 4);
    }

    public function test_employee_cannot_open_report(): void
    {
        $this->seed();
        Sanctum::actingAs(User::where('role', 'employee')->firstOrFail());

        $this->getJson('/api/reports/sales?period=daily')
            ->assertForbidden()
            ->assertJsonPath('message', 'Anda tidak punya akses ke fitur ini');
    }
}
