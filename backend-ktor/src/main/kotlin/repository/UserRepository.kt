package com.elder.repository

import com.elder.db.UsersTable
import com.elder.domain.UserDto
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class UserRepository {
    fun create(name: String, age: Int, email: String, passwordHash: String): UserDto {
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        transaction {
            UsersTable.insert {
                it[UsersTable.id] = id
                it[UsersTable.name] = name
                it[UsersTable.age] = age
                it[UsersTable.email] = email
                it[UsersTable.passwordHash] = passwordHash
                it[UsersTable.photoBase64] = null
                it[UsersTable.createdAt] = now
            }
        }
        return findById(id)!!
    }

    fun findByEmail(email: String): Pair<String, String>? = transaction {
        UsersTable.select { UsersTable.email eq email }.limit(1).map {
            it[UsersTable.id] to it[UsersTable.passwordHash]
        }.singleOrNull()
    }

    fun findById(id: String): UserDto? = transaction {
        UsersTable.select { UsersTable.id eq id }.map {
            UserDto(
                id = it[UsersTable.id],
                name = it[UsersTable.name],
                age = it[UsersTable.age],
                email = it[UsersTable.email],
                photoBase64 = it[UsersTable.photoBase64]
            )
        }.singleOrNull()
    }

    fun updateUser(id: String, name: String, age: Int, email: String): UserDto? = transaction {
        UsersTable.update({ UsersTable.id eq id }) {
            it[UsersTable.name] = name
            it[UsersTable.age] = age
            it[UsersTable.email] = email
        }
        findById(id)
    }

    fun updatePhoto(id: String, base64: String): UserDto? = transaction {
        UsersTable.update({ UsersTable.id eq id }) {
            it[UsersTable.photoBase64] = base64
        }
        findById(id)
    }
}