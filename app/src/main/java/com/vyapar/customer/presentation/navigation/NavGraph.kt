package com.vyapar.customer.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vyapar.customer.presentation.cart.CartScreen
import com.vyapar.customer.presentation.home.HomeScreen
import com.vyapar.customer.presentation.orders.OrdersScreen
import com.vyapar.customer.presentation.products.CategoriesScreen
import com.vyapar.customer.presentation.profile.AccountScreen
import com.vyapar.customer.presentation.search.SearchScreen
import com.vyapar.customer.presentation.shop.ShopDetailScreen
import com.vyapar.customer.presentation.splash.SplashScreen

@Composable
fun VyaparNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            com.vyapar.customer.presentation.splash.SplashScreen(
                onNavigateNext = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.AUTH) {
            com.vyapar.customer.presentation.auth.AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToSearch = { navController.navigate(Routes.SEARCH) },
                onNavigateToCart = { navController.navigate(Routes.CART) },
                onNavigateToOrders = { 
                    navController.navigate(Routes.ORDERS) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToCategories = { 
                    navController.navigate(Routes.CATEGORY) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToAccount = { 
                    navController.navigate(Routes.PROFILE) {
                        popUpTo(Routes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToShop = { shopId ->
                    navController.navigate("${Routes.SHOP_DETAIL}/$shopId")
                }
            )
        }

        composable(
            route = "${Routes.SHOP_DETAIL}/{shopId}",
            arguments = listOf(navArgument("shopId") { type = NavType.StringType })
        ) {
            ShopDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCart = { navController.navigate(Routes.CART) }
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CART) {
            CartScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCheckout = { navController.navigate(Routes.CHECKOUT) }
            )
        }
        
        composable(Routes.CHECKOUT) {
            com.vyapar.customer.presentation.checkout.CheckoutScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToOrderTracking = { orderId ->
                    navController.navigate("${Routes.ORDER_TRACKING}/$orderId") {
                        popUpTo(Routes.HOME)
                    }
                }
            )
        }
        
        composable(
            route = "${Routes.ORDER_TRACKING}/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) {
            com.vyapar.customer.presentation.orders.OrderTrackingScreen(
                onNavigateBack = { navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } } }
            )
        }

        composable(Routes.ORDERS) {
            OrdersScreen()
        }

        composable(Routes.PROFILE) {
            AccountScreen()
        }

        composable(Routes.CATEGORY) {
            CategoriesScreen()
        }
    }
}
