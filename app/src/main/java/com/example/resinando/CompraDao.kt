package com.example.resinando

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CompraDao {

    @Insert
    suspend fun insert(compra: Compras)

    @Query("SELECT * FROM compras ORDER BY id DESC")
    suspend fun obtenerCompras(): List<Compras>
}