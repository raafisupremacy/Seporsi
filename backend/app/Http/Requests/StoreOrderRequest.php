<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class StoreOrderRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    /**
     * @return array<string, mixed>
     */
    public function rules(): array
    {
        return [
            'customer_name' => ['nullable', 'string', 'max:100'],
            'customer_phone' => ['nullable', 'string', 'max:20'],
            'notes' => ['nullable', 'string', 'max:255'],
            'items' => ['required', 'array', 'min:1'],
            'items.*.product_id' => ['required', 'integer', 'distinct', 'exists:products,id'],
            'items.*.quantity' => ['required', 'integer', 'min:1', 'max:99'],
        ];
    }

    /**
     * @return array<string, string>
     */
    public function messages(): array
    {
        return [
            'customer_name.max' => 'Nama pelanggan maksimal 100 karakter',
            'customer_phone.max' => 'Nomor telepon maksimal 20 karakter',
            'notes.max' => 'Catatan maksimal 255 karakter',
            'items.required' => 'Pilih minimal satu menu',
            'items.array' => 'Pilih minimal satu menu',
            'items.min' => 'Pilih minimal satu menu',
            'items.*.product_id.required' => 'Menu wajib dipilih',
            'items.*.product_id.distinct' => 'Menu tidak boleh duplikat dalam satu pesanan',
            'items.*.product_id.exists' => 'Menu tidak ditemukan',
            'items.*.quantity.required' => 'Jumlah wajib diisi',
            'items.*.quantity.integer' => 'Jumlah harus berupa angka',
            'items.*.quantity.min' => 'Jumlah minimal 1',
            'items.*.quantity.max' => 'Jumlah maksimal 99',
        ];
    }
}
