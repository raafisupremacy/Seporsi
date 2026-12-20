<?php

namespace Tests\Feature;

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class AuthTest extends TestCase
{
    use RefreshDatabase;

    public function test_register_creates_employee_without_returning_password(): void
    {
        $this->postJson('/api/register', [
            'name' => 'Andi Pratama',
            'email' => 'andi@seporsi.test',
            'password' => 'rahasia123',
            'password_confirmation' => 'rahasia123',
        ])
            ->assertCreated()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('message', 'Akun berhasil dibuat, silakan masuk')
            ->assertJsonPath('data.name', 'Andi Pratama')
            ->assertJsonPath('data.email', 'andi@seporsi.test')
            ->assertJsonPath('data.role', 'employee')
            ->assertJsonMissingPath('data.password');
    }

    public function test_register_rejects_duplicate_email_and_mismatched_confirmation(): void
    {
        User::factory()->create(['email' => 'andi@seporsi.test']);

        $this->postJson('/api/register', [
            'name' => 'A',
            'email' => 'andi@seporsi.test',
            'password' => 'rahasia123',
            'password_confirmation' => 'beda12345',
        ])
            ->assertStatus(422)
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('message', 'Data yang dikirim belum valid')
            ->assertJsonPath('errors.email.0', 'Email sudah digunakan')
            ->assertJsonPath('errors.password.0', 'Konfirmasi password tidak sama');
    }

    public function test_login_returns_token_and_user(): void
    {
        $this->seed();

        $this->postJson('/api/login', [
            'email' => 'pemilik@seporsi.test',
            'password' => 'password',
        ])
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('message', 'Berhasil masuk')
            ->assertJsonStructure([
                'status',
                'message',
                'data' => [
                    'token',
                    'user' => ['id', 'name', 'email', 'role'],
                ],
            ])
            ->assertJsonPath('data.user.role', 'owner');
    }

    public function test_login_with_wrong_password_returns_401(): void
    {
        $this->seed();

        $this->postJson('/api/login', [
            'email' => 'pemilik@seporsi.test',
            'password' => 'salah',
        ])
            ->assertStatus(401)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Email atau password salah',
            ]);
    }

    public function test_logout_revokes_current_token(): void
    {
        $this->seed();

        $token = $this->postJson('/api/login', [
            'email' => 'karyawan@seporsi.test',
            'password' => 'password',
        ])->json('data.token');

        $this->withToken($token)
            ->postJson('/api/logout')
            ->assertOk()
            ->assertExactJson([
                'status' => 'success',
                'message' => 'Berhasil keluar',
                'data' => null,
            ]);

        $this->assertDatabaseCount('personal_access_tokens', 0);
    }

    public function test_employee_gets_403_on_owner_route(): void
    {
        $this->seed();

        Sanctum::actingAs(User::where('role', 'employee')->firstOrFail());

        $this->getJson('/api/users')
            ->assertForbidden()
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Anda tidak punya akses ke fitur ini',
            ]);
    }
}
