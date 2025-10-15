package com.example.resinando

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductDao {

    // Inserta una lista de productos. Si ya existen, no hace nada.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(products: List<Product>)

    // Obtiene TODOS los productos de la tabla, ordenados por ID.
    @Query("SELECT * FROM productos ORDER BY id ASC")
    suspend fun getAllProducts(): List<Product>
}
