package com.example.ui.features.product

import android.app.Application
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.data.remote.RetrofitClient
import com.example.data.repository.ProductRepository
import com.example.data.repository.ReviewRepository
import com.example.ui.features.cart.CartViewModel
import com.example.ui.features.favorite.FavoriteViewModel
import com.example.ui.theme.*
import com.example.untils.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: Long,
    cartViewModel: CartViewModel,
    favoriteViewModel: FavoriteViewModel
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val productViewModel: ProductViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            ProductViewModelFactory(application, ProductRepository(apiService), ReviewRepository(apiService))
        }
    )

    val productDetail by productViewModel.productDetail
    val isLoading by productViewModel.isDetailLoading
    val errorMessage by productViewModel.detailError
    val reviewsList by productViewModel.reviewsList
    val isReviewsLoading by productViewModel.isReviewsLoading
    val filterRating by productViewModel.selectedFilterRating

    val favoriteIds by favoriteViewModel.favoriteIds
    val cartItems by cartViewModel.cartItems

    var selectedQuantity by remember { mutableIntStateOf(1) }

    val totalCartCount = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val isFavorite = favoriteIds.contains(productId)

    LaunchedEffect(productId) {
        productViewModel.fetchProductDetail(productId)
        productViewModel.loadReviews(productId)
        favoriteViewModel.loadFavoriteIds()
    }

    Scaffold(
        containerColor = CanvasBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = productDetail?.name ?: "Chi tiết sản phẩm",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = InkPrimary)
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val product = productDetail ?: return@IconButton
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Xem ${product.name} giá ${Formatters.formatCurrency(product.effectivePrice())} tại TechShop"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ sản phẩm"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Chia sẻ", tint = InkPrimary)
                        }

                        IconButton(onClick = { navController.navigate("cart") }) {
                            BadgedBox(
                                badge = {
                                    if (totalCartCount > 0) {
                                        Badge(containerColor = BrandPurple, contentColor = Color.White) {
                                            Text(totalCartCount.toString(), fontSize = 10.sp)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.ShoppingBag, contentDescription = "Giỏ hàng", tint = InkPrimary)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
                )
                HorizontalDivider(thickness = 1.dp, color = HairlineBorder)
            }
        },
        bottomBar = {
            val product = productDetail
            if (product != null) {
                val stock = product.stock ?: 0
                val inStock = stock > 0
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedIconButton(
                                onClick = {
                                    favoriteViewModel.toggleFavorite(product.id) { fav ->
                                        Toast.makeText(
                                            context,
                                            if (fav) "Đã lưu vào Đã thích" else "Đã bỏ khỏi Đã thích",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(AppRadius.Control),
                                border = BorderStroke(1.dp, HairlineStrong)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Yêu thích",
                                    tint = if (isFavorite) BrandPurple else InkPrimary
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!inStock) {
                                        Toast.makeText(context, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show()
                                        return@OutlinedButton
                                    }
                                    cartViewModel.addToCart(product.id, selectedQuantity)
                                    Toast.makeText(context, "Đã thêm $selectedQuantity sản phẩm vào giỏ", Toast.LENGTH_SHORT).show()
                                },
                                enabled = inStock,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(AppRadius.Control),
                                border = BorderStroke(1.dp, BrandPurple),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = BrandPurpleLight,
                                    contentColor = BrandPurple
                                )
                            ) {
                                Icon(Icons.Outlined.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Thêm vào giỏ", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }

                            Button(
                                onClick = {
                                    if (!inStock) {
                                        Toast.makeText(context, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    cartViewModel.setBuyNowItem(
                                        productId = product.id,
                                        productName = product.name,
                                        productImage = product.image,
                                        price = product.price,
                                        discount = product.discount,
                                        stock = product.stock,
                                        shopName = product.shopName,
                                        quantity = selectedQuantity
                                    )
                                    navController.navigate("checkout")
                                },
                                enabled = inStock,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(AppRadius.Control),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                            ) {
                                Text(
                                    text = if (inStock) "Mua ngay" else "Hết hàng",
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
        ) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = BrandPurple)
                errorMessage != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = errorMessage!!, color = StatusErrorText, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { productViewModel.fetchProductDetail(productId) },
                            shape = RoundedCornerShape(AppRadius.Control),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                        ) {
                            Text("Thử lại", color = Color.White)
                        }
                    }
                }
                productDetail != null -> {
                    val product = productDetail!!
                    val maxStock = (product.stock ?: 100).coerceAtLeast(1)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // 1. Ảnh sản phẩm
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp)
                                .background(SurfaceWhite)
                        ) {
                            AsyncImage(
                                model = product.image ?: "https://via.placeholder.com/400",
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            if (product.hasDiscount()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(14.dp)
                                        .background(BrandBlue, RoundedCornerShape(AppRadius.Badge))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "-${product.discount}%",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // 2. Giá & Tên sản phẩm
                        Surface(modifier = Modifier.fillMaxWidth(), color = SurfaceWhite) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = Formatters.formatCurrency(product.effectivePrice()),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPurple
                                    )
                                    if (product.hasDiscount()) {
                                        Text(
                                            text = Formatters.formatCurrency(product.price),
                                            fontSize = 15.sp,
                                            color = InkMuted,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = product.name ?: "",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary,
                                    lineHeight = 25.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = String.format("%.1f", product.rating ?: 5.0),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = " (${reviewsList.size} đánh giá) · Đã bán ${Formatters.formatSold(product.sold)}",
                                        fontSize = 13.sp,
                                        color = InkMuted
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = if ((product.stock ?: 0) > 0) "Còn ${product.stock}" else "Hết hàng",
                                        fontSize = 12.sp,
                                        color = if ((product.stock ?: 0) > 0) StatusSuccessText else StatusErrorText,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        // 3. Tên Shop (shop_name) & Thời gian giao dự kiến (eta) + Số lượng
                        Surface(modifier = Modifier.fillMaxWidth(), color = SurfaceWhite) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(BrandPurpleLight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Storefront, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product.shopName?.takeIf { it.isNotBlank() } ?: "TechShop Official",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Danh mục: ${product.category?.name ?: "Chính hãng"}",
                                            fontSize = 13.sp,
                                            color = InkMuted
                                        )
                                    }
                                }

                                HorizontalDivider(color = HairlineBorder)

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.LocalShipping, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Thời gian giao dự kiến: ${product.eta?.takeIf { it.isNotBlank() } ?: "2-3 ngày"}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Hỗ trợ mã giảm giá và FREESHIP khi thanh toán",
                                            fontSize = 12.sp,
                                            color = InkMuted
                                        )
                                    }
                                }

                                HorizontalDivider(color = HairlineBorder)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Số lượng mua", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .border(1.dp, HairlineStrong, RoundedCornerShape(AppRadius.Control))
                                            .height(34.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(36.dp)
                                                .fillMaxHeight()
                                                .clickable(enabled = selectedQuantity > 1) {
                                                    if (selectedQuantity > 1) selectedQuantity--
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("−", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = if (selectedQuantity > 1) InkPrimary else Color.LightGray)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .border(0.5.dp, HairlineBorder)
                                                .padding(horizontal = 16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("$selectedQuantity", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = InkPrimary)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(36.dp)
                                                .fillMaxHeight()
                                                .clickable(enabled = selectedQuantity < maxStock) {
                                                    if (selectedQuantity < maxStock) selectedQuantity++
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("+", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = if (selectedQuantity < maxStock) InkPrimary else Color.LightGray)
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Mô tả sản phẩm
                        Surface(modifier = Modifier.fillMaxWidth(), color = SurfaceWhite) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Mô tả sản phẩm", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = InkPrimary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = product.description ?: "Chưa có mô tả chi tiết.",
                                    fontSize = 15.sp,
                                    lineHeight = 23.sp,
                                    color = InkSecondary
                                )
                            }
                        }

                        // 5. Danh sách đánh giá (Chỉ hiển thị, việc gửi đánh giá nằm trong tab Đã giao ở Quản lý đơn hàng)
                        Surface(modifier = Modifier.fillMaxWidth(), color = SurfaceWhite) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Đánh giá từ người mua (${reviewsList.size})",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp,
                                        color = InkPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${String.format("%.1f", product.rating ?: 5.0)} / 5",
                                            color = BrandPurple,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(0, 5, 4, 3, 2, 1)) { rating ->
                                        val isSelected = filterRating == rating
                                        Surface(
                                            shape = RoundedCornerShape(AppRadius.Control),
                                            color = if (isSelected) BrandPurpleLight else SurfaceMuted,
                                            border = BorderStroke(1.dp, if (isSelected) BrandPurple else Color.Transparent),
                                            modifier = Modifier.clickable { productViewModel.setFilterRating(rating) }
                                        ) {
                                            Text(
                                                text = if (rating == 0) "Tất cả (${reviewsList.size})" else "$rating sao",
                                                color = if (isSelected) BrandPurple else InkSecondary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                val filteredReviews = if (filterRating == 0) reviewsList else reviewsList.filter { it.rating == filterRating }
                                if (isReviewsLoading) {
                                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = BrandPurple, modifier = Modifier.size(24.dp))
                                    }
                                } else if (filteredReviews.isEmpty()) {
                                    Text(
                                        text = "Chưa có đánh giá nào từ người mua.",
                                        color = InkMuted,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        filteredReviews.forEach { review ->
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = review.userName ?: "Khách hàng",
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 14.sp,
                                                        color = InkPrimary
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                        repeat(review.rating) {
                                                            Icon(Icons.Default.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(13.dp))
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = review.comment ?: "",
                                                    fontSize = 14.sp,
                                                    color = InkSecondary,
                                                    lineHeight = 20.sp
                                                )
                                                if (!review.createdAt.isNullOrBlank()) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = Formatters.formatDateTime(review.createdAt),
                                                        fontSize = 12.sp,
                                                        color = InkMuted
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(10.dp))
                                                HorizontalDivider(color = HairlineBorder)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}
