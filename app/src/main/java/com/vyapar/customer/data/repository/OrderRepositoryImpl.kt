package com.vyapar.customer.data.repository

import com.vyapar.customer.data.remote.dto.OrderDto
import com.vyapar.customer.data.remote.dto.OrderItemDto
import com.vyapar.customer.domain.model.Order
import com.vyapar.customer.domain.model.OrderStatus
import com.vyapar.customer.domain.model.PaymentMethod
import com.vyapar.customer.domain.repository.OrderRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.Realtime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import java.util.UUID

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val supabase: SupabaseClient
) : OrderRepository {

    override fun getOrders(): Flow<List<Order>> = flow {
        // Implement getOrders by current customer id.
        val customerId = supabase.auth.currentUserOrNull()?.id ?: return@flow
        
        try {
            val orderDtos = supabase.postgrest["orders"]
                .select { filter { eq("customerId", customerId) } }
                .decodeList<OrderDto>()
                
            val orders = orderDtos.map { dto ->
                Order(
                    id = dto.id,
                    shopId = dto.shopId,
                    shopName = "Shop", // Need shop fetch, stub for now
                    shopImageUrl = null,
                    items = emptyList(), // Need order_items fetch, stub for now
                    subtotal = dto.subtotal,
                    deliveryFee = dto.deliveryFee,
                    totalAmount = dto.total,
                    deliveryAddress = dto.deliveryAddress,
                    paymentMethod = PaymentMethod.valueOf(dto.paymentStatus.uppercase()),
                    status = OrderStatus.valueOf(dto.status.uppercase()),
                    cancellationReason = dto.cancellationReason
                )
            }
            emit(orders)
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override suspend fun placeOrder(order: Order): String {
        val customerId = supabase.auth.currentUserOrNull()?.id ?: throw Exception("User not logged in")
        val customerEmail = supabase.auth.currentUserOrNull()?.email ?: "Unknown"

        val orderDto = OrderDto(
            id = order.id,
            shopId = order.shopId,
            customerId = customerId,
            customerName = customerEmail, // Or a profile name if available
            status = order.status.name,
            subtotal = order.subtotal,
            deliveryFee = order.deliveryFee,
            total = order.totalAmount,
            paymentStatus = order.paymentMethod.name,
            source = "customer_app",
            deliveryAddress = order.deliveryAddress,
            cancellationReason = null
        )

        supabase.postgrest["orders"].insert(orderDto)

        val itemDtos = order.items.map { cartItem ->
            OrderItemDto(
                orderId = order.id,
                productId = cartItem.product.id,
                productName = cartItem.product.name,
                quantity = cartItem.quantity,
                unitPrice = cartItem.product.price,
                total = cartItem.product.price * cartItem.quantity
            )
        }
        
        supabase.postgrest["order_items"].insert(itemDtos)
        
        return order.id
    }

    override fun getOrderById(orderId: String): Flow<Order?> = flow {
        // Step 1: Fetch initial order state
        try {
            val dto = supabase.postgrest["orders"]
                .select { filter { eq("id", orderId) } }
                .decodeSingleOrNull<OrderDto>()
                
            val initialOrder = dto?.let {
                Order(
                    id = it.id,
                    shopId = it.shopId,
                    shopName = "Tracking Shop",
                    shopImageUrl = null,
                    items = emptyList(), // we skip full hydration here for simplicity, or we can fetch them
                    subtotal = it.subtotal,
                    deliveryFee = it.deliveryFee,
                    totalAmount = it.total,
                    deliveryAddress = it.deliveryAddress,
                    paymentMethod = PaymentMethod.valueOf(it.paymentStatus.uppercase()),
                    status = OrderStatus.valueOf(it.status.uppercase()),
                    cancellationReason = it.cancellationReason
                )
            }
            emit(initialOrder)

            // Step 2: Subscribe to realtime changes
            val channel = supabase.channel("public:orders:id=eq.$orderId")
            val changeFlow = channel.postgresChangeFlow<PostgresAction.Update>(schema = "public") {
                table = "orders"
                filter = "id=eq.$orderId"
            }
            
            channel.subscribe()

            changeFlow.collect { update ->
                val updatedDto = update.decodeRecord<OrderDto>()
                val updatedOrder = initialOrder?.copy(
                    status = OrderStatus.valueOf(updatedDto.status.uppercase()),
                    cancellationReason = updatedDto.cancellationReason
                )
                emit(updatedOrder)
            }

        } catch (e: Exception) {
            e.printStackTrace()
            emit(null)
        }
    }
}
