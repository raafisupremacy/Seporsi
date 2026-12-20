<?php

namespace Tests\Feature;

use Tests\TestCase;

class ApiEnvelopeTest extends TestCase
{
    public function test_unauthenticated_request_returns_json_envelope(): void
    {
        $this->getJson('/api/dashboard')
            ->assertStatus(401)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Sesi berakhir, silakan masuk lagi',
            ]);
    }

    public function test_unknown_route_returns_404_envelope(): void
    {
        $this->getJson('/api/tidak-ada')
            ->assertStatus(404)
            ->assertExactJson([
                'status' => 'error',
                'message' => 'Data tidak ditemukan',
            ]);
    }
}
