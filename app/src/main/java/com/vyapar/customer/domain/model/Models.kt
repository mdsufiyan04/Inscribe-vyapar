package com.vyapar.customer.domain.model

data class Category(
    val id: String,
    val name: String,
    val iconUrl: String
)

data class Product(
    val id: String,
    val name: String,
    val brand: String,
    val packSize: String,
    val price: Double,
    val mrp: Double,
    val discount: Int? = null,
    val categoryId: String,
    val imageUrl: String,
    val shopId: String,
    val shopName: String,
    val stockQuantity: Int = 0
)

data class CartItem(
    val product: Product,
    val quantity: Int
)

data class Shop(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val distanceKm: Double,
    val isOpen: Boolean,
    val tagline: String?
)

enum class OrderStatus(val displayName: String) {
    INCOMING("Order placed"),
    ACCEPTED("Accepted"),
    PREPARING("Preparing"),
    READY("Order is ready"), // TODO: confirm READY vs COMPLETED pickup/delivery copy
    COMPLETED("Order completed"), // TODO: confirm READY vs COMPLETED pickup/delivery copy
    CANCELLED("Cancelled")
}

enum class PaymentMethod(val displayName: String) {
    COD("Cash on Delivery"),
    UPI("UPI")
}

data class Order(
    val id: String,
    val shopId: String,
    val shopName: String,
    val shopImageUrl: String?,
    val items: List<CartItem>,
    val subtotal: Double,
    val deliveryFee: Double,
    val totalAmount: Double,
    val deliveryAddress: String,
    val paymentMethod: PaymentMethod,
    val status: OrderStatus,
    val cancellationReason: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
