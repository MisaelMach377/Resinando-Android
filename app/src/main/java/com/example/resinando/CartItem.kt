package com.example.resinando

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "carrito_items")
data class CartItem(
    // Usamos el ID del producto como clave primaria para evitar duplicados.
    @PrimaryKey
    val productId: Int,
    val name: String,
    val price: Double,
    val imageResId: Int,
    var quantity: Int
)
