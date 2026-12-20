<?php

namespace App\Http\Controllers;

use App\Http\Requests\CategoryRequest;
use App\Http\Resources\CategoryResource;
use App\Models\Category;
use App\Support\ApiResponse;
use Illuminate\Http\JsonResponse;

class CategoryController extends Controller
{
    public function index(): JsonResponse
    {
        $categories = Category::query()
            ->withCount('products')
            ->orderBy('name')
            ->get();

        return ApiResponse::success(CategoryResource::collection($categories), 'Daftar kategori');
    }

    public function store(CategoryRequest $request): JsonResponse
    {
        $category = Category::create($request->validated());
        $category->loadCount('products');

        return ApiResponse::success(
            new CategoryResource($category),
            'Kategori berhasil disimpan',
            201
        );
    }

    public function update(CategoryRequest $request, Category $category): JsonResponse
    {
        $category->update($request->validated());
        $category->loadCount('products');

        return ApiResponse::success(
            new CategoryResource($category),
            'Kategori berhasil disimpan'
        );
    }

    public function destroy(Category $category): JsonResponse
    {
        if ($category->products()->exists()) {
            return ApiResponse::error(
                'Kategori masih dipakai menu, pindahkan atau hapus menunya dulu',
                409
            );
        }

        $category->delete();

        return ApiResponse::success(null, 'Kategori berhasil dihapus');
    }
}
