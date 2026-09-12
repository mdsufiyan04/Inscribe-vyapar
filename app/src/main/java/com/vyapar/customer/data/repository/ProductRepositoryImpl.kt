package com.vyapar.customer.data.repository

import com.vyapar.customer.data.remote.dto.InventoryDto
import com.vyapar.customer.data.remote.dto.ProductDto
import com.vyapar.customer.domain.model.Category
import com.vyapar.customer.domain.model.Product
import com.vyapar.customer.domain.repository.ProductRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient
) : ProductRepository {

    override fun getCategories(): Flow<List<Category>> = flow {
        try {
            // Fetch all products just for their categories. For a real app, use an RPC or specific table.
            val dtos = supabase.postgrest["products"]
                .select { filter { eq("isActive", true) } }
                .decodeList<ProductDto>()
                
            val uniqueCategories = dtos.map { it.category }.distinct()
            val categories = uniqueCategories.mapIndexed { index, name ->
                Category(
                    id = index.toString(),
                    name = name,
                    iconUrl = "https://loremflickr.com/100/100/${name.replace(" ", "")}"
                )
            }
            emit(categories)
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override fun getQuickPicks(): Flow<List<Product>> = flow {
        emit(emptyList()) // Placeholder, since it's removed from HomeScreen anyway
    }

    override fun getEverydayEssentials(): Flow<List<Product>> = flow {
        try {
            // Just get 10 random active products
            val dtos = supabase.postgrest["products"]
                .select { 
                    filter { eq("isActive", true) }
                    limit(10)
                }
                .decodeList<ProductDto>()
            emit(mapDtosToProducts(dtos))
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override fun searchProducts(query: String): Flow<List<Product>> = flow {
        try {
            val dtos = supabase.postgrest["products"]
                .select { 
                    filter { 
                        eq("isActive", true)
                        ilike("name", "%$query%")
                    } 
                }
                .decodeList<ProductDto>()
            emit(mapDtosToProducts(dtos))
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override fun getProductsByShop(shopId: String): Flow<List<Product>> = flow {
        try {
            val dtos = supabase.postgrest["products"]
                .select { 
                    filter { 
                        eq("shopId", shopId)
                        eq("isActive", true)
                    }
                }
                .decodeList<ProductDto>()
            emit(mapDtosToProducts(dtos))
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    private suspend fun mapDtosToProducts(dtos: List<ProductDto>): List<Product> = coroutineScope {
        if (dtos.isEmpty()) return@coroutineScope emptyList()
        
        // Batch fetch inventory for these products manually in case no FK exists
        val productIds = dtos.map { it.id }
        val inventoryMap = try {
            val invDtos = supabase.postgrest["inventory"]
                .select { filter { isIn("productId", productIds) } }
                .decodeList<InventoryDto>()
            invDtos.associateBy { it.productId }
        } catch (e: Exception) {
            emptyMap()
        }

        // Batch fetch shop names
        val shopIds = dtos.map { it.shopId }.distinct()
        val shopMap = try {
            val shopDtos = supabase.postgrest["shops"]
                .select { filter { isIn("id", shopIds) } }
                .decodeList<com.vyapar.customer.data.remote.dto.ShopDto>()
            shopDtos.associateBy { it.id }
        } catch (e: Exception) {
            emptyMap()
        }

        dtos.map { dto ->
            val finalImageUrl = when {
                !dto.imageStoragePath.isNullOrBlank() -> {
                    supabase.storage.from("product-images").publicUrl(dto.imageStoragePath)
                }
                !dto.imageUrl.isNullOrBlank() -> dto.imageUrl
                else -> "https://loremflickr.com/200/200/product"
            }

            val qty = inventoryMap[dto.id]?.quantity ?: 0
            val shopName = shopMap[dto.shopId]?.name ?: "Unknown Shop"

            Product(
                id = dto.id,
                name = dto.name,
                brand = dto.brand ?: "",
                packSize = dto.packSize ?: (dto.unit ?: "1 Unit"),
                price = dto.sellingPrice,
                mrp = dto.costPrice ?: dto.sellingPrice,
                discount = if (dto.costPrice != null && dto.costPrice > dto.sellingPrice) {
                    ((dto.costPrice - dto.sellingPrice) / dto.costPrice * 100).toInt()
                } else null,
                categoryId = dto.category,
                imageUrl = finalImageUrl,
                shopId = dto.shopId,
                shopName = shopName,
                stockQuantity = qty
            )
        }
    }
}
