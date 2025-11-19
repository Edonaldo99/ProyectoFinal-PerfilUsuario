package com.elder.service

import at.favre.lib.crypto.bcrypt.BCrypt
import com.elder.repository.UserRepository
import com.elder.domain.UserDto

class AuthService(private val repo: UserRepository) {
    fun register(name: String, age: Int, email: String, password: String): UserDto {
        val hash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        return repo.create(name, age, email, hash)
    }

    fun login(email: String, password: String): String? {
        val pair = repo.findByEmail(email) ?: return null
        val verified = BCrypt.verifyer().verify(password.toCharArray(), pair.second).verified
        return if (verified) pair.first else null
    }
}