package com.elder.perfilapp.data

import retrofit2.http.*

interface ApiService {
    @POST("/api/auth/register")
    suspend fun register(@Body body: RegisterRequest): UserDto

    @POST("/api/auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @GET("/api/users/me")
    suspend fun me(@Header("Authorization") token: String): UserDto

    @PUT("/api/users/me")
    suspend fun updateMe(@Header("Authorization") token: String, @Body body: UpdateUserRequest): UserDto

    @PUT("/api/users/me/photo")
    suspend fun updatePhoto(@Header("Authorization") token: String, @Body body: UpdatePhotoRequest): UserDto
}
