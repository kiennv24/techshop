package com.example.ui.features.userprofile

import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.data.remote.RetrofitClient
import com.example.data.repository.ProfileRepository
import com.example.ui.components.TechShopBottomBar
import com.example.ui.features.cart.CartViewModel
import com.example.ui.theme.*
import com.example.untils.TokenManager

@Composable
fun ProfileUserScreen(
    navController: NavController,
    cartViewModel: CartViewModel
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val tokenManager = remember { TokenManager(context) }

    val userViewModel: UserViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            UserViewModelFactory(application, ProfileRepository(apiService))
        }
    )

    val currentUserName by userViewModel.currentUserName
    val currentUserProfile by userViewModel.userProfile
    val cartItems by cartViewModel.cartItems
    val totalCartCount = remember(cartItems) { cartItems.sumOf { it.quantity } }

    LaunchedEffect(Unit) {
        userViewModel.loadUserProfile()
    }

    Scaffold(
        containerColor = CanvasBg,
        bottomBar = {
            TechShopBottomBar(
                navController = navController,
                currentRoute = "profileuser",
                cartCount = totalCartCount
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                shadowElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val avatarUrl = currentUserProfile?.avatar
                        if (!avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = "Ảnh đại diện",
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(BrandPurpleLight)
                                    .clickable { navController.navigate("personalinfo") },
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(BrandPurpleLight)
                                    .clickable { navController.navigate("personalinfo") },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(32.dp))
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (currentUserName.isNotBlank()) currentUserName else "Tài khoản",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = currentUserProfile?.email ?: "",
                                fontSize = 13.sp,
                                color = InkMuted
                            )
                        }

                        OutlinedButton(
                            onClick = { navController.navigate("personalinfo") },
                            modifier = Modifier.height(38.dp),
                            shape = RoundedCornerShape(AppRadius.Control),
                            border = BorderStroke(1.dp, HairlineStrong),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text("Sửa hồ sơ", fontSize = 12.sp, color = BrandPurple, fontWeight = FontWeight.Medium)
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
                }
            }

            // Đơn hàng của tôi
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("ordermanagement?tab=0") },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Đơn hàng của tôi", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                        }
                        Text("Xem tất cả ›", fontSize = 13.sp, color = BrandPurple, fontWeight = FontWeight.Medium)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        OrderShortcutItem(Icons.Outlined.AccountBalanceWallet, "Chờ xác nhận") {
                            navController.navigate("ordermanagement?tab=0")
                        }
                        OrderShortcutItem(Icons.Outlined.LocalShipping, "Đang giao") {
                            navController.navigate("ordermanagement?tab=1")
                        }
                        OrderShortcutItem(Icons.Outlined.StarOutline, "Đã giao") {
                            navController.navigate("ordermanagement?tab=2")
                        }
                        OrderShortcutItem(Icons.Outlined.Cancel, "Đã hủy") {
                            navController.navigate("ordermanagement?tab=3")
                        }
                    }
                }
            }

            // Tiện ích tài khoản
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column {
                    ProfileMenuInsideCard(Icons.Outlined.FavoriteBorder, "Sản phẩm đã thích", BrandPurple) {
                        navController.navigate("favorites")
                    }
                    HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuInsideCard(Icons.Outlined.ConfirmationNumber, "Kho mã giảm giá", BrandBlue) {
                        navController.navigate("vouchers")
                    }
                    HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuInsideCard(Icons.Outlined.Person, "Thông tin cá nhân & địa chỉ", BrandPurple) {
                        navController.navigate("personalinfo")
                    }
                    HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuInsideCard(Icons.Outlined.History, "Lịch sử đơn hàng", BrandBlue) {
                        navController.navigate("order_history")
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable {
                        tokenManager.clearSession()
                        cartViewModel.resetSessionState()
                        Toast.makeText(context, "Đã đăng xuất", Toast.LENGTH_SHORT).show()
                        navController.navigate("login") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = StatusErrorText, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Đăng xuất", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = StatusErrorText)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OrderShortcutItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BrandPurpleLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = BrandPurple, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, color = InkSecondary)
    }
}

@Composable
fun ProfileMenuInsideCard(
    icon: ImageVector,
    title: String,
    iconTint: Color = BrandPurple,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = InkMuted)
    }
}
