package com.elder.config

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.*

object JwtConfig {
    private const val secret = "super-secret-key-ktor"
    private const val issuer = "com.elder.backend"
    private const val audience = "com.elder.audience"
    const val realm = "ktor sample app"
    private val algorithm = Algorithm.HMAC256(secret)

    fun generateToken(userId: String): String =
        JWT.create().withIssuer(issuer).withAudience(audience).withClaim("uid", userId).withExpiresAt(Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000)).sign(algorithm)

    fun configure(app: Application) {
        app.install(Authentication) {
            jwt {
                realm = JwtConfig.realm
                verifier(JWT.require(algorithm).withIssuer(issuer).withAudience(audience).build())
                validate { credential ->
                    if (credential.payload.getClaim("uid").asString().isNullOrEmpty()) null else JWTPrincipal(credential.payload)
                }
            }
        }
    }
}