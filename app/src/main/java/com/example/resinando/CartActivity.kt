package com.example.resinando

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartActivity : AppCompatActivity() {

    private lateinit var btnCheckout: Button
    private lateinit var ivBack: ImageView
    private lateinit var llCartContent: LinearLayout
    private lateinit var cartDao: CartDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        // --- Configuración de la UI ---
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Referencias a Vistas y DAO ---
        btnCheckout = findViewById(R.id.btnCheckout)
        ivBack = findViewById(R.id.ivretroceso)
        llCartContent = findViewById(R.id.llCartContent)
        cartDao = AppDatabase.getOrCreateInstance(this).cartDao()

        // --- Listeners ---
        ivBack.setOnClickListener { finish() }

        btnCheckout.setOnClickListener {
            lifecycleScope.launch {
                val items = withContext(Dispatchers.IO) { cartDao.getAllCartItems() }
                if (items.isEmpty()) {
                    Toast.makeText(this@CartActivity, "No tienes productos para comprar 😅", Toast.LENGTH_SHORT).show()
                } else {
                    startActivity(Intent(this@CartActivity, CheckoutActivity::class.java))
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        renderCart()
    }

    private fun renderCart() {
        lifecycleScope.launch {
            llCartContent.removeAllViews()
            val items = withContext(Dispatchers.IO) { cartDao.getAllCartItems() }
            val total = items.sumOf { it.price * it.quantity }

            if (items.isEmpty()) {
                val emptyText = TextView(this@CartActivity).apply {
                    text = "Tu carrito está vacío 🛍️"
                    textSize = 18f
                    gravity = Gravity.CENTER
                    setPadding(32, 100, 32, 100)
                }
                llCartContent.addView(emptyText)
            } else {
                for (item in items) {
                    val itemView = createCartItemView(item)
                    val params = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { setMargins(0, 0, 0, 16) }
                    llCartContent.addView(itemView, params)
                }
            }
            btnCheckout.text = "Finalizar Compra (S/. ${String.format("%.2f", total)})"
        }
    }

    // =========================================================================
    //  👇 VERSIÓN SIMPLIFICADA Y FUNCIONAL DE LA VISTA DEL ITEM 👇
    // =========================================================================
    private fun createCartItemView(item: CartItem): LinearLayout {
        val context = this
        // Layout principal de la fila, horizontal
        val itemLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 16, 16, 16)
            background = ContextCompat.getDrawable(context, R.drawable.bg_cart_item)
        }

        // --- Imagen del producto ---
        val image = ImageView(context).apply {
            setImageResource(item.imageResId)
            layoutParams = LinearLayout.LayoutParams(120, 120).apply { marginEnd = 24 }
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        // --- Layout para Nombre y Precio ---
        // Usamos 'weight' para que ocupe el espacio sobrante
        val detailsLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val nameView = TextView(context).apply {
            text = item.name
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
        }
        val priceView = TextView(context).apply {
            text = "S/. ${String.format("%.2f", item.price * item.quantity)}"
            textSize = 14f
        }
        detailsLayout.addView(nameView)
        detailsLayout.addView(priceView)

        // --- Layout para los controles de cantidad y eliminar ---
        // Un solo layout horizontal que contiene todo
        val controlsLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // Función auxiliar para crear los botones de texto (+ y -)
        fun createCircleButton(symbol: String): Button {
            return AppCompatButton(context, null, 0).apply {
                text = symbol
                textSize = 22f // Un poco más grande para que se vea bien sin fondo
                minWidth = 0
                minHeight = 0

                // 1. Quitamos el fondo para que sea transparente
                background = null

                // 2. Ponemos el color del texto al morado de tu marca
                setTextColor(ContextCompat.getColor(context, R.color.moradoResinando))
            }
        }


        // Botón Menos
        val btnMinus = createCircleButton("−").apply {
            layoutParams = LinearLayout.LayoutParams(70, 70) // Tamaño del círculo
            setOnClickListener {
                lifecycleScope.launch(Dispatchers.IO) {
                    if (item.quantity > 1) {
                        item.quantity--
                        cartDao.updateItem(item)
                    } else {
                        cartDao.deleteItemById(item.productId)
                    }
                    withContext(Dispatchers.Main) { renderCart() }
                }
            }
        }

        // Texto de la cantidad
        val quantityText = TextView(context).apply {
            text = item.quantity.toString()
            setPadding(16, 0, 16, 0)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
        }

        // Botón Más
        val btnPlus = createCircleButton("+").apply {
            layoutParams = LinearLayout.LayoutParams(70, 70) // Tamaño del círculo
            setOnClickListener {
                lifecycleScope.launch(Dispatchers.IO) {
                    item.quantity++
                    cartDao.updateItem(item)
                    withContext(Dispatchers.Main) { renderCart() }
                }
            }
        }

        // Botón Eliminar
        val btnDelete = ImageView(context).apply {
            setImageResource(R.drawable.ic_delete)
            layoutParams = LinearLayout.LayoutParams(50, 50).apply { marginStart = 16 }
            setOnClickListener {
                lifecycleScope.launch(Dispatchers.IO) {
                    cartDao.deleteItemById(item.productId)
                    withContext(Dispatchers.Main) { renderCart() }
                }
            }
        }

        // Añadimos los componentes al layout de controles en el orden deseado
        controlsLayout.addView(btnMinus)
        controlsLayout.addView(quantityText)
        controlsLayout.addView(btnPlus)
        controlsLayout.addView(btnDelete)

        // Ensamblaje final de la fila
        itemLayout.addView(image)
        itemLayout.addView(detailsLayout) // Ocupará el espacio del medio
        itemLayout.addView(controlsLayout) // Se alineará a la derecha

        return itemLayout
    }
}
