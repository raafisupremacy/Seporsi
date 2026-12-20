<?php

namespace Tests\Feature;

use App\Models\Category;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class CategoryTest extends TestCase
{
    use RefreshDatabase;

    private function actingAsOwner(): void
    {
        $this->seed();
        Sanctum::actingAs(User::where('role', 'owner')->firstOrFail());
    }

    public function test_list_categories_sorted_alphabetically_with_counts(): void
    {
        $this->actingAsOwner();

        $this->getJson('/api/categories')
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonCount(3, 'data')
            ->assertJsonPath('data.0.name', 'Makanan ringan')
            ->assertJsonPath('data.0.products_count', 0)
            ->assertJsonPath('data.1.name', 'Makanan utama')
            ->assertJsonPath('data.1.products_count', 5)
            ->assertJsonPath('data.2.name', 'Minuman')
            ->assertJsonPath('data.2.products_count', 2);
    }

    public function test_owner_can_create_and_update_category(): void
    {
        $this->actingAsOwner();

        $created = $this->postJson('/api/categories', ['name' => 'Gorengan'])
            ->assertCreated()
            ->assertJsonPath('message', 'Kategori berhasil disimpan')
            ->assertJsonPath('data.name', 'Gorengan')
            ->assertJsonPath('data.products_count', 0);

        $id = $created->json('data.id');

        $this->putJson("/api/categories/{$id}", ['name' => 'Camilan'])
            ->assertOk()
            ->assertJsonPath('message', 'Kategori berhasil disimpan')
            ->assertJsonPath('data.name', 'Camilan');
    }

    public function test_category_name_must_be_unique(): void
    {
        $this->actingAsOwner();

        $this->postJson('/api/categories', ['name' => 'Minuman'])
            ->assertStatus(422)
            ->assertJsonPath('errors.name.0', 'Nama kategori sudah ada');
    }

    public function test_deleting_category_with_products_returns_409(): void
    {
        $this->actingAsOwner();

        $minuman = Category::where('name', 'Minuman')->firstOrFail();

        $this->deleteJson("/api/categories/{$minuman->id}")
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Kategori masih dipakai menu, pindahkan atau hapus menunya dulu',
            ]);
    }

    public function test_owner_can_delete_empty_category(): void
    {
        $this->actingAsOwner();

        $ringan = Category::where('name', 'Makanan ringan')->firstOrFail();

        $this->deleteJson("/api/categories/{$ringan->id}")
            ->assertOk()
            ->assertExactJson([
                'status' => 'success',
                'message' => 'Kategori berhasil dihapus',
                'data' => null,
            ]);
    }

    public function test_employee_cannot_create_category(): void
    {
        $this->seed();
        Sanctum::actingAs(User::where('role', 'employee')->firstOrFail());

        $this->postJson('/api/categories', ['name' => 'Gorengan'])
            ->assertForbidden()
            ->assertJsonPath('message', 'Anda tidak punya akses ke fitur ini');
    }
}
