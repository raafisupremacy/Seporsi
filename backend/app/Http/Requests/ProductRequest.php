<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class ProductRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    protected function prepareForValidation(): void
    {
        if ($this->has('is_available')) {
            $parsed = filter_var($this->input('is_available'), FILTER_VALIDATE_BOOLEAN, FILTER_NULL_ON_FAILURE);
            if ($parsed !== null) {
                $this->merge(['is_available' => $parsed]);
            }
        }
    }

    /**
     * @return array<string, mixed>
     */
    public function rules(): array
    {
        return [
            'name' => ['required', 'string', 'max:100'],
            'price' => ['required', 'integer', 'min:1', 'max:10000000'],
            'category_id' => ['required', 'integer', 'exists:categories,id'],
            'description' => ['nullable', 'string', 'max:500'],
            'image' => ['nullable', 'file', 'mimes:jpg,jpeg,png,webp', 'max:2048'],
            'is_available' => ['sometimes', 'boolean'],
        ];
    }

    /**
     * @return array<string, string>
     */
    public function messages(): array
    {
        return [
            'name.required' => 'Nama menu wajib diisi',
            'name.max' => 'Nama menu maksimal 100 karakter',
            'price.required' => 'Harga harus lebih dari 0',
            'price.integer' => 'Harga harus lebih dari 0',
            'price.min' => 'Harga harus lebih dari 0',
            'price.max' => 'Harga maksimal Rp10.000.000',
            'category_id.required' => 'Pilih kategori dulu',
            'category_id.integer' => 'Pilih kategori dulu',
            'category_id.exists' => 'Pilih kategori dulu',
            'description.max' => 'Deskripsi maksimal 500 karakter',
            'image.file' => 'Foto harus JPG, PNG, atau WEBP maksimal 2 MB',
            'image.mimes' => 'Foto harus JPG, PNG, atau WEBP maksimal 2 MB',
            'image.max' => 'Foto harus JPG, PNG, atau WEBP maksimal 2 MB',
        ];
    }
}
