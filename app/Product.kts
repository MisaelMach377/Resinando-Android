data class Product(
    val name: String,
    val price: Double,
    val imageResId: Int
)

object CartManager {
    val cartItems = mutableListOf<Product>()
}