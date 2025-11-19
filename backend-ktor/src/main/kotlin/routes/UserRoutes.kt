package com.elder.routes

import com.elder.domain.UpdatePhotoRequest
import com.elder.domain.UpdateUserRequest
import com.elder.repository.UserRepository
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.userRoutes() {
    val repo = UserRepository()
    route("/api/users") {
        get("/me") {
            val principal = call.principal<JWTPrincipal>()!!
            val uid = principal.payload.getClaim("uid").asString()
            val user = repo.findById(uid)
            call.respond(user ?: mapOf("error" to "not_found"))
        }
        put("/me") {
            val principal = call.principal<JWTPrincipal>()!!
            val uid = principal.payload.getClaim("uid").asString()
            val req = call.receive<UpdateUserRequest>()
            val updated = repo.updateUser(uid, req.name, req.age, req.email)
            call.respond(updated ?: mapOf("error" to "not_found"))
        }
        put("/me/photo") {
            val principal = call.principal<JWTPrincipal>()!!
            val uid = principal.payload.getClaim("uid").asString()
            val req = call.receive<UpdatePhotoRequest>()
            val updated = repo.updatePhoto(uid, req.photoBase64)
            call.respond(updated ?: mapOf("error" to "not_found"))
        }
    }
}