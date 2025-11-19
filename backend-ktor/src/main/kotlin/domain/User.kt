package com.elder.domain

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val age: Int,
    val email: String,
    val photoBase64: String?
)

@Serializable
data class RegisterRequest(
    val name: String,
    val age: Int,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class TokenResponse(
    val token: String
)

@Serializable
data class UpdateUserRequest(
    val name: String,
    val age: Int,
    val email: String
)

@Serializable
data class UpdatePhotoRequest(
    val photoBase64: String
)