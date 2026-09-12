package com.vyapar.customer.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ShopDto(
    val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isOpen: Boolean,
    val openingHours: String? = null,
    val imageUrl: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class ProductDto(
    val id: String,
    val shopId: String,
    val name: String,
    val brand: String? = null,
    val category: String,
    val description: String? = null,
    val barcode: String? = null,
    val packSize: String? = null,
    val unit: String? = null,
    val sellingPrice: Double,
    val costPrice: Double? = null,
    val lowStockThreshold: Int? = null,
    val imageUrl: String? = null,
    val imageSource: String? = null,
    val imageStoragePath: String? = null,
    val isActive: Boolean,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    // Joined from inventory
    val inventory: List<InventoryDto>? = null
)

@Serializable
data class InventoryDto(
    val shopId: String,
    val productId: String,
    val quantity: Int,
    val updatedAt: String? = null
)

@Serializable
data class OrderDto(
    val id: String,
    val shopId: String,
    val customerId: String,
    val customerName: String,
    val status: String,
    val subtotal: Double,
    val deliveryFee: Double,
    val total: Double,
    val paymentStatus: String,
    val source: String,
    val deliveryAddress: String,
    val cancellationReason: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class OrderItemDto(
    val id: String? = null, // Can be omitted on insert if DB auto-generates
    val orderId: String,
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val total: Double
)
