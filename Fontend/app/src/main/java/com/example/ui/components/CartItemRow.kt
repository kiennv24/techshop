package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.dto.response.CartItemResponse
import com.example.ui.theme.*
import com.example.untils.Formatters

@Composable
fun CartItemRow(
    item: CartItemResponse,
    isChecked: Boolean = true,
    isReadOnly: Boolean = false,
    onQuantityChanged: (Int) -> Unit = {},
    onRemoveClick: () -> Unit = {},
    onCheckedChange: (Boolean) -> Unit = {},
    onProductClick: (() -> Unit)? = null
) {
    val maxStock = (item.stock ?: 99).coerceAtLeast(1)
    var localQuantity by remember(item.productId, item.quantity) { mutableStateOf(item.quantity) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppRadius.Card),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, HairlineBorder),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (!item.shopName.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Text(
                        text = item.shopName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(bottom = 12.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isReadOnly) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = onCheckedChange,
                        colors = CheckboxDefaults.colors(
                            checkedColor = BrandPurple,
                            uncheckedColor = InkMuted
                        ),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }

                AsyncImage(
                    model = item.productImage ?: "https://via.placeholder.com/100",
                    contentDescription = item.productName,
                    modifier = Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(AppRadius.Control))
                        .background(SurfaceMuted)
                        .let { if (onProductClick != null) it.clickable { onProductClick() } else it },
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.productName,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = InkPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val unitPrice = item.effectivePrice()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = Formatters.formatCurrency(unitPrice),
                            fontWeight = FontWeight.Bold,
                            color = BrandPurple,
                            fontSize = 15.sp
                        )
                        if (item.hasDiscount()) {
                            Text(
                                text = Formatters.formatCurrency(item.price),
                                color = InkMuted,
                                fontSize = 12.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isReadOnly) {
                            Text(
                                text = "Số lượng: $localQuantity",
                                fontSize = 13.sp,
                                color = InkSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .border(1.dp, HairlineStrong, RoundedCornerShape(AppRadius.Control))
                                    .height(32.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(32.dp)
                                        .fillMaxHeight()
                                        .clickable {
                                            if (localQuantity > 1) {
                                                localQuantity--
                                                onQuantityChanged(localQuantity)
                                            } else {
                                                onRemoveClick()
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("−", fontWeight = FontWeight.Medium, fontSize = 16.sp, color = InkPrimary)
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .border(0.5.dp, HairlineBorder)
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$localQuantity",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = InkPrimary
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .width(32.dp)
                                        .fillMaxHeight()
                                        .clickable(enabled = localQuantity < maxStock) {
                                            if (localQuantity < maxStock) {
                                                localQuantity++
                                                onQuantityChanged(localQuantity)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "+",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp,
                                        color = if (localQuantity < maxStock) InkPrimary else Color.LightGray
                                    )
                                }
                            }

                            IconButton(
                                onClick = onRemoveClick,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Xóa sản phẩm",
                                    tint = InkMuted,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
