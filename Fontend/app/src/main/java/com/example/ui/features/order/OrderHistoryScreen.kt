package com.example.ui.features.order

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.data.remote.RetrofitClient
import com.example.data.repository.OrderRepository
import com.example.ui.components.LoadingView
import com.example.ui.theme.*
import com.example.untils.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val viewModel: OrderViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            OrderViewModelFactory(application, OrderRepository(apiService))
        }
    )
    val orderList by viewModel.orderList
    val isLoading by viewModel.isLoading
    val errorMsg by viewModel.errorMsg

    LaunchedEffect(Unit) {
        viewModel.orderList.value = emptyList()
        viewModel.fetchOrders(-1)
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Lịch sử đơn hàng", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = InkPrimary) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = InkPrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CanvasBg)
        ) {
            when {
                isLoading -> LoadingView()
                errorMsg != null -> {
                    Text(
                        text = errorMsg!!,
                        color = StatusErrorText,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )
                }
                orderList.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = InkMuted, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Bạn chưa có đơn hàng nào", color = InkMuted, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(orderList, key = { it.id }) { order ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { navController.navigate("order_detail/${order.id}") },
                                shape = RoundedCornerShape(AppRadius.Card),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, HairlineBorder),
                                shadowElevation = 0.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Đơn #${order.id}", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                                        val st = (order.status ?: "pending").lowercase()
                                        val (label, bg, fg) = when (st) {
                                            "confirmed" -> Triple("Đã xác nhận", StatusInfoBg, StatusInfoText)
                                            "shipping" -> Triple("Đang giao", BrandPurpleLight, BrandPurple)
                                            "delivered" -> Triple("Đã giao", StatusSuccessBg, StatusSuccessText)
                                            "cancelled" -> Triple("Đã hủy", StatusErrorBg, StatusErrorText)
                                            else -> Triple("Chờ xác nhận", StatusWarningBg, StatusWarningText)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(AppRadius.Badge))
                                                .background(bg)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(label, color = fg, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Ngày đặt: ${Formatters.formatDateTime(order.createdAt)}", fontSize = 13.sp, color = InkMuted)
                                    Text("Địa chỉ: ${order.shippingAddress ?: "Chưa có"}", fontSize = 13.sp, color = InkSecondary, maxLines = 1)
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = HairlineBorder)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Tổng thanh toán", color = InkSecondary, fontSize = 14.sp)
                                        Text(
                                            text = Formatters.formatCurrency(order.totalPrice),
                                            color = BrandPurple,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
