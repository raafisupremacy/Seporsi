<?php

namespace Tests\Feature;

use App\Models\Order;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class UserManagementTest extends TestCase
{
    use RefreshDatabase;

    public function test_owner_lists_users_owner_first(): void
    {
        $this->seed();
        User::factory()->create(['name' => 'Andi Pratama', 'role' => 'employee']);
        User::factory()->create(['name' => 'Budi Santoso', 'role' => 'employee']);

        Sanctum::actingAs(User::where('role', 'owner')->firstOrFail());

        $this->getJson('/api/users')
            ->assertOk()
            ->assertJsonCount(4, 'data')
            ->assertJsonPath('data.0.role', 'owner')
            ->assertJsonPath('data.0.name', 'Ibu Siti')
            ->assertJsonPath('data.1.name', 'Andi Pratama')
            ->assertJsonPath('data.2.name', 'Budi Santoso')
            ->assertJsonPath('data.3.name', 'Karyawan Satu');
    }

    public function test_owner_changes_employee_role(): void
    {
        $this->seed();
        $owner = User::where('role', 'owner')->firstOrFail();
        $employee = User::where('role', 'employee')->firstOrFail();

        Sanctum::actingAs($owner);

        $this->putJson("/api/users/{$employee->id}", ['role' => 'owner'])
            ->assertOk()
            ->assertJsonPath('message', 'Peran pengguna diperbarui')
            ->assertJsonPath('data.id', $employee->id)
            ->assertJsonPath('data.role', 'owner');
    }

    public function test_owner_cannot_change_own_role(): void
    {
        $this->seed();
        $owner = User::where('role', 'owner')->firstOrFail();

        Sanctum::actingAs($owner);

        $this->putJson("/api/users/{$owner->id}", ['role' => 'employee'])
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Anda tidak bisa mengubah peran akun sendiri',
            ]);
    }

    public function test_owner_cannot_delete_self(): void
    {
        $this->seed();
        $owner = User::where('role', 'owner')->firstOrFail();

        Sanctum::actingAs($owner);

        $this->deleteJson("/api/users/{$owner->id}")
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Anda tidak bisa menghapus akun sendiri',
            ]);
    }

    public function test_deleting_user_keeps_orders_and_revokes_tokens(): void
    {
        $this->seed();
        $owner = User::where('role', 'owner')->firstOrFail();
        $employee = User::where('role', 'employee')->firstOrFail();

        $employee->createToken('android');
        $order = Order::create([
            'user_id' => $employee->id,
            'order_date' => now('Asia/Jakarta'),
            'status' => 'pending',
            'total' => 15000,
        ]);

        Sanctum::actingAs($owner);

        $this->deleteJson("/api/users/{$employee->id}")
            ->assertOk()
            ->assertExactJson([
                'status' => 'success',
                'message' => 'Pengguna berhasil dihapus',
                'data' => null,
            ]);

        $this->assertDatabaseMissing('users', ['id' => $employee->id]);
        $this->assertDatabaseHas('orders', ['id' => $order->id, 'user_id' => null]);
        $this->assertDatabaseCount('personal_access_tokens', 0);
    }

    public function test_employee_cannot_manage_users(): void
    {
        $this->seed();
        $owner = User::where('role', 'owner')->firstOrFail();
        $employee = User::where('role', 'employee')->firstOrFail();

        Sanctum::actingAs($employee);

        $this->putJson("/api/users/{$owner->id}", ['role' => 'employee'])->assertForbidden();
        $this->deleteJson("/api/users/{$owner->id}")->assertForbidden();
    }
}
