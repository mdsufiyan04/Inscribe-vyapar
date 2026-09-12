package com.vyapar.customer.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vyapar.customer.core.components.*
import com.vyapar.customer.core.theme.VyaparBackground

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToCart: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToAccount: () -> Unit,
    onNavigateToShop: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val categories by viewModel.categories.collectAsState()
    val shops by viewModel.shops.collectAsState()
    val popularProducts by viewModel.popularProducts.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val cartError by viewModel.cartError.collectAsState()

    val totalItems = cartItems.sumOf { it.quantity }
    val totalPrice = cartItems.sumOf { it.product.price * it.quantity }
    
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(cartError) {
        if (cartError != null) {
            snackbarHostState.showSnackbar(cartError!!, duration = SnackbarDuration.Short)
            viewModel.clearCartError()
        }
    }

    Scaffold(
        bottomBar = {
            VyaparBottomNavigation(
                onHomeClick = {},
                onCategoriesClick = onNavigateToCategories,
                onOrdersClick = onNavigateToOrders,
                onAccountClick = onNavigateToAccount
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (totalItems > 0) {
                CartBar(
                    itemCount = totalItems,
                    totalPrice = totalPrice,
                    onViewCartClick = onNavigateToCart,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(VyaparBackground)
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp) // extra padding for cart bar
        ) {
            item {
                HomeHeader()
            }

            item {
                VyaparSearchBar(
                    modifier = Modifier.padding(16.dp),
                    onClick = onNavigateToSearch
                )
            }

            item {
                OfferBanner(modifier = Modifier.padding(bottom = 16.dp))
            }

            item {
                SectionHeader("Shops near you")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(shops) { shop ->
                        ShopCard(
                            shop = shop,
                            onClick = { onNavigateToShop(shop.id) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            item {
                SectionHeader("Popular near you", onSeeAllClick = { })
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    items(popularProducts) { product ->
                        val cartQuantity = cartItems.find { it.product.id == product.id }?.quantity ?: 0
                        ProductCard(
                            product = product,
                            cartQuantity = cartQuantity,
                            onAddClick = { viewModel.addToCart(product) },
                            onIncrement = { viewModel.incrementQuantity(product.id) },
                            onDecrement = { viewModel.decrementQuantity(product.id) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun HomeHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(CircleShape)
                .clickable { /* TODO: Open Address Selector */ }
                .padding(end = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Location",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Deliver to", 
                    style = MaterialTheme.typography.labelSmall, 
                    color = Color.Gray
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Home - Bengaluru", 
                        style = MaterialTheme.typography.titleMedium, 
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Drop down",
                        tint = Color.Black
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFFF5F5F5))
                .clickable { /* TODO: Open Notifications */ }
                .padding(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Notifications, 
                contentDescription = "Notifications",
                tint = Color.Black
            )
        }
    }
}

@Composable
fun VyaparBottomNavigation(
    onHomeClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onAccountClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = true,
            onClick = onHomeClick
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.GridView, contentDescription = "Categories") },
            label = { Text("Categories") },
            selected = false,
            onClick = onCategoriesClick
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Receipt, contentDescription = "Orders") },
            label = { Text("Orders") },
            selected = false,
            onClick = onOrdersClick
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Account") },
            label = { Text("Account") },
            selected = false,
            onClick = onAccountClick
        )
    }
}
