package com.example.resinando

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface CartDao {
    // Obtiene todos los items del carrito
    @Query("SELECT * FROM carrito_items")
    suspend fun getAllCartItems(): List<CartItem>

    // Inserta un item. Si ya existe, lo reemplaza.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: CartItem)

    // Actualiza un item existente (para cambiar la cantidad)
    @Update
    suspend fun updateItem(item: CartItem)

    // Elimina un item específico del carrito
    @Query("DELETE FROM carrito_items WHERE productId = :productId")
    suspend fun deleteItemById(productId: Int)

    // Limpia todo el carrito (muy útil después de una compra)
    @Query("DELETE FROM carrito_items")
    suspend fun clearCart()

    // Busca un item por su ID
    @Query("SELECT * FROM carrito_items WHERE productId = :productId")
    suspend fun getItemById(productId: Int): CartItem?
}
