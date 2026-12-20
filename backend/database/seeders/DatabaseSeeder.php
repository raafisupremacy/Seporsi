<?php

namespace Database\Seeders;

use App\Models\Category;
use App\Models\Product;
use App\Models\User;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        User::create([
            'name' => 'Ibu Siti',
            'email' => 'pemilik@seporsi.test',
            'password' => 'password',
            'role' => 'owner',
        ]);

        User::create([
            'name' => 'Karyawan Satu',
            'email' => 'karyawan@seporsi.test',
            'password' => 'password',
            'role' => 'employee',
        ]);

        $makananUtama = Category::create(['name' => 'Makanan utama']);
        Category::create(['name' => 'Makanan ringan']);
        $minuman = Category::create(['name' => 'Minuman']);

        $products = [
            [
                'category_id' => $makananUtama->id,
                'name' => 'Nasi ayam goreng',
                'price' => 15000,
                'description' => 'Nasi putih dengan ayam goreng',
            ],
            [
                'category_id' => $makananUtama->id,
                'name' => 'Nasi telur',
                'price' => 10000,
                'description' => 'Nasi putih dengan telur',
            ],
            [
                'category_id' => $makananUtama->id,
                'name' => 'Nasi ikan',
                'price' => 15000,
                'description' => 'Nasi putih dengan ikan',
            ],
            [
                'category_id' => $makananUtama->id,
                'name' => 'Nasi goreng',
                'price' => 13000,
                'description' => null,
            ],
            [
                'category_id' => $makananUtama->id,
                'name' => 'Mi goreng',
                'price' => 12000,
                'description' => null,
            ],
            [
                'category_id' => $minuman->id,
                'name' => 'Es teh manis',
                'price' => 4000,
                'description' => null,
            ],
            [
                'category_id' => $minuman->id,
                'name' => 'Air mineral',
                'price' => 4000,
                'description' => null,
            ],
        ];

        foreach ($products as $product) {
            Product::create($product + [
                'image' => null,
                'is_available' => true,
            ]);
        }
    }
}
