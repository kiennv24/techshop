package com.example.ui.features.cart

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.components.CartItemRow
import com.example.ui.theme.*
import com.example.untils.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavController,
    viewModel: CartViewModel
) {
    val context = LocalContext.current
    val cartItems by viewModel.cartItems
    val selectedItemIds by viewModel.selectedProductIds
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage

    LaunchedEffect(Unit) {
        viewModel.loadCart()
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    val allSelected = cartItems.isNotEmpty() && cartItems.all { selectedItemIds.contains(it.productId) }
    val selectedItems = cartItems.filter { selectedItemIds.contains(it.productId) }
    val totalAmount = selectedItems.sumOf { it.effectivePrice() * it.quantity }
    val totalSavings = selectedItems.sumOf { (it.price - it.effectivePrice()).coerceAtLeast(0.0) * it.quantity }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Giỏ hàng", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = InkPrimary)
                            if (cartItems.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("(${cartItems.size})", fontSize = 14.sp, color = InkMuted)
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = InkPrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
            }
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 0.dp,
                    color = SurfaceWhite
                ) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Checkbox(
                                    checked = allSelected,
                                    onCheckedChange = { checked -> viewModel.toggleSelectAll(checked) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = BrandPurple,
                                        uncheckedColor = InkMuted
                                    )
                                )
                                Text("Tất cả", fontSize = 14.sp, color = InkPrimary)
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Tổng: ", fontSize = 13.sp, color = InkSecondary)
                                    Text(
                                        text = Formatters.formatCurrency(totalAmount),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPurple
                                    )
                                }
                                if (totalSavings > 0) {
                                    Text(
                                        text = "Tiết kiệm ${Formatters.formatCurrency(totalSavings)}",
                                        fontSize = 12.sp,
                                        color = StatusSuccessText,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Button(
                                onClick = {
                                    if (selectedItemIds.isEmpty()) {
                                        Toast.makeText(context, "Vui lòng chọn ít nhất 1 sản phẩm", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.clearBuyNowItem()
                                        navController.navigate("checkout")
                                    }
                                },
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(AppRadius.Control),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                                contentPadding = PaddingValues(horizontal = 18.dp)
                            ) {
                                Text(
                                    text = "Thanh toán (${selectedItems.size})",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CanvasBg)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = BrandPurple)
            } else if (cartItems.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = InkMuted, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Giỏ hàng đang trống", color = InkPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Chọn sản phẩm tại TechShop để thêm vào giỏ.", color = InkMuted, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(18.dp))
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
                        Text("Xem sản phẩm", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = cartItems, key = { it.productId }) { item ->
                        val isChecked = selectedItemIds.contains(item.productId)
                        CartItemRow(
                            item = item,
                            isChecked = isChecked,
                            onCheckedChange = { checked -> viewModel.toggleItemSelection(item.productId, checked) },
                            onQuantityChanged = { newQty -> viewModel.updateQuantity(item.productId, newQty) },
                            onRemoveClick = { viewModel.removeItem(item.productId) },
                            onProductClick = { navController.navigate("product_detail/${item.productId}") }
                        )
                    }
                }
            }
        }
    }
}
