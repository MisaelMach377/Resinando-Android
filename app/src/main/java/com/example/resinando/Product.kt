package com.example.resinando

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val price: Double,
    val imageResId: Int,
    var quantity: Int = 1 // Campo para la cantidad del producto
)
