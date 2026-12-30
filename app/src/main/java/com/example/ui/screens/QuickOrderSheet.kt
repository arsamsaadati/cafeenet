package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.data.model.CatalogPayload
import com.example.ui.components.iconForKey
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickOrderSheet(
    catalog: CatalogPayload,
    onDismiss: () -> Unit,
    onSelectService: (String) -> Unit,
    onOpenSmartGuide: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val quickServices = catalog.popularServices().take(4).ifEmpty { catalog.services.take(4) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = if (extra.isDark) Color(0xFF0E1D36) else Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(
                text = "ثبت سریع درخواست",
                style = MaterialTheme.typography.titleLarge,
                color = extra.textPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "یکی از خدمات پرطرفدار را انتخاب کنید یا با راهنمای هوشمند مشورت کنید",
                style = MaterialTheme.typography.bodySmall,
                color = extra.textSecondary,
            )
            Spacer(modifier = Modifier.height(16.dp))

            quickServices.forEach { service ->
                val cat = catalog.getCategoryById(service.categoryId)
                QuickActionRow(
                    icon = iconForKey(service.iconKey.ifBlank { cat?.iconKey ?: "doc" }),
                    color = service.accentColor,
                    title = service.titleFa,
                    subtitle = "${if (service.isRemote) "دورکاری" else "مراجعه"} • ${PersianUtils.formatToman(service.feeToman)}",
                    onClick = {
                        onDismiss()
                        onSelectService(service.id)
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            QuickActionRow(
                icon = Icons.Rounded.AutoAwesome,
                color = ArsamPurple,
                title = "راهنمای هوشمند (مشاوره فوری)",
                subtitle = "بپرس چه خدمتی و چه مدارکی برای کار تو لازمه",
                onClick = {
                    onDismiss()
                    onOpenSmartGuide()
                },
            )
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun QuickActionRow(
    icon: ImageVector,
    color: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = extra.glassCard,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = extra.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
