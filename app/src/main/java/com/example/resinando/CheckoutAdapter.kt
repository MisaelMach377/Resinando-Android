package com.example.resinando

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CheckoutAdapter(
    private val items: List<CartItem>
) : RecyclerView.Adapter<CheckoutAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProduct: ImageView = view.findViewById(R.id.ivProduct)
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvQuantity: TextView = view.findViewById(R.id.tvQuantity)
        val tvProductPrice: TextView = view.findViewById(R.id.tvProductPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_checkout_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        // Imagen del producto (solo drawable local)
        holder.ivProduct.setImageResource(item.imageResId)

        // Nombre del producto
        holder.tvProductName.text = item.name

        // Cantidad
        holder.tvQuantity.text = "x${item.quantity}"

        // Precio total del item
        holder.tvProductPrice.text = "S/. %.2f".format(item.price * item.quantity)
    }

    override fun getItemCount(): Int = items.size
}
