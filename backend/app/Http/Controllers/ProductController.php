<?php

namespace App\Http\Controllers;

use App\Http\Requests\AvailabilityRequest;
use App\Http\Requests\ProductRequest;
use App\Http\Resources\ProductResource;
use App\Models\Product;
use App\Support\ApiResponse;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Storage;

class ProductController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $query = Product::query()->with('category');

        $search = trim((string) $request->query('search', ''));
        if ($search !== '') {
            $query->whereRaw('LOWER(name) LIKE ?', ['%'.mb_strtolower($search).'%']);
        }

        $categoryId = $request->query('category_id');
        if ($categoryId !== null && $categoryId !== '') {
            $query->where('category_id', (int) $categoryId);
        }

        $available = $request->query('available');
        if ($available === '1' || $available === 'true') {
            $query->where('is_available', true);
        }

        $products = $query->orderBy('name')->get();

        return ApiResponse::success(ProductResource::collection($products), 'Daftar menu');
    }

    public function show(Product $product): JsonResponse
    {
        $product->load('category');

        return ApiResponse::success(new ProductResource($product), 'Detail menu');
    }

    public function store(ProductRequest $request): JsonResponse
    {
        $data = $request->validated();

        $imagePath = null;
        if ($request->hasFile('image')) {
            $imagePath = $request->file('image')->store('products', 'public');
        }

        $product = Product::create([
            'category_id' => $data['category_id'],
            'name' => $data['name'],
            'price' => $data['price'],
            'description' => $data['description'] ?? null,
            'image' => $imagePath,
            'is_available' => $data['is_available'] ?? true,
        ]);

        $product->load('category');

        return ApiResponse::success(
            new ProductResource($product),
            'Menu berhasil disimpan',
            201
        );
    }

    public function update(ProductRequest $request, Product $product): JsonResponse
    {
        $data = $request->validated();
        $oldImage = $product->image;
        $newImage = $oldImage;

        if ($request->hasFile('image')) {
            $newImage = $request->file('image')->store('products', 'public');
        }

        $product->update([
            'category_id' => $data['category_id'],
            'name' => $data['name'],
            'price' => $data['price'],
            'description' => array_key_exists('description', $data) ? $data['description'] : $product->description,
            'image' => $newImage,
            'is_available' => array_key_exists('is_available', $data) ? $data['is_available'] : $product->is_available,
        ]);

        if ($request->hasFile('image') && $oldImage) {
            Storage::disk('public')->delete($oldImage);
        }

        $product->load('category');

        return ApiResponse::success(
            new ProductResource($product),
            'Menu berhasil disimpan'
        );
    }

    public function updateAvailability(AvailabilityRequest $request, Product $product): JsonResponse
    {
        $product->update([
            'is_available' => $request->boolean('is_available'),
        ]);

        $product->load('category');

        return ApiResponse::success(
            new ProductResource($product),
            'Ketersediaan menu diperbarui'
        );
    }

    public function destroy(Product $product): JsonResponse
    {
        if ($product->orderDetails()->exists()) {
            return ApiResponse::error(
                'Menu sudah pernah dipesan, tandai habis saja',
                409
            );
        }

        $imagePath = $product->image;
        $product->delete();

        if ($imagePath) {
            Storage::disk('public')->delete($imagePath);
        }

        return ApiResponse::success(null, 'Menu berhasil dihapus');
    }
}
