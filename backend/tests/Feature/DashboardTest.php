<?php

namespace Tests\Feature;

use App\Models\Order;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class DashboardTest extends TestCase
{
    use RefreshDatabase;

    protected function tearDown(): void
    {
        Carbon::setTestNow();
        parent::tearDown();
    }

    public function test_dashboard_for_owner_includes_sales_today(): void
    {
        Carbon::setTestNow(Carbon::parse('2026-12-19 13:00:00', 'Asia/Jakarta'));
        $this->seed();

        $owner = User::where('role', 'owner')->firstOrFail();

        Order::create([
            'user_id' => $owner->id,
            'order_date' => Carbon::parse('2026-12-19 10:00:00', 'Asia/Jakarta'),
            'status' => 'completed',
            'total' => 34000,
        ]);
        Order::create([
            'user_id' => $owner->id,
            'order_date' => Carbon::parse('2026-12-19 11:00:00', 'Asia/Jakarta'),
            'status' => 'completed',
            'total' => 30000,
        ]);
        Order::create([
            'user_id' => $owner->id,
            'order_date' => Carbon::parse('2026-12-19 12:30:00', 'Asia/Jakarta'),
            'status' => 'pending',
            'total' => 15000,
        ]);
        Order::create([
            'user_id' => $owner->id,
            'order_date' => Carbon::parse('2026-12-19 12:45:00', 'Asia/Jakarta'),
            'status' => 'cancelled',
            'total' => 12000,
        ]);

        Sanctum::actingAs($owner);

        $this->getJson('/api/dashboard')
            ->assertOk()
            ->assertJsonPath('data.date', '2026-12-19')
            ->assertJsonPath('data.orders_today', 4)
            ->assertJsonPath('data.completed_today', 2)
            ->assertJsonPath('data.cancelled_today', 1)
            ->assertJsonPath('data.status_counts.pending', 1)
            ->assertJsonPath('data.status_counts.processing', 0)
            ->assertJsonPath('data.status_counts.ready', 0)
            ->assertJsonPath('data.sales_today', 64000)
            ->assertJsonCount(1, 'data.active_orders');
    }

    public function test_dashboard_for_employee_hides_sales_today(): void
    {
        Carbon::setTestNow(Carbon::parse('2026-12-19 13:00:00', 'Asia/Jakarta'));
        $this->seed();

        $employee = User::where('role', 'employee')->firstOrFail();

        Order::create([
            'user_id' => $employee->id,
            'order_date' => Carbon::parse('2026-12-19 11:00:00', 'Asia/Jakarta'),
            'status' => 'completed',
            'total' => 30000,
        ]);

        Sanctum::actingAs($employee);

        $this->getJson('/api/dashboard')
            ->assertOk()
            ->assertJsonPath('data.orders_today', 1)
            ->assertJsonMissingPath('data.sales_today');
    }
}
