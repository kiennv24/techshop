package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.*

private data class TechNavTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

@Composable
fun TechShopBottomBar(
    navController: NavController,
    currentRoute: String,
    cartCount: Int = 0,
    unreadNotificationCount: Int = 0
) {
    val tabs = listOf(
        TechNavTab("home", "Khám phá", Icons.Filled.Home, Icons.Outlined.Home),
        TechNavTab("favorites", "Đã thích", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
        TechNavTab("cart", "Giỏ hàng", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
        TechNavTab("notifications", "Thông báo", Icons.Filled.Notifications, Icons.Outlined.Notifications),
        TechNavTab("profileuser", "Tài khoản", Icons.Filled.Person, Icons.Outlined.Person)
    )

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
                    .height(64.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = currentRoute == tab.route
                    val badgeCount = when (tab.route) {
                        "cart" -> cartCount
                        "notifications" -> unreadNotificationCount
                        else -> 0
                    }

                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                if (!isSelected) {
                                    navController.navigate(tab.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val iconTint = if (isSelected) BrandPurple else InkMuted
                        val icon = if (isSelected) tab.activeIcon else tab.inactiveIcon

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) BrandPurpleLight else Color.Transparent)
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (badgeCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = BrandBlue,
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                ) {
                                    Icon(icon, contentDescription = tab.label, tint = iconTint, modifier = Modifier.size(21.dp))
                                }
                            } else {
                                Icon(icon, contentDescription = tab.label, tint = iconTint, modifier = Modifier.size(21.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            color = if (isSelected) BrandPurple else InkMuted,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
