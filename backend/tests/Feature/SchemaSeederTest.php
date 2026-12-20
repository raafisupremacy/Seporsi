<?php

namespace Tests\Feature;

use App\Models\Category;
use App\Models\Product;
use Illuminate\Database\QueryException;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class SchemaSeederTest extends TestCase
{
    use RefreshDatabase;

    public function test_seeder_creates_owner_employee_categories_and_menu(): void
    {
        $this->seed();

        $this->assertDatabaseHas('users', [
            'name' => 'Ibu Siti',
            'email' => 'pemilik@seporsi.test',
            'role' => 'owner',
        ]);
        $this->assertDatabaseHas('users', [
            'name' => 'Karyawan Satu',
            'email' => 'karyawan@seporsi.test',
            'role' => 'employee',
        ]);
        $this->assertSame(3, Category::count());
        $this->assertSame(7, Product::count());
        $this->assertEquals(15000, Product::where('name', 'Nasi ayam goreng')->value('price'));
    }

    public function test_deleting_category_with_products_is_restricted(): void
    {
        $this->seed();

        $this->expectException(QueryException::class);

        Category::where('name', 'Minuman')->firstOrFail()->delete();
    }
}
