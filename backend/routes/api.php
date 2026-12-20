<?php

use App\Support\ApiResponse;
use Illuminate\Support\Facades\Route;

Route::middleware('auth:sanctum')->get('/dashboard', fn () => ApiResponse::success(null));
