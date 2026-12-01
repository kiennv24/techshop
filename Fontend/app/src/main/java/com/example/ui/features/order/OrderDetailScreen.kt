package com.example.ui.features.order

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ui.components.LoadingView
import com.example.ui.features.cart.CartViewModel
import com.example.ui.theme.*
import com.example.untils.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    navController: NavController,
    orderId: Long,
    orderViewModel: OrderViewModel,
    cartViewModel: CartViewModel
) {
    val context = LocalContext.current
    val order by orderViewModel.orderDetail
    val isLoading by orderViewModel.isLoading
    val errorMsg by orderViewModel.errorMsg
    var showCancelConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) {
        orderViewModel.loadOrderDetail(orderId)
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Chi tiết đơn hàng", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = InkPrimary) },
                    navigationIcon = {
                        IconButton(onClick = {
                            orderViewModel.clearOrderDetail()
                            navController.popBackStack()
                        }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = InkPrimary)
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
        ) {
            when {
                isLoading -> LoadingView()
                errorMsg != null -> {
                    Text(
                        text = errorMsg!!,
                        color = StatusErrorText,
                        modifier = Modifier.align(Alignment.Center).padding(16.dp)
                    )
                }
                order != null -> {
                    val currentOrder = order!!
                    val statusStr = (currentOrder.status ?: "pending").lowercase()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, HairlineBorder),
                                shape = RoundedCornerShape(AppRadius.Card)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Đơn #${currentOrder.id}", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = InkPrimary)
                                        val (label, bg, fg) = when (statusStr) {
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
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(label, color = fg, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                                        }
                                    }

                                    if (statusStr != "cancelled") {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        OrderProgressStepper(currentStatus = statusStr)
                                    }
                                }
                            }
                        }

                        // VietQR Động cho phương thức chuyển khoản
                        if (!currentOrder.vietQrUrl.isNullOrBlank() && statusStr != "cancelled" && statusStr != "delivered") {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, BrandPurple.copy(alpha = 0.35f)),
                                    shape = RoundedCornerShape(AppRadius.Card)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(22.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Chuyển khoản VietQR",
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.sp,
                                                    color = InkPrimary
                                                )
                                            }
                                            val payStatus = (currentOrder.paymentStatus ?: "UNPAID").uppercase()
                                            val (payLabel, payBg, payFg) = when (payStatus) {
                                                "PAID" -> Triple("Đã thanh toán", StatusSuccessBg, StatusSuccessText)
                                                "PENDING_CONFIRM" -> Triple("Chờ xác nhận tiền", StatusWarningBg, StatusWarningText)
                                                else -> Triple("Chưa thanh toán", StatusErrorBg, StatusErrorText)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(AppRadius.Badge))
                                                    .background(payBg)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(payLabel, color = payFg, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        AsyncImage(
                                            model = currentOrder.vietQrUrl,
                                            contentDescription = "Mã QR chuyển khoản VietQR",
                                            modifier = Modifier
                                                .size(230.dp)
                                                .clip(RoundedCornerShape(AppRadius.Control))
                                                .background(SurfaceMuted),
                                            contentScale = ContentScale.Fit
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        DetailInfoRow("Ngân hàng", currentOrder.bankId ?: "MB")
                                        DetailInfoRow("Số tài khoản", currentOrder.bankAccountNo ?: "")
                                        DetailInfoRow("Chủ tài khoản", currentOrder.bankAccountName ?: "")
                                        DetailInfoRow("Số tiền", Formatters.formatCurrency(currentOrder.totalPrice))
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Nội dung CK", fontSize = 14.sp, color = InkMuted)
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.clickable {
                                                    val text = currentOrder.transferContent ?: "TECHSHOP DON ${currentOrder.id}"
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    clipboard.setPrimaryClip(ClipData.newPlainText("transfer", text))
                                                    Toast.makeText(context, "Đã sao chép: $text", Toast.LENGTH_SHORT).show()
                                                }
                                            ) {
                                                Text(
                                                    text = currentOrder.transferContent ?: "TECHSHOP DON ${currentOrder.id}",
                                                    fontSize = 14.sp,
                                                    color = BrandPurple,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Sao chép", tint = BrandPurple, modifier = Modifier.size(16.dp))
                                            }
                                        }

                                        val payStatusUpper = (currentOrder.paymentStatus ?: "UNPAID").uppercase()
                                        Spacer(modifier = Modifier.height(12.dp))
                                        if (payStatusUpper == "UNPAID") {
                                            Button(
                                                onClick = {
                                                    orderViewModel.confirmTransfer(currentOrder.id) { ok, msg ->
                                                        Toast.makeText(
                                                            context,
                                                            msg ?: if (ok) "Đã gửi xác nhận chuyển khoản" else "Thao tác thất bại",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                                shape = RoundedCornerShape(AppRadius.Control),
                                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                                            ) {
                                                Text("Tôi đã chuyển khoản", color = Color.White, fontWeight = FontWeight.SemiBold)
                                            }
                                        } else if (payStatusUpper == "PENDING_CONFIRM") {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                color = StatusWarningBg,
                                                shape = RoundedCornerShape(AppRadius.Control)
                                            ) {
                                                Text(
                                                    text = "Bạn đã báo chuyển khoản. TechShop đang kiểm tra giao dịch để xác nhận.",
                                                    color = StatusWarningText,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        } else if (payStatusUpper == "PAID") {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                color = StatusSuccessBg,
                                                shape = RoundedCornerShape(AppRadius.Control)
                                            ) {
                                                Text(
                                                    text = "Cửa hàng đã xác nhận nhận đủ tiền thanh toán.",
                                                    color = StatusSuccessText,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, HairlineBorder),
                                shape = RoundedCornerShape(AppRadius.Card)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Thông tin nhận hàng", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = HairlineBorder)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    if (!currentOrder.phoneNumber.isNullOrBlank()) {
                                        DetailInfoRow("Số điện thoại", currentOrder.phoneNumber)
                                    }
                                    DetailInfoRow("Địa chỉ", currentOrder.shippingAddress ?: "N/A")
                                    DetailInfoRow("Thanh toán", currentOrder.paymentMethod ?: "COD")
                                    DetailInfoRow(
                                        "Trạng thái TT",
                                        when ((currentOrder.paymentStatus ?: "UNPAID").uppercase()) {
                                            "PAID" -> "Đã thanh toán"
                                            "PENDING_CONFIRM" -> "Chờ xác nhận chuyển khoản"
                                            else -> "Chưa thanh toán"
                                        }
                                    )
                                    DetailInfoRow("Thời gian đặt", Formatters.formatDateTime(currentOrder.createdAt))
                                    if (!currentOrder.note.isNullOrBlank()) {
                                        DetailInfoRow("Ghi chú", currentOrder.note)
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Sản phẩm đã đặt (${currentOrder.items?.size ?: 0})",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = InkPrimary
                            )
                        }

                        items(currentOrder.items ?: emptyList()) { item ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (item.productId > 0) {
                                            navController.navigate("product_detail/${item.productId}")
                                        }
                                    },
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, HairlineBorder),
                                shape = RoundedCornerShape(AppRadius.Card)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = item.productImage?.takeIf { it.isNotBlank() } ?: "https://via.placeholder.com/120",
                                        contentDescription = item.productName,
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(AppRadius.Control))
                                            .background(SurfaceMuted),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.productName ?: "Sản phẩm", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = InkPrimary, maxLines = 2)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Số lượng: x${item.quantity}", fontSize = 13.sp, color = InkMuted)
                                    }
                                    Text(
                                        text = Formatters.formatCurrency(item.price),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }

                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, HairlineBorder),
                                shape = RoundedCornerShape(AppRadius.Card)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if ((currentOrder.shippingFee ?: 0.0) > 0) {
                                        DetailInfoRow("Phí vận chuyển", Formatters.formatCurrency(currentOrder.shippingFee))
                                    }
                                    if ((currentOrder.discountAmount ?: 0.0) > 0) {
                                        DetailInfoRow(
                                            "Voucher (${currentOrder.voucherCode ?: ""})",
                                            "-${Formatters.formatCurrency(currentOrder.discountAmount)}"
                                        )
                                    }
                                    HorizontalDivider(color = HairlineBorder)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Tổng thanh toán", fontWeight = FontWeight.SemiBold, color = InkPrimary, fontSize = 15.sp)
                                        Text(
                                            text = Formatters.formatCurrency(currentOrder.totalPrice),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp,
                                            color = BrandPurple
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (statusStr == "pending") {
                                    OutlinedButton(
                                        onClick = { showCancelConfirm = true },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(AppRadius.Control),
                                        border = BorderStroke(1.dp, StatusErrorText)
                                    ) {
                                        Text("Hủy đơn hàng", color = StatusErrorText, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                val items = currentOrder.items.orEmpty()
                                if (items.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            cartViewModel.buyAgain(items) {
                                                Toast.makeText(context, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show()
                                                navController.navigate("cart")
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(AppRadius.Control),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                                    ) {
                                        Text("Mua lại", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }

    if (showCancelConfirm && order != null) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            containerColor = SurfaceWhite,
            title = { Text("Hủy đơn hàng #${order!!.id}?", fontWeight = FontWeight.SemiBold) },
            text = { Text("Đơn hàng sẽ được hủy và hoàn lại số lượng tồn kho.") },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirm = false
                        orderViewModel.cancelOrder(order!!.id) { ok ->
                            Toast.makeText(
                                context,
                                if (ok) "Đã hủy đơn hàng" else "Không thể hủy đơn hàng",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(AppRadius.Control),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusErrorText)
                ) {
                    Text("Xác nhận hủy", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) {
                    Text("Đóng", color = InkMuted)
                }
            }
        )
    }
}

@Composable
private fun OrderProgressStepper(currentStatus: String) {
    val steps = listOf(
        "pending" to "Đặt hàng",
        "confirmed" to "Xác nhận",
        "shipping" to "Đang giao",
        "delivered" to "Đã giao"
    )
    val activeIdx = when (currentStatus) {
        "confirmed" -> 1
        "shipping" -> 2
        "delivered" -> 3
        else -> 0
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        steps.forEachIndexed { idx, (_, label) ->
            val completed = idx <= activeIdx
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (completed) BrandPurple else SurfaceMuted),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = if (completed) Color.White else InkMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = if (completed) BrandPurple else InkMuted,
                    fontWeight = if (completed) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun DetailInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, color = InkMuted)
        Spacer(modifier = Modifier.width(12.dp))
        Text(value, fontSize = 14.sp, color = InkPrimary, fontWeight = FontWeight.Medium)
    }
}
