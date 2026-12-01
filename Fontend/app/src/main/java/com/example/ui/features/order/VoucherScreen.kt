package com.example.ui.features.order

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.dto.response.VoucherResponse
import com.example.data.remote.RetrofitClient
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoucherScreen(navController: NavController) {
    val context = LocalContext.current
    val apiService = remember { RetrofitClient.getApiService(context) }

    var vouchers by remember { mutableStateOf<List<VoucherResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val res = apiService.getActiveVouchers()
            if (res.isSuccessful && res.body()?.success == true) {
                vouchers = res.body()?.data ?: emptyList()
            }
        } catch (_: Exception) {
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Kho mã giảm giá", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = InkPrimary) },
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
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = BrandPurple)
            } else if (vouchers.isEmpty()) {
                Text(
                    text = "Hiện chưa có mã giảm giá nào.",
                    color = InkMuted,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(vouchers, key = { it.id }) { voucher ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(AppRadius.Card),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, HairlineBorder),
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(106.dp)
                                        .background(
                                            if (voucher.discountType.equals("FREESHIP", ignoreCase = true)) {
                                                Brush.verticalGradient(listOf(BrandBlue, BrandIndigo))
                                            } else {
                                                Brush.verticalGradient(listOf(BrandPurple, BrandIndigo))
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Outlined.ConfirmationNumber, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(voucher.code, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(14.dp)
                                ) {
                                    Text(voucher.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(voucher.description ?: "", fontSize = 13.sp, color = InkSecondary)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("voucher", voucher.code))
                                                Toast.makeText(context, "Đã sao chép mã ${voucher.code}", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.height(38.dp),
                                            shape = RoundedCornerShape(AppRadius.Control),
                                            border = BorderStroke(1.dp, HairlineStrong),
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Text("Sao chép", color = InkPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                        Button(
                                            onClick = { navController.navigate("cart") },
                                            modifier = Modifier.height(38.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                                            shape = RoundedCornerShape(AppRadius.Control),
                                            contentPadding = PaddingValues(horizontal = 12.dp)
                                        ) {
                                            Text("Dùng ngay", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
}
