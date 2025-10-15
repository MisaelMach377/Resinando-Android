package com.example.resinando

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        // --- Referencias a las vistas ---
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val ivCart = findViewById<ImageView>(R.id.ivCart)
        val ivLogout = findViewById<ImageView>(R.id.ivlogout)
        val ivInstagram = findViewById<ImageView>(R.id.ivInstagram)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerProducts)

        // --- Obtener DAOs de Room ---
        val productDao = AppDatabase.getOrCreateInstance(this).productDao()
        val cartDao = AppDatabase.getOrCreateInstance(this).cartDao() // Obtenemos el nuevo DAO del carrito

        // --- Lógica del Saludo de Bienvenida ---
        val userName = intent.getStringExtra("USER_NAME") // Obtener el nombre que enviaste desde MainActivity
        tvWelcome.text = if (!userName.isNullOrEmpty()) {
            "¡Hola, $userName! 👋"
        } else {
            "¡Bienvenido a Resinando Shop!"
        }

        // --- LÓGICA PARA CARGAR PRODUCTOS Y CONFIGURAR EL ADAPTADOR ---
        lifecycleScope.launch {
            // 1. Obtenemos los productos de la base de datos en un hilo de fondo.
            val productos = withContext(Dispatchers.IO) {
                productDao.getAllProducts()
            }

            // 2. Configuramos el RecyclerView y su listener en el hilo principal.
            recyclerView.layoutManager = GridLayoutManager(this@WelcomeActivity, 2)
            recyclerView.adapter = ProductAdapter(productos) { product ->
                //
                // --- ¡AQUÍ ESTÁ EL CAMBIO PRINCIPAL! ---
                // Esta es la lógica que se ejecuta al hacer clic en el botón '+'
                //
                // Lo ejecutamos en una corrutina para no bloquear la Interfaz de Usuario
                lifecycleScope.launch(Dispatchers.IO) {
                    val existingItem = cartDao.getItemById(product.id)

                    if (existingItem != null) {
                        // Si el producto ya está en el carrito, solo incrementamos su cantidad
                        existingItem.quantity++
                        cartDao.updateItem(existingItem)
                    } else {
                        // Si es un producto nuevo, lo convertimos a CartItem y lo insertamos
                        val newItem = CartItem(
                            productId = product.id,
                            name = product.name,
                            price = product.price,
                            imageResId = product.imageResId,
                            quantity = 1 // La cantidad inicial siempre es 1
                        )
                        cartDao.insertItem(newItem)
                    }

                    // Después de la operación en la base de datos, mostramos el mensaje en el hilo principal
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@WelcomeActivity, "${product.name} agregado 🛒", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // --- Lógica de los botones de la barra superior (ya estaba bien) ---
        ivCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        ivLogout.setOnClickListener {
            Toast.makeText(this, "Cerrando sesión. ¡Vuelve pronto!", Toast.LENGTH_SHORT).show()
            val logoutIntent = Intent(this, MainActivity::class.java)
            logoutIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(logoutIntent)
            finish()
        }
        ivInstagram.setOnClickListener {
            val uri = Uri.parse("http://instagram.com/_u/resinando.pe")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage("com.instagram.android")

            try {
                startActivity(intent)
            } catch (e: Exception) {
                // Si no tiene la app, abre el navegador
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("http://instagram.com/_u/resinando.pe"))
                startActivity(webIntent)
            }
        }

    }
}
