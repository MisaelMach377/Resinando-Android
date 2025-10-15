package com.example.resinando

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query


@Dao
interface UsuarioDao {

@Insert
suspend fun insert(item: Usuario)

    @Query("SELECT * FROM usuarios WHERE email = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): Usuario?
}