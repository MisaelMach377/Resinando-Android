package com.example.resinando

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class CheckoutActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotal: TextView
    private lateinit var btnConfirmar: Button
    private lateinit var ivBack: ImageView

    private lateinit var cartDao: CartDao
    private lateinit var adapter: CheckoutAdapter
    private var cartItems = mutableListOf<CartItem>()
    private var totalCompra = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        // Inicializamos vistas
        recyclerView = findViewById(R.id.recyclerViewCarrito)
        tvTotal = findViewById(R.id.tvTotal)
        btnConfirmar = findViewById(R.id.btnConfirmar)
        ivBack = findViewById(R.id.ivBack)

        // DAO del carrito
        cartDao = AppDatabase.getOrCreateInstance(this).cartDao()

        // Botón regresar
        ivBack.setOnClickListener { finish() }

        // Configurar RecyclerView
        adapter = CheckoutAdapter(cartItems)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Cargar productos del carrito
        cargarProductos()

        // Confirmar compra
        btnConfirmar.setOnClickListener { confirmarCompra() }
    }

    private fun cargarProductos() {
        lifecycleScope.launch(Dispatchers.IO) {
            val items = cartDao.getAllCartItems()
            totalCompra = items.sumOf { it.price * it.quantity }

            withContext(Dispatchers.Main) {
                cartItems.clear()
                cartItems.addAll(items)
                adapter.notifyDataSetChanged()
                tvTotal.text = "Total: S/. %.2f".format(totalCompra)
            }
        }
    }

    private fun confirmarCompra() {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Tu carrito está vacío 😅", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val compraDao = AppDatabase.getOrCreateInstance(this@CheckoutActivity).compraDao()
            val resumen = cartItems.joinToString("\n") { "${it.name} x${it.quantity}" }

            // Fecha compatible con minSdk 24
            val fechaActual = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            // Guardar resumen de la compra
            compraDao.insert(
                Compras(
                    fecha = fechaActual,
                    total = totalCompra,
                    productos = resumen
                )
            )

            // Vaciar carrito
            cartDao.clearCart()

            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@CheckoutActivity,
                    "✅ Pedido confirmado correctamente",
                    Toast.LENGTH_LONG
                ).show()

                // Abrir MainActivity y limpiar actividades anteriores
                val intent = Intent(this@CheckoutActivity, WelcomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish() // cerramos CheckoutActivity
            }
        }}
}
