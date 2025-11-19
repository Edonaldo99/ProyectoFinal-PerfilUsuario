package com.elder

import com.elder.config.JwtConfig
import com.elder.db.DatabaseFactory
import com.elder.routes.authRoutes
import com.elder.routes.userRoutes
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(Netty, port = 8080) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) { json() }
    install(CORS) { anyHost() }
    DatabaseFactory.init()
    JwtConfig.configure(this)
    routing {
        get("/health") { call.respond(mapOf("status" to "ok")) }
        authRoutes()
        authenticate {
            userRoutes()
        }
    }
}