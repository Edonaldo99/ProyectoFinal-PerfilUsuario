package com.elder.routes

import com.elder.config.JwtConfig
import com.elder.domain.LoginRequest
import com.elder.domain.RegisterRequest
import com.elder.domain.TokenResponse
import com.elder.service.AuthService
import com.elder.repository.UserRepository
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes() {
    val repo = UserRepository()
    val service = AuthService(repo)

    route("/api/auth") {
        post("/register") {
            val req = call.receive<RegisterRequest>()
            val user = service.register(req.name, req.age, req.email, req.password)
            call.respond(user)
        }
        post("/login") {
            val req = call.receive<LoginRequest>()
            val userId = service.login(req.email, req.password)
            if (userId == null) call.respond(mapOf("error" to "invalid_credentials"))
            else call.respond(TokenResponse(JwtConfig.generateToken(userId)))
        }
    }
}