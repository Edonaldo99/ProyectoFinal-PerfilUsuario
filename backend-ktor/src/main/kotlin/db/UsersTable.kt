package com.elder.db

import org.jetbrains.exposed.sql.Table

object UsersTable : Table("users") {
    val id = varchar("id", 36)
    val name = varchar("name", 120)
    val age = integer("age")
    val email = varchar("email", 200).uniqueIndex()
    val passwordHash = text("password_hash")
    val photoBase64 = text("photo_base64").nullable()
    val createdAt = long("created_at")
    override val primaryKey = PrimaryKey(id)
}