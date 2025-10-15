package com.example.resinando

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class ProductAdapter(
    private val products: List<Product>,
    private val onAddToCart: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    // Esta clase interna está bien definida
    inner class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProduct: ImageView = itemView.findViewById(R.id.ivProduct)
        val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val btnAdd: ImageView = itemView.findViewById(R.id.ivAddCart)
        val card: MaterialCardView = itemView.findViewById(R.id.cardItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductViewHolder(view)
    }

    // --- ¡CORRECCIÓN AQUÍ! ---
    // Cambiamos "ProdctViewHolder" por el nombre correcto "ProductViewHolder"
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]

        // Asignamos los datos del producto a las vistas del ViewHolder
        holder.imgProduct.setImageResource(product.imageResId)
        holder.tvName.text = product.name
        holder.tvPrice.text = "S/. ${String.format("%.2f", product.price)}"

        // Configuramos el click listener para el botón de añadir al carrito
        holder.btnAdd.setOnClickListener {
            onAddToCart(product)
        }
    }

    override fun getItemCount(): Int = products.size
}
