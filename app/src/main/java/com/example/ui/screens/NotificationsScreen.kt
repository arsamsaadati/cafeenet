package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.data.local.NotificationEntity
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamTheme

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (NotificationEntity) -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        ArsamTopBar(
            title = "اعلان‌ها و پیام‌ها",
            subtitle = if (notifications.isEmpty()) "پیام جدیدی ندارید" else "${PersianUtils.toPersianDigits(notifications.size.toString())} پیام",
            onBack = onBack,
            trailing = {
                if (notifications.any { !it.isRead }) {
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("notifications_mark_all_read"),
                    ) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("خواندن همه", style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
        )

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsNone,
                        contentDescription = null,
                        tint = extra.textSecondary,
                        modifier = Modifier.size(64.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "هنوز اعلانی برای شما ثبت نشده",
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "وضعیت سفارش‌ها و اطلاعیه‌های مهم در این بخش نمایش داده می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(notifications, key = { it.id }) { notif ->
                    val isUnread = !notif.isRead
                    val accent = if (notif.type == "order") ArsamMint else ArsamBlue
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (isUnread) accent.copy(alpha = if (extra.isDark) 0.14f else 0.08f) else extra.glassCard,
                        onClick = { onNotificationClick(notif) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (notif.type == "order") Icons.Rounded.ReceiptLong else Icons.Rounded.Notifications,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold,
                                        ),
                                        color = extra.textPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (isUnread) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(ArsamBlue),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = notif.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = PersianUtils.formatTimestamp(notif.createdAtMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
