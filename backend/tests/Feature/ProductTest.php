<?php

namespace Tests\Feature;

use App\Models\Category;
use App\Models\Order;
use App\Models\OrderDetail;
use App\Models\Product;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Storage;
use Laravel\Sanctum\Sanctum;
use Tests\TestCase;

class ProductTest extends TestCase
{
    use RefreshDatabase;

    private function actingAsOwner(): void
    {
        $this->seed();
        Sanctum::actingAs(User::where('role', 'owner')->firstOrFail());
    }

    public function test_list_products_supports_search_and_category(): void
    {
        $this->actingAsOwner();

        $minuman = Category::where('name', 'Minuman')->firstOrFail();

        $this->getJson('/api/products?search=nasi')
            ->assertOk()
            ->assertJsonCount(4, 'data')
            ->assertJsonPath('data.0.name', 'Nasi ayam goreng')
            ->assertJsonPath('data.1.name', 'Nasi goreng')
            ->assertJsonPath('data.2.name', 'Nasi ikan')
            ->assertJsonPath('data.3.name', 'Nasi telur');

        $this->getJson("/api/products?category_id={$minuman->id}")
            ->assertOk()
            ->assertJsonCount(2, 'data')
            ->assertJsonPath('data.0.name', 'Air mineral')
            ->assertJsonPath('data.1.name', 'Es teh manis');
    }

    public function test_list_products_available_filter(): void
    {
        $this->actingAsOwner();

        Product::where('name', 'Nasi ikan')->update(['is_available' => false]);

        $response = $this->getJson('/api/products?available=1')
            ->assertOk()
            ->assertJsonCount(6, 'data');

        $names = collect($response->json('data'))->pluck('name')->all();
        $this->assertNotContains('Nasi ikan', $names);
    }

    public function test_owner_creates_product_with_image(): void
    {
        $this->actingAsOwner();
        Storage::fake('public');

        $category = Category::where('name', 'Makanan utama')->firstOrFail();

        $response = $this->post('/api/products', [
            'name' => 'Nasi pecel lele',
            'price' => 14000,
            'category_id' => $category->id,
            'description' => 'Lele goreng dengan sambal pecel',
            'image' => UploadedFile::fake()->image('a.jpg'),
        ], ['Accept' => 'application/json']);

        $response->assertCreated()
            ->assertJsonPath('message', 'Menu berhasil disimpan')
            ->assertJsonPath('data.name', 'Nasi pecel lele')
            ->assertJsonPath('data.price', 14000)
            ->assertJsonPath('data.is_available', true);

        $this->assertIsInt($response->json('data.price'));

        $product = Product::where('name', 'Nasi pecel lele')->firstOrFail();
        $this->assertNotNull($product->image);
        Storage::disk('public')->assertExists($product->image);
    }

    public function test_product_validation_messages(): void
    {
        $this->actingAsOwner();

        $this->postJson('/api/products', [
            'name' => 'Menu uji',
            'price' => 0,
        ])
            ->assertStatus(422)
            ->assertJsonPath('errors.price.0', 'Harga harus lebih dari 0')
            ->assertJsonPath('errors.category_id.0', 'Pilih kategori dulu');
    }

    public function test_update_product_via_post_method_spoofing_replaces_image(): void
    {
        $this->actingAsOwner();
        Storage::fake('public');

        $product = Product::where('name', 'Nasi ayam goreng')->firstOrFail();
        $oldPath = UploadedFile::fake()->image('old.jpg')->store('products', 'public');
        $product->update(['image' => $oldPath]);
        Storage::disk('public')->assertExists($oldPath);

        $response = $this->post("/api/products/{$product->id}", [
            '_method' => 'PUT',
            'name' => 'Nasi ayam goreng spesial',
            'price' => 16000,
            'category_id' => $product->category_id,
            'image' => UploadedFile::fake()->image('new.png'),
        ], ['Accept' => 'application/json']);

        $response->assertOk()
            ->assertJsonPath('message', 'Menu berhasil disimpan')
            ->assertJsonPath('data.name', 'Nasi ayam goreng spesial')
            ->assertJsonPath('data.price', 16000);

        $product->refresh();
        Storage::disk('public')->assertMissing($oldPath);
        Storage::disk('public')->assertExists($product->image);
    }

    public function test_employee_can_toggle_availability_but_not_edit(): void
    {
        $this->seed();
        Sanctum::actingAs(User::where('role', 'employee')->firstOrFail());

        $product = Product::where('name', 'Nasi ikan')->firstOrFail();

        $this->putJson("/api/products/{$product->id}/availability", [
            'is_available' => false,
        ])
            ->assertOk()
            ->assertJsonPath('message', 'Ketersediaan menu diperbarui')
            ->assertJsonPath('data.is_available', false);

        $this->post("/api/products/{$product->id}", [
            '_method' => 'PUT',
            'name' => 'Ubah paksa',
            'price' => 20000,
            'category_id' => $product->category_id,
        ], ['Accept' => 'application/json'])
            ->assertForbidden()
            ->assertJsonPath('message', 'Anda tidak punya akses ke fitur ini');
    }

    public function test_deleting_ordered_product_returns_409(): void
    {
        $this->actingAsOwner();

        $owner = User::where('role', 'owner')->firstOrFail();
        $product = Product::where('name', 'Nasi ayam goreng')->firstOrFail();

        $order = Order::create([
            'user_id' => $owner->id,
            'order_date' => now('Asia/Jakarta'),
            'status' => 'pending',
            'total' => 15000,
        ]);

        OrderDetail::create([
            'order_id' => $order->id,
            'product_id' => $product->id,
            'quantity' => 1,
            'price' => 15000,
            'subtotal' => 15000,
        ]);

        $this->deleteJson("/api/products/{$product->id}")
            ->assertStatus(409)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Menu sudah pernah dipesan, tandai habis saja',
            ]);
    }

    public function test_owner_can_delete_unordered_product_and_its_image(): void
    {
        $this->actingAsOwner();
        Storage::fake('public');

        $product = Product::where('name', 'Air mineral')->firstOrFail();
        $imagePath = UploadedFile::fake()->image('air.jpg')->store('products', 'public');
        $product->update(['image' => $imagePath]);

        $this->deleteJson("/api/products/{$product->id}")
            ->assertOk()
            ->assertExactJson([
                'status' => 'success',
                'message' => 'Menu berhasil dihapus',
                'data' => null,
            ]);

        Storage::disk('public')->assertMissing($imagePath);
        $this->assertDatabaseMissing('products', ['id' => $product->id]);
    }
}
