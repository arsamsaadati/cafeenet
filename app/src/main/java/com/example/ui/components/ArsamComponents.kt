package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.navigation.BottomNavTab
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamBlueDeep
import com.example.ui.theme.ArsamBlueLight
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamTheme

// Full 24+ Icon Pack synchronized with the Web Admin Panel icon picker
fun iconForKey(iconKey: String): ImageVector = when (iconKey.lowercase()) {
    "car" -> Icons.Rounded.DirectionsCar
    "school" -> Icons.Rounded.School
    "gavel" -> Icons.Rounded.Gavel
    "badge" -> Icons.Rounded.Badge
    "bank" -> Icons.Rounded.AccountBalance
    "shield" -> Icons.Rounded.Shield
    "calc" -> Icons.Rounded.Calculate
    "flight" -> Icons.Rounded.Flight
    "train" -> Icons.Rounded.Train
    "doc" -> Icons.Rounded.Description
    "palette" -> Icons.Rounded.Palette
    "card" -> Icons.Rounded.CreditCard
    "receipt" -> Icons.Rounded.ReceiptLong
    "work" -> Icons.Rounded.Work
    "health" -> Icons.Rounded.HealthAndSafety
    "hospital" -> Icons.Rounded.LocalHospital
    "home" -> Icons.Rounded.HomeWork
    "globe" -> Icons.Rounded.Language
    "laptop" -> Icons.Rounded.LaptopMac
    "print" -> Icons.Rounded.Print
    "camera" -> Icons.Rounded.CameraAlt
    "bolt" -> Icons.Rounded.Bolt
    "verified" -> Icons.Rounded.VerifiedUser
    "support" -> Icons.Rounded.SupportAgent
    "shipping" -> Icons.Rounded.LocalShipping
    "assignment" -> Icons.Rounded.Assignment
    else -> Icons.Rounded.GridView
}

@Composable
fun AnimatedPulseDot(
    color: Color = ArsamMint,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "pulse_dot")
    val scale by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )
    val alpha by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    Box(modifier = modifier.size(size * 2f), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(color.copy(alpha = alpha))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun RemoteBadge(
    isRemote: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val extra = ArsamTheme.colors
    val bgColor = if (isRemote) {
        if (extra.isDark) Color(0xFF0E3A2F) else Color(0xFFE3FBF2)
    } else {
        if (extra.isDark) Color(0xFF3E2E14) else Color(0xFFFFF4E0)
    }
    val fgColor = if (isRemote) {
        if (extra.isDark) ArsamMint else Color(0xFF0A8F63)
    } else {
        if (extra.isDark) ArsamAmber else Color(0xFFB36B00)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 3.dp else 4.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = if (isRemote) Icons.Rounded.HomeWork else Icons.Rounded.Storefront,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp),
            )
            Text(
                text = if (isRemote) "دورکاری" else "نیاز به مراجعه",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fgColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ArsamTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val extra = ArsamTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("top_bar_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = extra.textPrimary,
                )
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = extra.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun ArsamBottomNavigationBar(
    currentRoute: String?,
    onSelectTab: (BottomNavTab) -> Unit,
    onCenterClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val pulse = rememberInfiniteTransition(label = "fab_pulse")
    val glowScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "fab_glow_scale",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (extra.isDark) 24.dp else 16.dp,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    ambientColor = ArsamBlue.copy(alpha = 0.22f),
                    spotColor = ArsamBlue.copy(alpha = 0.28f),
                ),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = extra.bottomBarBg,
            border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = if (extra.isDark) 0.9f else 0.7f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(68.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                BottomNavItem(
                    tab = BottomNavTab.HOME,
                    selected = currentRoute == BottomNavTab.HOME.route,
                    onClick = { onSelectTab(BottomNavTab.HOME) },
                    modifier = Modifier.weight(1f),
                )
                BottomNavItem(
                    tab = BottomNavTab.SERVICES,
                    selected = currentRoute?.startsWith("services") == true,
                    onClick = { onSelectTab(BottomNavTab.SERVICES) },
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(74.dp))
                BottomNavItem(
                    tab = BottomNavTab.ORDERS,
                    selected = currentRoute == BottomNavTab.ORDERS.route,
                    onClick = { onSelectTab(BottomNavTab.ORDERS) },
                    modifier = Modifier.weight(1f),
                )
                BottomNavItem(
                    tab = BottomNavTab.ACCOUNT,
                    selected = currentRoute == BottomNavTab.ACCOUNT.route,
                    onClick = { onSelectTab(BottomNavTab.ACCOUNT) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Box(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .offset(y = (-24).dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = glowScale
                        scaleY = glowScale
                    }
                    .clip(CircleShape)
                    .background(ArsamBlue.copy(alpha = if (extra.isDark) 0.25f else 0.16f))
            )
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = ArsamBlue,
                        spotColor = ArsamBlueLight,
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(ArsamBlueLight, ArsamBlue, ArsamBlueDeep))
                    )
                    .border(
                        width = 3.dp,
                        color = if (extra.isDark) Color(0xFF1F4280) else Color.White,
                        shape = CircleShape,
                    )
                    .clickable(onClick = onCenterClick)
                    .testTag("nav_center_quick_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = "ثبت سریع سفارش یا ارسال مدرک",
                    tint = Color.White,
                    modifier = Modifier.size(27.dp),
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: BottomNavTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    val activeColor = if (extra.isDark && tab == BottomNavTab.HOME) ArsamMint else MaterialTheme.colorScheme.primary
    val tint by animateColorAsState(
        targetValue = if (selected) activeColor else extra.textSecondary,
        label = "nav_tint",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "nav_scale",
    )

    Column(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tab.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) activeColor.copy(alpha = 0.14f) else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 3.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.labelFa,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.labelFa,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = tint,
            maxLines = 1,
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val extra = ArsamTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = containerColor ?: extra.glassCard,
        border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = if (extra.isDark) 0.9f else 0.7f)),
        shadowElevation = if (extra.isDark) 2.dp else 4.dp,
        onClick = onClick ?: {},
        enabled = onClick != null,
    ) {
        content()
    }
}

@Composable
fun IndependentBureauChip(modifier: Modifier = Modifier) {
    val extra = ArsamTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (extra.isDark) Color(0xFF162C4E) else Color(0xFFEAF2FF),
        border = BorderStroke(1.dp, extra.cardBorder),
    ) {
        Text(
            text = "دفتر خدمات اینترنتی مستقل آرسام (غیردولتی)",
            style = MaterialTheme.typography.labelSmall,
            color = extra.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}
