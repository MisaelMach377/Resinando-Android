package com.example.resinando

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
@PrimaryKey(autoGenerate = true)
    val id:Int=0,
    val nombres: String,
    val apellidos: String,
    val email: String,
    val password: String
)