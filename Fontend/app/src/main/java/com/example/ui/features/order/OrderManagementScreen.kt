package com.example.ui.features.order

import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.data.dto.request.ReviewRequest
import com.example.data.dto.response.OrderItemResponse
import com.example.data.dto.response.OrderResponse
import com.example.data.remote.RetrofitClient
import com.example.data.repository.ProfileRepository
import com.example.data.repository.ReviewRepository
import com.example.ui.features.cart.CartViewModel
import com.example.ui.features.userprofile.UserViewModel
import com.example.ui.features.userprofile.UserViewModelFactory
import com.example.ui.theme.*
import com.example.untils.ApiErrorParser
import com.example.untils.Formatters
import com.example.untils.TokenManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderManagementScreen(
    navController: NavController,
    orderViewModel: OrderViewModel,
    cartViewModel: CartViewModel,
    initialTab: Int = 0
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val tokenManager = remember { TokenManager(context) }
    val reviewRepository = remember { ReviewRepository(RetrofitClient.getApiService(context)) }
    val coroutineScope = rememberCoroutineScope()

    val userViewModel: UserViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            UserViewModelFactory(application, ProfileRepository(apiService))
        }
    )
    val currentUserName by userViewModel.currentUserName

    var selectedTabIndex by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val tabs = listOf("Chờ xác nhận", "Đang giao", "Đã giao", "Đã hủy")

    val orders by orderViewModel.orderList
    val isLoading by orderViewModel.isLoading

    var cancelTargetOrder by remember { mutableStateOf<OrderResponse?>(null) }
    var reviewTargetOrder by remember { mutableStateOf<OrderResponse?>(null) }

    LaunchedEffect(Unit) {
        userViewModel.loadUserProfile()
    }

    LaunchedEffect(selectedTabIndex) {
        orderViewModel.fetchOrders(selectedTabIndex)
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Quản lý đơn hàng", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = InkPrimary) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = InkPrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = SurfaceWhite,
                contentColor = BrandPurple,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = BrandPurple
                    )
                },
                divider = { HorizontalDivider(thickness = 1.dp, color = HairlineBorder) }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = {
                            if (selectedTabIndex != index) {
                                orderViewModel.clearOrdersBeforeTabChange()
                                selectedTabIndex = index
                            }
                        },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTabIndex == index) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 13.sp,
                                maxLines = 1,
                                color = if (selectedTabIndex == index) BrandPurple else InkMuted
                            )
                        }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize().background(CanvasBg)) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = BrandPurple)
                } else if (orders.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, tint = InkMuted, modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Không có đơn hàng nào trong mục này", color = InkMuted, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(orders, key = { it.id }) { order ->
                            TechOrderCard(
                                order = order,
                                onDetailClick = { navController.navigate("order_detail/${order.id}") },
                                onCancelClick = { cancelTargetOrder = order },
                                onReviewClick = { reviewTargetOrder = order },
                                onBuyAgainClick = {
                                    val items = order.items.orEmpty()
                                    if (items.isNotEmpty()) {
                                        cartViewModel.buyAgain(items) {
                                            Toast.makeText(context, "Đã thêm sản phẩm vào giỏ hàng", Toast.LENGTH_SHORT).show()
                                            navController.navigate("cart")
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (cancelTargetOrder != null) {
        val target = cancelTargetOrder!!
        AlertDialog(
            onDismissRequest = { cancelTargetOrder = null },
            containerColor = SurfaceWhite,
            title = { Text("Hủy đơn #${target.id}", fontWeight = FontWeight.SemiBold) },
            text = { Text("Bạn chắc chắn muốn hủy đơn hàng này? Số lượng tồn kho sẽ được hoàn lại.") },
            confirmButton = {
                Button(
                    onClick = {
                        cancelTargetOrder = null
                        orderViewModel.cancelOrder(target.id, selectedTabIndex) { ok ->
                            Toast.makeText(
                                context,
                                if (ok) "Đã hủy đơn hàng #${target.id}" else "Không thể hủy đơn hàng",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(AppRadius.Control),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText)
                ) {
                    Text("Hủy đơn", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelTargetOrder = null }) {
                    Text("Đóng", color = InkMuted)
                }
            }
        )
    }

    // Dialog Đánh giá sản phẩm ở tab Đã giao
    if (reviewTargetOrder != null) {
        val orderItems = reviewTargetOrder!!.items.orEmpty()
        var selectedItem by remember(reviewTargetOrder) { mutableStateOf<OrderItemResponse?>(orderItems.firstOrNull()) }
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        var isSubmitting by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isSubmitting) reviewTargetOrder = null },
            containerColor = SurfaceWhite,
            title = { Text("Đánh giá đơn hàng #${reviewTargetOrder!!.id}", fontWeight = FontWeight.SemiBold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (orderItems.size > 1) {
                        Text("Chọn sản phẩm muốn đánh giá:", fontSize = 13.sp, color = InkSecondary, fontWeight = FontWeight.Medium)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            orderItems.forEach { item ->
                                val active = selectedItem?.productId == item.productId
                                Surface(
                                    shape = RoundedCornerShape(AppRadius.Control),
                                    color = if (active) BrandPurpleLight else SurfaceMuted,
                                    border = BorderStroke(1.dp, if (active) BrandPurple else Color.Transparent),
                                    modifier = Modifier.fillMaxWidth().clickable { selectedItem = item }
                                ) {
                                    Text(
                                        text = item.productName ?: "Sản phẩm",
                                        fontSize = 13.sp,
                                        color = if (active) BrandPurple else InkPrimary,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    } else if (selectedItem != null) {
                        Text(
                            text = selectedItem!!.productName ?: "Sản phẩm",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkPrimary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Chất lượng:", fontSize = 13.sp, color = InkSecondary)
                        repeat(5) { idx ->
                            val star = idx + 1
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "$star sao",
                                tint = if (star <= rating) StarGold else Color.LightGray,
                                modifier = Modifier.size(28.dp).clickable { rating = star }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        placeholder = { Text("Chia sẻ trải nghiệm sử dụng sản phẩm...", fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(AppRadius.Control),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPurple)
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting && selectedItem != null,
                    onClick = {
                        val targetItem = selectedItem ?: return@Button
                        val userId = tokenManager.getUserId()
                        if (userId <= 0) {
                            Toast.makeText(context, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (comment.trim().isEmpty()) {
                            Toast.makeText(context, "Vui lòng nhập nội dung đánh giá", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isSubmitting = true
                        coroutineScope.launch {
                            try {
                                val displayName = currentUserName.takeIf { it.isNotBlank() && it != "Khách" } ?: "Khách hàng"
                                val req = ReviewRequest(
                                    productId = targetItem.productId,
                                    userId = userId,
                                    userName = displayName,
                                    rating = rating,
                                    comment = comment.trim()
                                )
                                val res = reviewRepository.addReview(req)
                                if (res.isSuccessful && res.body()?.success == true) {
                                    Toast.makeText(context, "Cảm ơn bạn đã đánh giá!", Toast.LENGTH_SHORT).show()
                                    reviewTargetOrder = null
                                } else {
                                    Toast.makeText(
                                        context,
                                        res.body()?.message ?: ApiErrorParser.parseError(res, "Không thể gửi đánh giá"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Lỗi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isSubmitting = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(AppRadius.Control),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                ) {
                    Text(if (isSubmitting) "Đang gửi..." else "Gửi đánh giá", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(enabled = !isSubmitting, onClick = { reviewTargetOrder = null }) {
                    Text("Hủy", color = InkMuted)
                }
            }
        )
    }
}

@Composable
fun TechOrderCard(
    order: OrderResponse,
    onDetailClick: () -> Unit,
    onCancelClick: () -> Unit,
    onReviewClick: () -> Unit,
    onBuyAgainClick: () -> Unit
) {
    val firstItem = order.items?.firstOrNull()
    val totalItemCount = order.items?.sumOf { it.quantity } ?: 0
    val status = (order.status ?: "pending").lowercase()

    val (statusLabel, badgeBg, badgeText) = when (status) {
        "confirmed" -> Triple("Đã xác nhận", StatusInfoBg, StatusInfoText)
        "shipping" -> Triple("Đang giao", BrandPurpleLight, BrandPurple)
        "delivered" -> Triple("Đã giao", StatusSuccessBg, StatusSuccessText)
        "cancelled" -> Triple("Đã hủy", StatusErrorBg, StatusErrorText)
        else -> Triple("Chờ xác nhận", StatusWarningBg, StatusWarningText)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailClick() },
        color = SurfaceWhite,
        border = BorderStroke(1.dp, HairlineBorder),
        shadowElevation = 0.dp,
        shape = RoundedCornerShape(AppRadius.Card)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Storefront, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Đơn #${order.id}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = InkPrimary)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(AppRadius.Badge))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(statusLabel, color = badgeText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = HairlineBorder)
            Spacer(modifier = Modifier.height(10.dp))

            if (firstItem != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = firstItem.productImage?.takeIf { it.isNotBlank() } ?: "https://via.placeholder.com/100",
                        contentDescription = firstItem.productName,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(AppRadius.Control))
                            .background(SurfaceMuted),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = firstItem.productName ?: "Sản phẩm",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InkPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "x${firstItem.quantity}" + if ((order.items?.size ?: 0) > 1) " (+${order.items!!.size - 1} sp)" else "",
                                fontSize = 13.sp,
                                color = InkMuted
                            )
                            Text(
                                text = Formatters.formatCurrency(firstItem.price),
                                fontSize = 13.sp,
                                color = InkSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$totalItemCount sản phẩm", fontSize = 13.sp, color = InkMuted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Thành tiền: ", fontSize = 13.sp, color = InkSecondary)
                    Text(Formatters.formatCurrency(order.totalPrice), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BrandPurple)
                }
            }

            val pmUpper = (order.paymentMethod ?: "COD").uppercase()
            if (pmUpper != "COD" && status != "cancelled") {
                val payUpper = (order.paymentStatus ?: "UNPAID").uppercase()
                val (payText, payColor) = when (payUpper) {
                    "PAID" -> "VietQR · Đã thanh toán" to StatusSuccessText
                    "PENDING_CONFIRM" -> "VietQR · Chờ xác nhận tiền" to StatusWarningText
                    else -> "VietQR · Chưa thanh toán" to StatusErrorText
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = payText,
                    fontSize = 12.sp,
                    color = payColor,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (status == "pending") {
                    OutlinedButton(
                        onClick = onCancelClick,
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(AppRadius.Control),
                        border = BorderStroke(1.dp, StatusErrorText.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text("Hủy đơn", color = StatusErrorText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                } else if (status == "delivered") {
                    OutlinedButton(
                        onClick = onBuyAgainClick,
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(AppRadius.Control),
                        border = BorderStroke(1.dp, HairlineStrong),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text("Mua lại", color = InkPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onReviewClick,
                        modifier = Modifier.height(40.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        shape = RoundedCornerShape(AppRadius.Control),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text("Đánh giá", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                } else if (status == "cancelled") {
                    OutlinedButton(
                        onClick = onBuyAgainClick,
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(AppRadius.Control),
                        border = BorderStroke(1.dp, BrandPurple),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Text("Mua lại", color = BrandPurple, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Button(
                    onClick = onDetailClick,
                    modifier = Modifier.height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                    shape = RoundedCornerShape(AppRadius.Control),
                    contentPadding = PaddingValues(horizontal = 14.dp)
                ) {
                    Text("Chi tiết", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
