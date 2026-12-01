package com.example.ui.features.home

import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.data.dto.response.ProductResponse
import com.example.data.remote.RetrofitClient
import com.example.data.repository.NotificationRepository
import com.example.data.repository.ProductRepository
import com.example.data.repository.ProfileRepository
import com.example.data.repository.ReviewRepository
import com.example.ui.components.ProductCard
import com.example.ui.components.TechShopBottomBar
import com.example.ui.features.cart.CartViewModel
import com.example.ui.features.favorite.FavoriteViewModel
import com.example.ui.features.notification.NotificationViewModel
import com.example.ui.features.notification.NotificationViewModelFactory
import com.example.ui.features.product.ProductViewModel
import com.example.ui.features.product.ProductViewModelFactory
import com.example.ui.features.userprofile.UserViewModel
import com.example.ui.features.userprofile.UserViewModelFactory
import com.example.ui.theme.*
import com.example.untils.Formatters

private data class HomeShortcut(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    navController: NavController,
    cartViewModel: CartViewModel,
    favoriteViewModel: FavoriteViewModel
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val userViewModel: UserViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            UserViewModelFactory(application, ProfileRepository(apiService))
        }
    )

    val homeViewModel: HomeViewModel = viewModel(
        factory = remember(application) { HomeViewModelFactory(application) }
    )

    val productViewModel: ProductViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            ProductViewModelFactory(application, ProductRepository(apiService), ReviewRepository(apiService))
        }
    )

    val notiViewModel: NotificationViewModel = viewModel(
        factory = remember(application) {
            val apiService = RetrofitClient.getApiService(application)
            NotificationViewModelFactory(application, NotificationRepository(apiService))
        }
    )

    val products by homeViewModel.productsList
    val flashSaleProducts by homeViewModel.flashSaleList
    val isProductsLoading by homeViewModel.isLoading
    val productsError by homeViewModel.errorMessage
    val selectedSort by homeViewModel.selectedSort
    val discountedOnly by homeViewModel.discountedOnly

    val categories by productViewModel.categoriesList
    val selectedCatId by productViewModel.selectedCategoryId
    val notifications by notiViewModel.notificationList
    val cartItems by cartViewModel.cartItems
    val favoriteIds by favoriteViewModel.favoriteIds
    val currentUserName by userViewModel.currentUserName

    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        userViewModel.loadUserProfile()
        homeViewModel.fetchProductsIfNeeded()
        notiViewModel.loadNotifications()
        productViewModel.fetchCategories()
        cartViewModel.loadCart()
        favoriteViewModel.loadFavoriteIds()
    }

    val totalCartCount = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val unreadNotiCount = remember(notifications) { notifications.count { !it.isRead } }

    Scaffold(
        containerColor = CanvasBg,
        bottomBar = {
            TechShopBottomBar(
                navController = navController,
                currentRoute = "home",
                cartCount = totalCartCount,
                unreadNotificationCount = unreadNotiCount
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize()) {
            // Header riêng của TechShop: Monogram Tím-Xanh + Lời chào + Thanh tìm kiếm
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(BrandPurple, BrandBlue))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("T", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Tech", fontWeight = FontWeight.Bold, color = BrandPurple, fontSize = 19.sp, letterSpacing = (-0.5).sp)
                                    Text("Shop", fontWeight = FontWeight.Medium, color = InkPrimary, fontSize = 19.sp, letterSpacing = (-0.5).sp)
                                }
                                if (currentUserName.isNotBlank() && currentUserName != "Khách") {
                                    Text(
                                        text = "Xin chào, $currentUserName",
                                        fontSize = 12.sp,
                                        color = InkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = { navController.navigate("notifications") },
                                modifier = Modifier.size(40.dp)
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotiCount > 0) {
                                            Badge(containerColor = BrandBlue, contentColor = Color.White) {
                                                Text(if (unreadNotiCount > 99) "99+" else unreadNotiCount.toString(), fontSize = 10.sp)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Outlined.Notifications, contentDescription = "Thông báo", tint = InkPrimary)
                                }
                            }

                            IconButton(
                                onClick = { navController.navigate("cart") },
                                modifier = Modifier.size(40.dp)
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (totalCartCount > 0) {
                                            Badge(containerColor = BrandPurple, contentColor = Color.White) {
                                                Text(if (totalCartCount > 99) "99+" else totalCartCount.toString(), fontSize = 10.sp)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Outlined.ShoppingBag, contentDescription = "Giỏ hàng", tint = InkPrimary)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(AppRadius.Control))
                            .background(SurfaceMuted)
                            .border(1.dp, HairlineBorder, RoundedCornerShape(AppRadius.Control))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Tìm kiếm",
                            tint = BrandPurple,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Tìm điện thoại, laptop, phụ kiện, smart home...",
                                    color = InkMuted,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { newValue ->
                                    searchQuery = newValue
                                    homeViewModel.searchProducts(newValue)
                                },
                                singleLine = true,
                                textStyle = TextStyle(color = InkPrimary, fontSize = 14.sp),
                                cursorBrush = SolidColor(BrandPurple),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa từ khóa",
                                tint = InkMuted,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable {
                                        searchQuery = ""
                                        homeViewModel.searchProducts("")
                                    }
                            )
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = HairlineBorder)

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = paddingValues.calculateBottomPadding() + 16.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Thẻ Spotlight Midnight Indigo đặc trưng riêng của TechShop
                val featuredDeal = flashSaleProducts.firstOrNull()
                if (featuredDeal != null && searchQuery.isBlank() && selectedCatId == 0L && !discountedOnly) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        TechSpotlightCard(
                            product = featuredDeal,
                            onProductClick = { navController.navigate("product_detail/${featuredDeal.id}") }
                        )
                    }
                }

                // 4 lối tắt tiện ích TechShop
                if (searchQuery.isBlank() && selectedCatId == 0L && !discountedOnly) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        val shortcuts = listOf(
                            HomeShortcut("Ưu đãi", Icons.Outlined.LocalOffer) { homeViewModel.toggleDiscountedOnly(true) },
                            HomeShortcut("Mã giảm giá", Icons.Outlined.ConfirmationNumber) { navController.navigate("vouchers") },
                            HomeShortcut("Đã thích", Icons.Outlined.FavoriteBorder) { navController.navigate("favorites") },
                            HomeShortcut("Đơn hàng", Icons.AutoMirrored.Outlined.ReceiptLong) { navController.navigate("ordermanagement") }
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(AppRadius.Card),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, HairlineBorder),
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                shortcuts.forEach { sc ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { sc.onClick() }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(BrandPurpleLight),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = sc.icon,
                                                contentDescription = sc.title,
                                                tint = BrandPurple,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = sc.title,
                                            fontSize = 12.sp,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Danh mục sản phẩm
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Danh mục sản phẩm",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = InkPrimary
                            )
                            if (selectedCatId != 0L || discountedOnly) {
                                Text(
                                    text = "Xem tất cả",
                                    fontSize = 13.sp,
                                    color = BrandPurple,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.clickable {
                                        searchQuery = ""
                                        homeViewModel.toggleDiscountedOnly(false)
                                        productViewModel.selectCategory(0L)
                                        homeViewModel.fetchProducts(0L, "")
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                CategoryChipCard(
                                    name = "Tất cả",
                                    iconUrl = null,
                                    isSelected = selectedCatId == 0L,
                                    onClick = {
                                        productViewModel.selectCategory(0L)
                                        homeViewModel.fetchProducts(0L, searchQuery)
                                    }
                                )
                            }
                            items(categories, key = { it.id }) { cat ->
                                CategoryChipCard(
                                    name = cat.name,
                                    iconUrl = cat.icon,
                                    isSelected = selectedCatId == cat.id,
                                    onClick = {
                                        productViewModel.selectCategory(cat.id)
                                        homeViewModel.fetchProducts(cat.id, searchQuery)
                                    }
                                )
                            }
                        }
                    }
                }

                // Kệ sản phẩm ưu đãi
                if (flashSaleProducts.size > 1 && searchQuery.isBlank() && selectedCatId == 0L && !discountedOnly) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DiscountShelfSection(
                            products = flashSaleProducts,
                            onSeeAllClick = { homeViewModel.toggleDiscountedOnly(true) },
                            onProductClick = { id -> navController.navigate("product_detail/$id") }
                        )
                    }
                }

                // Tiêu đề & Bộ lọc sắp xếp
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (discountedOnly) "Sản phẩm giảm giá" else "Dành cho bạn",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                color = InkPrimary
                            )
                            Text(
                                text = "${products.size} sản phẩm",
                                fontSize = 12.sp,
                                color = InkMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val sortChips = listOf(
                            "popular" to "Phổ biến",
                            "newest" to "Mới nhất",
                            "best_selling" to "Bán chạy",
                            "price_asc" to "Giá thấp",
                            "price_desc" to "Giá cao"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(sortChips) { (key, label) ->
                                val active = selectedSort == key
                                Surface(
                                    shape = RoundedCornerShape(AppRadius.Control),
                                    color = if (active) BrandPurple else SurfaceWhite,
                                    border = BorderStroke(1.dp, if (active) BrandPurple else HairlineBorder),
                                    modifier = Modifier.clickable { homeViewModel.selectSort(key) }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) Color.White else InkSecondary,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Lưới sản phẩm
                if (isProductsLoading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BrandPurple)
                        }
                    }
                } else if (productsError != null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(AppRadius.Card),
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Outlined.WifiOff, contentDescription = null, tint = InkMuted, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = productsError!!, color = InkPrimary, textAlign = TextAlign.Center, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { homeViewModel.refreshAll() },
                                    shape = RoundedCornerShape(AppRadius.Control),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                                ) {
                                    Text("Thử lại", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                } else if (products.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.SearchOff, contentDescription = null, tint = InkMuted, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (searchQuery.isBlank()) "Không có sản phẩm trong danh mục này" else "Không tìm thấy \"$searchQuery\"",
                                color = InkMuted,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    items(products, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            isFavorite = favoriteIds.contains(product.id),
                            onToggleFavorite = {
                                favoriteViewModel.toggleFavorite(product.id) { isFav ->
                                    Toast.makeText(
                                        context,
                                        if (isFav) "Đã lưu vào Đã thích" else "Đã bỏ khỏi Đã thích",
                                        Toast.LENGTH_SHORT
                                    ).show()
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

@Composable
private fun TechSpotlightCard(
    product: ProductResponse,
    onProductClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick() },
        shape = RoundedCornerShape(AppRadius.Card),
        color = DarkHeroBg,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .background(BrandBlue.copy(alpha = 0.25f), RoundedCornerShape(AppRadius.Badge))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Nổi bật · Giảm ${product.discount ?: 0}%",
                        fontSize = 11.sp,
                        color = Color(0xFFA5B4FC),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.name ?: "Sản phẩm nổi bật",
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = Formatters.formatCurrency(product.effectivePrice()),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC4B5FD)
                    )
                    if (product.hasDiscount()) {
                        Text(
                            text = Formatters.formatCurrency(product.price),
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.55f),
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(AppRadius.Control),
                    color = BrandPurple
                ) {
                    Text(
                        text = "Khám phá ngay",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            AsyncImage(
                model = product.image ?: "https://via.placeholder.com/240",
                contentDescription = product.name,
                modifier = Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(AppRadius.Control))
                    .background(Color.White.copy(alpha = 0.08f)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun CategoryChipCard(
    name: String,
    iconUrl: String?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(82.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(AppRadius.Control),
        color = if (isSelected) BrandPurpleLight else SurfaceWhite,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) BrandPurple else HairlineBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(AppRadius.Badge))
                    .background(if (isSelected) BrandPurple else SurfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                if (!iconUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = iconUrl,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = name,
                        tint = if (isSelected) Color.White else BrandPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = name,
                fontSize = 12.sp,
                color = if (isSelected) BrandPurple else InkPrimary,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DiscountShelfSection(
    products: List<ProductResponse>,
    onSeeAllClick: () -> Unit,
    onProductClick: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ưu đãi giá tốt",
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Text(
                text = "Xem tất cả",
                color = BrandPurple,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onSeeAllClick() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(products, key = { "deal_${it.id}" }) { item ->
                Surface(
                    modifier = Modifier
                        .width(138.dp)
                        .clickable { onProductClick(item.id) },
                    shape = RoundedCornerShape(AppRadius.Card),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shadowElevation = 0.dp
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(118.dp)
                                .background(SurfaceMuted)
                        ) {
                            AsyncImage(
                                model = item.image ?: "https://via.placeholder.com/150",
                                contentDescription = item.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            if (item.hasDiscount()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .background(BrandBlue, RoundedCornerShape(AppRadius.Badge))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "-${item.discount}%",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = item.name ?: "Sản phẩm",
                                fontSize = 13.sp,
                                color = InkPrimary,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatCurrency(item.effectivePrice()),
                                color = BrandPurple,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1
                            )
                            if (item.hasDiscount()) {
                                Text(
                                    text = Formatters.formatCurrency(item.price),
                                    color = InkMuted,
                                    fontSize = 11.sp,
                                    textDecoration = TextDecoration.LineThrough,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
