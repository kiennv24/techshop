package com.example.ui.features.notification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.dto.response.NotificationResponse
import com.example.ui.components.TechShopBottomBar
import com.example.ui.features.cart.CartViewModel
import com.example.ui.theme.*
import com.example.untils.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    navController: NavController,
    viewModel: NotificationViewModel,
    cartViewModel: CartViewModel
) {
    val notifications = viewModel.notificationList.value
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val cartItems by cartViewModel.cartItems
    val totalCartCount = remember(cartItems) { cartItems.sumOf { it.quantity } }

    LaunchedEffect(Unit) {
        viewModel.loadNotifications()
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Thông báo", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = InkPrimary) },
                    actions = {
                        if (unreadCount > 0) {
                            TextButton(onClick = { viewModel.markAllAsRead() }) {
                                Icon(Icons.Default.DoneAll, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Đọc tất cả", color = BrandPurple, fontSize = 13.sp, fontWeight = FontWeight.Medium)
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
                currentRoute = "notifications",
                cartCount = totalCartCount,
                unreadNotificationCount = unreadCount
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (viewModel.isLoading.value) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = BrandPurple)
            } else if (!viewModel.errorMsg.value.isNullOrBlank()) {
                Text(
                    text = viewModel.errorMsg.value!!,
                    color = StatusErrorText,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, modifier = Modifier.size(56.dp), tint = InkMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Chưa có thông báo nào", color = InkMuted, fontSize = 15.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        NotificationItem(
                            notification = item,
                            onClick = { viewModel.markAsRead(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: NotificationResponse,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(AppRadius.Card),
        color = if (notification.isRead) SurfaceWhite else BrandPurpleLight,
        border = BorderStroke(1.dp, if (notification.isRead) HairlineBorder else BrandPurple.copy(alpha = 0.28f)),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (notification.isRead) SurfaceMuted else BrandPurple),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = if (notification.isRead) InkSecondary else Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        fontWeight = if (notification.isRead) FontWeight.Medium else FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(BrandPurple)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notification.message,
                    fontSize = 13.sp,
                    color = InkSecondary,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = Formatters.formatDateTime(notification.createdAt),
                    fontSize = 12.sp,
                    color = InkMuted
                )
            }
        }
    }
}
