package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.PersianUtils
import com.example.data.local.OrderEntity
import com.example.data.local.OrderMessageEntity
import com.example.data.model.OrderStatus
import com.example.ui.components.AnimatedOrderTimeline
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import org.json.JSONObject

@Composable
fun OrderDetailScreen(
    order: OrderEntity?,
    messages: List<OrderMessageEntity>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onCancelOrder: (Long, String) -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    var draftMessage by remember { mutableStateOf("") }
    var showCancelDialog by remember { mutableStateOf(false) }

    if (order == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(extra.bgBrush),
            contentAlignment = Alignment.Center,
        ) {
            Text("سفارش یافت نشد.", color = extra.textPrimary)
        }
        return
    }

    val status = OrderStatus.fromCode(order.statusCode)
    val submittedPairs = remember(order.submittedFieldsJson) {
        if (order.submittedFieldsJson.isBlank()) emptyList()
        else runCatching {
            val obj = JSONObject(order.submittedFieldsJson)
            val list = mutableListOf<Pair<String, String>>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val raw = obj.optString(key, "").trim()
                if (raw.isNotBlank() && !raw.startsWith("content://") && !raw.startsWith("file://")) {
                    val display = if (raw == "true") "تأیید شده" else raw
                    list.add(key to display)
                }
            }
            list
        }.getOrDefault(emptyList())
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("لغو سفارش") },
            text = { Text("آیا از لغو سفارش ${order.trackingCode} مطمئن هستید؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onCancelOrder(order.id, order.trackingCode)
                    },
                ) {
                    Text("بله، لغو شود", color = ArsamRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("انصراف")
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding(),
    ) {
        ArsamTopBar(
            title = "جزئیات سفارش",
            subtitle = "کد پیگیری: ${order.trackingCode}",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:02188001234"))
                        runCatching { context.startActivity(dialIntent) }
                    },
                    modifier = Modifier.testTag("order_call_support_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "تماس با پشتیبانی",
                        tint = ArsamMint,
                    )
                }
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Order Summary & Timeline
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = order.serviceTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = extra.textPrimary,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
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

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "تاریخ ثبت: ${PersianUtils.formatTimestamp(order.createdAtMs)} • ${PersianUtils.formatToman(order.feeToman)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        AnimatedOrderTimeline(
                            status = status,
                            createdAtMs = order.createdAtMs,
                            estimatedCompletionAtMs = order.estimatedCompletionAtMs,
                            compact = false,
                        )

                        if (submittedPairs.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(300)) + slideInVertically { 16 },
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (extra.isDark) Color(0xFF132645) else Color(0xFFF3F7FE),
                                    border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "اطلاعات ثبت‌شده در سفارش",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = extra.textSecondary,
                                        )
                                        submittedPairs.forEach { (label, value) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = extra.textSecondary,
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = value,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                    color = extra.textPrimary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!order.attachmentUri.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "مدرک پیوست‌شده",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            AsyncImage(
                                model = Uri.parse(order.attachmentUri),
                                contentDescription = "تصویر مدرک سفارش",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                        }

                        if (status == OrderStatus.PENDING) {
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                border = BorderStroke(1.dp, ArsamRose.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ArsamRose),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("order_cancel_button"),
                            ) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("لغو این سفارش")
                            }
                        }
                    }
                }
            }

            // Messages Header
            item {
                Text(
                    text = "گفتگو و ارسال مدارک با کارشناس",
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }

            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromUser) Arrangement.Start else Arrangement.End,
                ) {
                    Surface(
                        modifier = Modifier.widthIn(max = 300.dp),
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.isFromUser) 4.dp else 18.dp,
                            bottomEnd = if (msg.isFromUser) 18.dp else 4.dp,
                        ),
                        color = if (msg.isFromUser) ArsamBlue else extra.glassCard,
                        border = if (msg.isFromUser) null else BorderStroke(1.dp, extra.cardBorder),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isFromUser) Color.White else extra.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = PersianUtils.formatTimestamp(msg.timestampMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isFromUser) Color.White.copy(alpha = 0.72f) else extra.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Message Composer
        Surface(
            color = extra.bottomBarBg,
            border = BorderStroke(1.dp, extra.cardBorder),
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = draftMessage,
                    onValueChange = { draftMessage = it },
                    placeholder = { Text("پیام خود را برای کارشناس بنویسید...") },
                    modifier = Modifier.weight(1f).testTag("order_message_input"),
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArsamBlue,
                        unfocusedBorderColor = extra.cardBorder,
                    ),
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (draftMessage.isNotBlank()) {
                            onSendMessage(draftMessage)
                            draftMessage = ""
                        }
                    },
                    modifier = Modifier.testTag("order_send_message_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ArsamBlue,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "ارسال پیام",
                            tint = Color.White,
                            modifier = Modifier.padding(10.dp).size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
