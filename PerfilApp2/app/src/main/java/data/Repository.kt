package com.elder.perfilapp.data

import android.content.Context

class Repository(private val ctx: Context, private val api: ApiService) {
    suspend fun register(name: String, age: Int, email: String, password: String) = api.register(RegisterRequest(name, age, email, password))
    suspend fun login(email: String, password: String): String {
        val t = api.login(LoginRequest(email, password)).token
        TokenStore.save(ctx, "Bearer $t")
        return t
    }
    suspend fun me(): UserDto? {
        val tk = TokenStore.read(ctx) ?: return null
        return api.me(tk)
    }
    suspend fun updateUser(name: String, age: Int, email: String): UserDto? {
        val tk = TokenStore.read(ctx) ?: return null
        return api.updateMe(tk, UpdateUserRequest(name, age, email))
    }
    suspend fun updatePhoto(base64: String): UserDto? {
        val tk = TokenStore.read(ctx) ?: return null
        return api.updatePhoto(tk, UpdatePhotoRequest(base64))
    }
}