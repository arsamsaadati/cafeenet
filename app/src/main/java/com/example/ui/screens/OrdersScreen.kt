package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.data.local.OrderEntity
import com.example.data.model.CatalogPayload
import com.example.data.model.OrderStatus
import com.example.ui.components.AnimatedOrderTimeline
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.iconForKey
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamTheme

private enum class OrderFilter(val labelFa: String) {
    ALL("همه"),
    ACTIVE("در حال انجام"),
    COMPLETED("تکمیل‌شده"),
    CANCELLED("لغوشده"),
}

@Composable
fun OrdersScreen(
    isLoggedIn: Boolean,
    orders: List<OrderEntity>,
    catalog: CatalogPayload,
    onOrderClick: (Long) -> Unit,
    onReorderClick: (OrderEntity) -> Unit = {},
    onExploreServices: () -> Unit,
    onLoginClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    var filter by remember { mutableStateOf(OrderFilter.ALL) }
    var listVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { listVisible = true }

    val filtered = remember(orders, filter) {
        when (filter) {
            OrderFilter.ALL -> orders
            OrderFilter.ACTIVE -> orders.filter {
                val s = OrderStatus.fromCode(it.statusCode)
                s == OrderStatus.PENDING || s == OrderStatus.REVIEWING || s == OrderStatus.IN_PROGRESS
            }
            OrderFilter.COMPLETED -> orders.filter { it.statusCode == OrderStatus.COMPLETED.code }
            OrderFilter.CANCELLED -> orders.filter { it.statusCode == OrderStatus.CANCELLED.code }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        ArsamTopBar(
            title = "پیگیری سفارش‌ها",
            subtitle = if (isLoggedIn) "${PersianUtils.toPersianDigits(orders.size.toString())} سفارش ثبت‌شده" else "برای ذخیره و پیگیری وارد شوید",
        )

        if (!isLoggedIn) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = ArsamBlue,
                            modifier = Modifier.size(64.dp),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "برای مشاهده سفارش‌های خود وارد شوید",
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.textPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تمام سفارش‌ها، مدارک ارسالی و گفتگوهای پشتیبانی با شماره موبایل شما ذخیره و نگهداری می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onLoginClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("orders_login_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
                        ) {
                            Text("ورود یا ثبت‌نام با شماره موبایل")
                        }
                    }
                }
            }
            return@Column
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(OrderFilter.entries) { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f.labelFa) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ArsamBlue,
                        selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("orders_filter_${f.name.lowercase()}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Inbox,
                        contentDescription = null,
                        tint = extra.textSecondary,
                        modifier = Modifier.size(64.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "سفارشی در این بخش ثبت نشده است",
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "اولین درخواست غیرحضوری خود را از بخش خدمات ثبت کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onExploreServices,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
                    ) {
                        Text("مشاهده خدمات")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(filtered, key = { _, it -> it.id }) { index, order ->
                    AnimatedVisibility(
                        visible = listVisible,
                        enter = fadeIn(animationSpec = tween(280, delayMillis = index.coerceAtMost(6) * 55)) +
                            slideInVertically(animationSpec = tween(300, delayMillis = index.coerceAtMost(6) * 55)) { 26 },
                    ) {
                        OrderCard(
                            order = order,
                            catalog = catalog,
                            onClick = { onOrderClick(order.id) },
                            onReorderClick = { onReorderClick(order) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: OrderEntity,
    catalog: CatalogPayload,
    onClick: () -> Unit,
    onReorderClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val status = OrderStatus.fromCode(order.statusCode)
    val category = catalog.getCategoryById(order.categoryId)
    val service = catalog.getServiceById(order.serviceId)
    val accent = service?.accentColor ?: category?.accentColor ?: ArsamBlue
    val iconKey = service?.iconKey?.ifBlank { category?.iconKey ?: "doc" } ?: (category?.iconKey ?: "doc")

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}"),
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = iconForKey(iconKey),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = order.serviceTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = extra.textPrimary,
                            maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (order.isExpress) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ArsamAmber.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, ArsamAmber.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = if (extra.isDark) ArsamAmber else Color(0xFFB36B00), modifier = Modifier.size(12.dp))
                                    Text(
                                        text = "فوری",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (extra.isDark) ArsamAmber else Color(0xFFB36B00),
                                    )
                                }
                            }
                        }
                        if (order.isDemo) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ArsamAmber.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, ArsamAmber.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = "نمونه",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (extra.isDark) ArsamAmber else Color(0xFFB36B00),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = buildString {
                            append("کد پیگیری: ${order.trackingCode}")
                            if (order.forFamilyMemberName.isNotBlank()) {
                                append(" • برای: ${order.forFamilyMemberName}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = status.color.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = status.labelFa,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = status.color,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            AnimatedOrderTimeline(
                status = status,
                createdAtMs = order.createdAtMs,
                estimatedCompletionAtMs = order.estimatedCompletionAtMs,
                compact = true,
            )

            if (!order.missingDocRequest.isNullOrBlank() || order.remainingAmountToman > 0L) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!order.missingDocRequest.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = com.example.ui.theme.ArsamRose.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, com.example.ui.theme.ArsamRose.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = "نیاز به تکمیل مدرک",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = com.example.ui.theme.ArsamRose,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                    }
                    if (order.remainingAmountToman > 0L && status != OrderStatus.CANCELLED) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ArsamAmber.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ArsamAmber.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                text = "مانده: ${PersianUtils.formatToman(order.remainingAmountToman)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (extra.isDark) ArsamAmber else Color(0xFF9A5B00),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onReorderClick,
                    modifier = Modifier.testTag("order_reorder_${order.id}"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = ArsamBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("سفارش دوباره", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ArsamBlue)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = PersianUtils.formatToman((order.feeToman - order.discountToman).coerceAtLeast(0L)),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ArsamBlue,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = extra.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
