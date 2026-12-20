<?php

namespace App\Http\Controllers;

use App\Http\Requests\UpdateUserRoleRequest;
use App\Http\Resources\UserResource;
use App\Models\User;
use App\Support\ApiResponse;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class UserController extends Controller
{
    public function index(): JsonResponse
    {
        $users = User::query()
            ->orderByRaw("CASE WHEN role = 'owner' THEN 0 ELSE 1 END")
            ->orderBy('name')
            ->get();

        return ApiResponse::success(UserResource::collection($users), 'Daftar pengguna');
    }

    public function update(UpdateUserRoleRequest $request, User $user): JsonResponse
    {
        if ($user->id === $request->user()?->id) {
            return ApiResponse::error('Anda tidak bisa mengubah peran akun sendiri', 409);
        }

        $user->update([
            'role' => $request->validated('role'),
        ]);

        return ApiResponse::success(new UserResource($user), 'Peran pengguna diperbarui');
    }

    public function destroy(Request $request, User $user): JsonResponse
    {
        if ($user->id === $request->user()?->id) {
            return ApiResponse::error('Anda tidak bisa menghapus akun sendiri', 409);
        }

        $user->tokens()->delete();
        $user->delete();

        return ApiResponse::success(null, 'Pengguna berhasil dihapus');
    }
}
