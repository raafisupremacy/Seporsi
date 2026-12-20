<?php

use App\Http\Controllers\AuthController;
use App\Support\ApiResponse;
use Illuminate\Support\Facades\Route;

Route::post('/register', [AuthController::class, 'register']);
Route::post('/login', [AuthController::class, 'login']);

Route::middleware('auth:sanctum')->group(function () {
    Route::post('/logout', [AuthController::class, 'logout']);
    Route::get('/dashboard', fn () => ApiResponse::success(null));

    Route::middleware('role:owner')->group(function () {
        Route::get('/users', fn () => ApiResponse::success([]));
    });
});
