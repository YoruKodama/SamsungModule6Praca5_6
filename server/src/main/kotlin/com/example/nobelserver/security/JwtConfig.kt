package com.example.nobelserver.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.Date

object JwtConfig {
    private const val SECRET = "nobelprize-secret-key-32-chars-1234"
    private const val ISSUER = "ktor-app"
    private const val AUDIENCE = "mobile-app"
    private const val EXPIRATION = 30 * 60 * 1000L

    val verifier = JWT
        .require(Algorithm.HMAC256(SECRET))
        .withIssuer(ISSUER)
        .withAudience(AUDIENCE)
        .build()

    fun generateToken(username: String, role: String): String {
        return JWT.create()
            .withIssuer(ISSUER)
            .withAudience(AUDIENCE)
            .withClaim("username", username)
            .withClaim("role", role)
            .withExpiresAt(Date(System.currentTimeMillis() + EXPIRATION))
            .sign(Algorithm.HMAC256(SECRET))
    }
}
