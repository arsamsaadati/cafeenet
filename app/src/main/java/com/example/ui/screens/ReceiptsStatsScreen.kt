package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.OrderReceiptPdfHelper
import com.example.core.PersianUtils
import com.example.data.local.OrderEntity
import com.example.data.model.OrderStatus
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.launch

@Composable
fun ReceiptsStatsScreen(
    orders: List<OrderEntity>,
    userFullName: String,
    onOrderClick: (Long) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val validOrders = remember(orders) { orders.filter { it.statusCode != OrderStatus.CANCELLED.code } }
    val totalSpent = remember(validOrders) { validOrders.sumOf { (it.feeToman - it.discountToman).coerceAtLeast(0L) } }
    val totalSaved = remember(validOrders) { validOrders.sumOf { it.discountToman } }
    val hoursSaved = remember(validOrders) { (validOrders.size * 45) / 60 }
    val minsSaved = remember(validOrders) { (validOrders.size * 45) % 60 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        ArsamTopBar(
            title = "گالری فیش و گزارش مالی",
            subtitle = "خلاصه هزینه‌ها، تخفیف‌ها و زمان صرفه‌جویی‌شده",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF1668F3), Color(0xFF7B4DFF))),
                            RoundedCornerShape(24.dp),
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AccessTimeFilled, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("صرفه‌جویی در زمان صف و رفت‌وآمد", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f))
                                Text(
                                    text = "${PersianUtils.toPersianDigits(hoursSaved.toString())} ساعت و ${PersianUtils.toPersianDigits(minsSaved.toString())} دقیقه",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.16f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("مجموع سفارش‌ها", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                    Text(PersianUtils.formatToman(totalSpent), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.16f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("سود از تخفیف‌ها", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                    Text(PersianUtils.formatToman(totalSaved), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = Color(0xFFA7F3D0))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "رسیدهای سفارش‌ها (${PersianUtils.toPersianDigits(validOrders.size.toString())})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                )
            }

            if (validOrders.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Savings, contentDescription = null, tint = ArsamMint, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("هنوز فیشی ثبت نشده است.", color = extra.textSecondary)
                        }
                    }
                }
            } else {
                items(validOrders, key = { it.id }) { order ->
                    val net = (order.feeToman - order.discountToman).coerceAtLeast(0L)
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOrderClick(order.id) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ArsamPurple.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, ArsamPurple.copy(alpha = 0.28f)),
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = ArsamPurple, modifier = Modifier.padding(10.dp).size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(order.serviceTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = extra.textPrimary, maxLines = 1)
                                Text(
                                    text = "${order.trackingCode} • ${PersianUtils.formatTimestamp(order.createdAtMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                                Text(
                                    text = PersianUtils.formatToman(net) + if (order.isExpress) " • فوری" else "",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ArsamBlue,
                                )
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        val file = OrderReceiptPdfHelper.generateOrderPdf(context, order, userFullName)
                                        if (file != null) {
                                            val share = OrderReceiptPdfHelper.buildShareIntent(context, file, order.trackingCode)
                                            runCatching { context.startActivity(Intent.createChooser(share, "اشتراک‌گذاری فیش")) }
                                        } else {
                                            onNotify("تولید فیش PDF انجام نشد.")
                                        }
                                    }
                                },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "اشتراک‌گذاری فیش PDF", tint = ArsamMint)
                            }
                        }
                    }
                }
            }
        }
    }
}
