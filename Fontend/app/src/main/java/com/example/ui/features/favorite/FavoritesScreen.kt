package com.example.ui.features.favorite

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.components.ProductCard
import com.example.ui.components.TechShopBottomBar
import com.example.ui.features.cart.CartViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    navController: NavController,
    favoriteViewModel: FavoriteViewModel,
    cartViewModel: CartViewModel
) {
    val context = LocalContext.current
    val favoriteProducts by favoriteViewModel.favoriteProducts
    val isLoading by favoriteViewModel.isLoading
    val errorMessage by favoriteViewModel.errorMessage
    val cartItems by cartViewModel.cartItems
    val totalCartCount = remember(cartItems) { cartItems.sumOf { it.quantity } }

    LaunchedEffect(Unit) {
        favoriteViewModel.loadFavorites()
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Đã thích", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = InkPrimary)
                            if (favoriteProducts.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("(${favoriteProducts.size})", fontSize = 14.sp, color = InkMuted)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
            }
        },
        bottomBar = {
            TechShopBottomBar(
                navController = navController,
                currentRoute = "favorites",
                cartCount = totalCartCount
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CanvasBg)
        ) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = BrandPurple)
                errorMessage != null -> {
                    Text(
                        text = errorMessage!!,
                        color = StatusErrorText,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )
                }
                favoriteProducts.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = InkMuted, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Chưa có sản phẩm yêu thích", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Nhấn biểu tượng trái tim ở sản phẩm để lưu lại.", fontSize = 14.sp, color = InkMuted)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            },
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                            shape = RoundedCornerShape(AppRadius.Control)
                        ) {
                            Text("Khám phá sản phẩm", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(favoriteProducts, key = { it.id }) { product ->
                            ProductCard(
                                product = product,
                                isFavorite = true,
                                onToggleFavorite = {
                                    favoriteViewModel.toggleFavorite(product.id) {
                                        Toast.makeText(context, "Đã bỏ khỏi Đã thích", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onClick = { navController.navigate("product_detail/${product.id}") }
                            )
                        }
                    }
                }
            }
        }
    }
}
