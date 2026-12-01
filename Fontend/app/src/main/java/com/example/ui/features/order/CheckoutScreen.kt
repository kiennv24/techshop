package com.example.ui.features.order

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.dto.request.CartItemRequest
import com.example.data.dto.response.VoucherResponse
import com.example.data.remote.RetrofitClient
import com.example.data.repository.OrderRepository
import com.example.data.repository.ProfileRepository
import com.example.ui.components.CartItemRow
import com.example.ui.features.cart.CartViewModel
import com.example.ui.theme.*
import com.example.untils.ApiErrorParser
import com.example.untils.Formatters
import com.example.untils.TokenManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    navController: NavController,
    cartViewModel: CartViewModel
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val apiService = remember { RetrofitClient.getApiService(context) }
    val orderRepository = remember { OrderRepository(apiService) }
    val profileRepository = remember { ProfileRepository(apiService) }

    val buyNowItem by cartViewModel.buyNowItem
    val isBuyNowMode = buyNowItem != null

    val checkoutItems = if (isBuyNowMode) {
        listOfNotNull(buyNowItem)
    } else {
        cartViewModel.getSelectedCartItems()
    }

    var receiverName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("COD") }
    var orderNote by remember { mutableStateOf("") }

    var vouchers by remember { mutableStateOf<List<VoucherResponse>>(emptyList()) }
    var selectedVoucher by remember { mutableStateOf<VoucherResponse?>(null) }

    var showEditAddressDialog by remember { mutableStateOf(false) }
    var showVoucherDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var isFetchingAddress by remember { mutableStateOf(false) }
    var orderErrorMsg by remember { mutableStateOf<String?>(null) }

    val subtotal = checkoutItems.sumOf { it.effectivePrice() * it.quantity }
    val baseDeliveryFee = if (subtotal > 0) 30000.0 else 0.0
    val isFreeship = selectedVoucher?.discountType?.equals("FREESHIP", ignoreCase = true) == true
    val shippingFee = if (isFreeship) 0.0 else baseDeliveryFee
    val voucherDiscount = remember(subtotal, selectedVoucher) {
        val v = selectedVoucher ?: return@remember 0.0
        if (v.discountType.equals("FREESHIP", ignoreCase = true)) 0.0 else v.calculateDiscount(subtotal)
    }
    val totalAmount = (subtotal - voucherDiscount).coerceAtLeast(0.0) + shippingFee

    LaunchedEffect(Unit) {
        val userId = tokenManager.getUserId()
        if (userId > 0) {
            isFetchingAddress = true
            try {
                val response = profileRepository.getUserProfile(userId)
                if (response.isSuccessful && response.body()?.success == true) {
                    val user = response.body()?.data
                    if (user != null) {
                        receiverName = user.name
                        address = user.address ?: ""
                        phoneNumber = user.phone ?: ""
                    }
                }
            } catch (_: Exception) {
            } finally {
                isFetchingAddress = false
            }
        }

        try {
            val vRes = apiService.getActiveVouchers()
            if (vRes.isSuccessful && vRes.body()?.success == true) {
                vouchers = vRes.body()?.data ?: emptyList()
            }
        } catch (_: Exception) {
        }
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Thanh toán", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = InkPrimary) },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (isBuyNowMode) cartViewModel.clearBuyNowItem()
                            navController.popBackStack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = InkPrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
            }
        },
        bottomBar = {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Tổng thanh toán", fontSize = 12.sp, color = InkMuted)
                            Text(
                                text = Formatters.formatCurrency(totalAmount),
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPurple
                            )
                        }

                        Button(
                            onClick = {
                                if (address.trim().isEmpty()) {
                                    Toast.makeText(context, "Vui lòng nhập địa chỉ giao hàng", Toast.LENGTH_SHORT).show()
                                    showEditAddressDialog = true
                                    return@Button
                                }
                                if (phoneNumber.trim().isEmpty()) {
                                    Toast.makeText(context, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show()
                                    showEditAddressDialog = true
                                    return@Button
                                }
                                if (checkoutItems.isEmpty()) {
                                    Toast.makeText(context, "Không có sản phẩm để thanh toán", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                coroutineScope.launch {
                                    isSaving = true
                                    orderErrorMsg = null
                                    try {
                                        val userId = tokenManager.getUserId()
                                        if (userId <= 0) {
                                            Toast.makeText(context, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show()
                                            return@launch
                                        }
                                        val reqItems = checkoutItems.map {
                                            CartItemRequest(productId = it.productId, quantity = it.quantity)
                                        }
                                        val res = orderRepository.placeOrder(
                                            userId = userId,
                                            shippingAddress = address.trim(),
                                            phoneNumber = phoneNumber.trim(),
                                            paymentMethod = paymentMethod,
                                            cartItems = reqItems,
                                            voucherCode = selectedVoucher?.code,
                                            note = orderNote.trim().ifBlank { null }
                                        )
                                        if (res.isSuccessful && res.body()?.success == true) {
                                            val createdOrder = res.body()?.data
                                            Toast.makeText(context, "Đặt hàng thành công", Toast.LENGTH_LONG).show()
                                            if (isBuyNowMode) {
                                                cartViewModel.clearBuyNowItem()
                                            } else {
                                                cartViewModel.loadCart()
                                            }
                                            if (paymentMethod == "VIETQR" && createdOrder != null) {
                                                navController.navigate("order_detail/${createdOrder.id}") {
                                                    popUpTo("home")
                                                }
                                            } else {
                                                navController.navigate("ordermanagement?tab=0") {
                                                    popUpTo("home")
                                                }
                                            }
                                        } else {
                                            orderErrorMsg = res.body()?.message
                                                ?: ApiErrorParser.parseError(res, "Đặt hàng thất bại (${res.code()})")
                                        }
                                    } catch (e: Exception) {
                                        orderErrorMsg = "Lỗi kết nối: ${e.localizedMessage}"
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                            modifier = Modifier.height(48.dp),
                            contentPadding = PaddingValues(horizontal = 24.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Đặt hàng", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEditAddressDialog = true },
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Địa chỉ nhận hàng", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                        }
                        if (isFetchingAddress) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = BrandPurple)
                        } else {
                            Text("Thay đổi", fontSize = 13.sp, color = BrandPurple, fontWeight = FontWeight.Medium)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (address.isNotBlank()) {
                        Text(
                            text = "${receiverName.ifBlank { "Người nhận" }} · ${phoneNumber.ifBlank { "Chưa có SĐT" }}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = address, fontSize = 14.sp, color = InkSecondary, lineHeight = 20.sp)
                    } else if (!isFetchingAddress) {
                        Text(
                            text = "Chưa có địa chỉ giao hàng. Nhấn để thêm.",
                            fontSize = 14.sp,
                            color = StatusErrorText
                        )
                    }
                }
            }

            checkoutItems.forEach { item ->
                CartItemRow(
                    item = item,
                    isReadOnly = !isBuyNowMode,
                    isChecked = true,
                    onQuantityChanged = { newQty ->
                        if (isBuyNowMode) {
                            cartViewModel.setBuyNowItem(
                                productId = item.productId,
                                productName = item.productName,
                                productImage = item.productImage,
                                price = item.price,
                                discount = item.discount,
                                stock = item.stock,
                                shopName = item.shopName,
                                quantity = newQty
                            )
                        }
                    },
                    onRemoveClick = {
                        cartViewModel.clearBuyNowItem()
                        navController.popBackStack()
                    }
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Ghi chú đơn hàng", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = InkSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = orderNote,
                            onValueChange = { orderNote = it },
                            placeholder = { Text("Lời nhắn cho cửa hàng (nếu có)", fontSize = 14.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPurple,
                                unfocusedBorderColor = HairlineBorder
                            )
                        )
                    }
                    HorizontalDivider(color = HairlineBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showVoucherDialog = true }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ConfirmationNumber, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Mã giảm giá (Voucher)", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = InkPrimary)
                        }
                        if (selectedVoucher != null) {
                            Box(
                                modifier = Modifier
                                    .background(BrandPurpleLight, RoundedCornerShape(AppRadius.Badge))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(selectedVoucher!!.code, color = BrandPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Text("Chọn mã (${vouchers.size})", fontSize = 13.sp, color = BrandPurple, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Phương thức thanh toán", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    PaymentOptionRow("Thanh toán khi nhận hàng (COD)", paymentMethod == "COD") { paymentMethod = "COD" }
                    HorizontalDivider(color = HairlineBorder)
                    PaymentOptionRow("Chuyển khoản ngân hàng (VietQR động)", paymentMethod == "VIETQR") { paymentMethod = "VIETQR" }
                    if (paymentMethod == "VIETQR") {
                        Text(
                            text = "Mã QR VietQR kèm đúng số tiền và nội dung theo mã đơn sẽ được tạo ngay sau khi đặt hàng.",
                            fontSize = 12.sp,
                            color = BrandBlue,
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppRadius.Card),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chi tiết thanh toán", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                    SummaryRow("Tổng tiền hàng", Formatters.formatCurrency(subtotal))
                    SummaryRow("Phí vận chuyển", Formatters.formatCurrency(baseDeliveryFee))
                    if (isFreeship) {
                        SummaryRow("Miễn phí vận chuyển", "-${Formatters.formatCurrency(baseDeliveryFee)}", StatusSuccessText)
                    }
                    if (voucherDiscount > 0) {
                        SummaryRow("Giảm giá voucher (${selectedVoucher?.code})", "-${Formatters.formatCurrency(voucherDiscount)}", BrandPurple)
                    }
                    HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tổng thanh toán", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                        Text(Formatters.formatCurrency(totalAmount), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BrandPurple)
                    }
                }
            }

            orderErrorMsg?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = StatusErrorBg,
                    shape = RoundedCornerShape(AppRadius.Control)
                ) {
                    Text(text = msg, color = StatusErrorText, modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditAddressDialog) {
        var tempPhone by remember(phoneNumber) { mutableStateOf(phoneNumber) }
        var tempAddress by remember(address) { mutableStateOf(address) }

        AlertDialog(
            onDismissRequest = { showEditAddressDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Cập nhật địa chỉ nhận hàng", fontWeight = FontWeight.SemiBold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tempPhone,
                        onValueChange = { tempPhone = it },
                        label = { Text("Số điện thoại") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(AppRadius.Control),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPurple)
                    )
                    OutlinedTextField(
                        value = tempAddress,
                        onValueChange = { tempAddress = it },
                        label = { Text("Địa chỉ giao hàng") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(AppRadius.Control),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandPurple)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        phoneNumber = tempPhone.trim()
                        address = tempAddress.trim()
                        showEditAddressDialog = false
                    },
                    shape = RoundedCornerShape(AppRadius.Control),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                ) {
                    Text("Lưu địa chỉ", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditAddressDialog = false }) {
                    Text("Hủy", color = InkMuted)
                }
            }
        )
    }

    if (showVoucherDialog) {
        AlertDialog(
            onDismissRequest = { showVoucherDialog = false },
            containerColor = SurfaceWhite,
            title = { Text("Chọn mã giảm giá", fontWeight = FontWeight.SemiBold, fontSize = 17.sp) },
            text = {
                if (vouchers.isEmpty()) {
                    Text("Hiện chưa có mã giảm giá khả dụng.", color = InkMuted, fontSize = 14.sp)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        vouchers.forEach { voucher ->
                            val eligible = subtotal >= voucher.minOrderValue
                            val selected = selectedVoucher?.code == voucher.code
                            Surface(
                                shape = RoundedCornerShape(AppRadius.Control),
                                color = if (selected) BrandPurpleLight else SurfaceWhite,
                                border = BorderStroke(1.dp, if (selected) BrandPurple else HairlineBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = eligible) {
                                        selectedVoucher = if (selected) null else voucher
                                        showVoucherDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${voucher.code} · ${voucher.title}",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = if (eligible) InkPrimary else InkMuted
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = voucher.description ?: "",
                                            fontSize = 12.sp,
                                            color = if (eligible) InkSecondary else Color.LightGray
                                        )
                                    }
                                    RadioButton(
                                        selected = selected,
                                        onClick = if (eligible) {
                                            {
                                                selectedVoucher = if (selected) null else voucher
                                                showVoucherDialog = false
                                            }
                                        } else null,
                                        colors = RadioButtonDefaults.colors(selectedColor = BrandPurple)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    selectedVoucher = null
                    showVoucherDialog = false
                }) {
                    Text("Bỏ chọn", color = InkMuted)
                }
            }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = InkPrimary) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, color = InkSecondary)
        Text(value, fontSize = 14.sp, color = valueColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun PaymentOptionRow(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AppRadius.Control))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = BrandPurple)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) BrandPurple else InkPrimary
        )
    }
}
