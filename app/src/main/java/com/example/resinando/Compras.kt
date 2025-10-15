package com.example.resinando

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity (tableName = "compras")
data class Compras (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fecha: String,
    val total: Double,
    val productos: String // Guardaremos el resumen de productos como texto
)