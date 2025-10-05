package com.example.proyectomovil.domain.model

import com.example.proyectomovil.data.local.entity.UserEntity
import java.time.LocalDateTime

data class User(
    val id: Long = 0,
    val name: String,
    val email: String,
    val password: String,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    fun toEntity(): UserEntity {
        return UserEntity(
            id = id,
            name = name,
            email = email,
            password = password,
            createdAt = createdAt.toString()
        )
    }

    companion object {
        fun fromEntity(entity: UserEntity): User {
            return User(
                id = entity.id,
                name = entity.name,
                email = entity.email,
                password = entity.password,
                createdAt = LocalDateTime.parse(entity.createdAt)
            )
        }
    }

    fun isValid(): Boolean {
        return name.isNotBlank() &&
               email.isNotBlank() &&
               email.contains("@") &&
               password.length >= 6
    }
}
