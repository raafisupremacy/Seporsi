package com.seporsi.app.core.network.dto

import com.google.gson.annotations.SerializedName

data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
)

val UserDto.isOwner: Boolean
    get() = role == "owner"

data class LoginDto(
    val token: String,
    val user: UserDto,
)

data class LoginRequestDto(
    val email: String,
    val password: String,
)

data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String,
)

data class UpdateUserRoleRequestDto(
    val role: String,
)
