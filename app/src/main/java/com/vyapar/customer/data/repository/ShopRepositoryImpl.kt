package com.vyapar.customer.data.repository

import com.vyapar.customer.data.remote.dto.ShopDto
import com.vyapar.customer.domain.model.Shop
import com.vyapar.customer.domain.repository.ShopRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShopRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient
) : ShopRepository {

    override fun getShopsNearMe(): Flow<List<Shop>> = flow {
        try {
            val dtos = supabase.postgrest["shops"].select().decodeList<ShopDto>()
            val shops = dtos.map { dto ->
                Shop(
                    id = dto.id,
                    name = dto.name,
                    imageUrl = dto.imageUrl ?: "https://loremflickr.com/400/300/shop,store/all", // Fallback
                    distanceKm = dto.latitude?.let { 1.5 } ?: 0.0, // Mock distance if real calc missing
                    isOpen = dto.isOpen,
                    tagline = dto.address
                )
            }
            emit(shops)
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override fun getShopById(shopId: String): Flow<Shop?> = flow {
        try {
            val dto = supabase.postgrest["shops"]
                .select { filter { eq("id", shopId) } }
                .decodeSingleOrNull<ShopDto>()
            
            val shop = dto?.let {
                Shop(
                    id = it.id,
                    name = it.name,
                    imageUrl = it.imageUrl ?: "https://loremflickr.com/400/300/shop,store/all",
                    distanceKm = it.latitude?.let { 1.5 } ?: 0.0,
                    isOpen = it.isOpen,
                    tagline = it.address
                )
            }
            emit(shop)
        } catch (e: Exception) {
            e.printStackTrace()
            emit(null)
        }
    }
}
