package com.example.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.data.remote.RetrofitClient
import com.example.data.repository.CartRepository
import com.example.data.repository.FavoriteRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.OrderRepository
import com.example.ui.features.auth.LoginScreen
import com.example.ui.features.auth.RegisterScreen
import com.example.ui.features.cart.CartScreen
import com.example.ui.features.cart.CartViewModel
import com.example.ui.features.cart.CartViewModelFactory
import com.example.ui.features.favorite.FavoriteViewModel
import com.example.ui.features.favorite.FavoriteViewModelFactory
import com.example.ui.features.favorite.FavoritesScreen
import com.example.ui.features.home.HomeScreen
import com.example.ui.features.notification.NotificationScreen
import com.example.ui.features.notification.NotificationViewModel
import com.example.ui.features.notification.NotificationViewModelFactory
import com.example.ui.features.order.CheckoutScreen
import com.example.ui.features.order.OrderDetailScreen
import com.example.ui.features.order.OrderHistoryScreen
import com.example.ui.features.order.OrderManagementScreen
import com.example.ui.features.order.OrderViewModel
import com.example.ui.features.order.OrderViewModelFactory
import com.example.ui.features.order.VoucherScreen
import com.example.ui.features.product.ProductDetailScreen
import com.example.ui.features.userprofile.PersonalInfoScreen
import com.example.ui.features.userprofile.ProfileUserScreen
import com.example.untils.TokenManager

@Composable
fun NavGraph(navController: NavHostController) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val tokenManager = remember { TokenManager(context) }

    val startDestination = remember {
        if (tokenManager.hasValidSession()) "home" else "login"
    }

    val sharedCartViewModel: CartViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            CartViewModelFactory(application, CartRepository(apiService))
        }
    )

    val sharedFavoriteViewModel: FavoriteViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            FavoriteViewModelFactory(application, FavoriteRepository(apiService))
        }
    )

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(navController = navController)
        }

        composable("register") {
            RegisterScreen(navController = navController)
        }

        composable("home") {
            HomeScreen(
                navController = navController,
                cartViewModel = sharedCartViewModel,
                favoriteViewModel = sharedFavoriteViewModel
            )
        }

        composable("favorites") {
            FavoritesScreen(
                navController = navController,
                favoriteViewModel = sharedFavoriteViewModel,
                cartViewModel = sharedCartViewModel
            )
        }

        composable("vouchers") {
            VoucherScreen(navController = navController)
        }

        composable("cart") {
            CartScreen(
                navController = navController,
                viewModel = sharedCartViewModel
            )
        }

        composable("checkout") {
            CheckoutScreen(
                navController = navController,
                cartViewModel = sharedCartViewModel
            )
        }

        composable("order_history") {
            OrderHistoryScreen(navController = navController)
        }

        composable("profileuser") {
            ProfileUserScreen(
                navController = navController,
                cartViewModel = sharedCartViewModel
            )
        }

        composable(
            route = "ordermanagement?tab={tab}",
            arguments = listOf(
                navArgument("tab") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val tab = backStackEntry.arguments?.getInt("tab") ?: 0
            val orderViewModel: OrderViewModel = viewModel(
                factory = remember(application) {
                    val apiService = RetrofitClient.getApiService(application)
                    OrderViewModelFactory(application, OrderRepository(apiService))
                }
            )
            OrderManagementScreen(
                navController = navController,
                orderViewModel = orderViewModel,
                cartViewModel = sharedCartViewModel,
                initialTab = tab
            )
        }

        composable(
            route = "order_detail/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.LongType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getLong("orderId") ?: 0L
            val orderViewModel: OrderViewModel = viewModel(
                factory = remember(application) {
                    val apiService = RetrofitClient.getApiService(application)
                    OrderViewModelFactory(application, OrderRepository(apiService))
                }
            )
            OrderDetailScreen(
                navController = navController,
                orderId = orderId,
                orderViewModel = orderViewModel,
                cartViewModel = sharedCartViewModel
            )
        }

        composable("notifications") {
            val notificationViewModel: NotificationViewModel = viewModel(
                factory = remember(application) {
                    val apiService = RetrofitClient.getApiService(application)
                    NotificationViewModelFactory(application, NotificationRepository(apiService))
                }
            )
            NotificationScreen(
                navController = navController,
                viewModel = notificationViewModel,
                cartViewModel = sharedCartViewModel
            )
        }

        composable("personalinfo") {
            PersonalInfoScreen(navController = navController)
        }

        composable(
            route = "product_detail/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            ProductDetailScreen(
                navController = navController,
                productId = productId,
                cartViewModel = sharedCartViewModel,
                favoriteViewModel = sharedFavoriteViewModel
            )
        }
    }
}
