package com.elder.perfilapp.data

data class RegisterRequest(val name: String, val age: Int, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class TokenResponse(val token: String)
data class UserDto(val id: String, val name: String, val age: Int, val email: String, val photoBase64: String?)
data class UpdateUserRequest(val name: String, val age: Int, val email: String)
data class UpdatePhotoRequest(val photoBase64: String)