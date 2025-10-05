package com.example.proyectomovil.domain.model

import com.example.proyectomovil.data.local.entity.CategoryEntity

data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String,
    val color: Long
) {
    fun toEntity(): CategoryEntity {
        return CategoryEntity(
            id = id,
            name = name,
            icon = icon,
            color = color
        )
    }

    companion object {
        fun fromEntity(entity: CategoryEntity): Category {
            return Category(
                id = entity.id,
                name = entity.name,
                icon = entity.icon,
                color = entity.color
            )
        }
    }

    fun isValid(): Boolean {
        return name.isNotBlank() && icon.isNotBlank()
    }
}