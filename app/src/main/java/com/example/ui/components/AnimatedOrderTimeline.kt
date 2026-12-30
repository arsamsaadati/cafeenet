package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.data.model.OrderStatus
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamBlueLight
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.delay

@Composable
fun AnimatedOrderTimeline(
    status: OrderStatus,
    createdAtMs: Long,
    estimatedCompletionAtMs: Long,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    if (status == OrderStatus.CANCELLED) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = ArsamRose.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, ArsamRose.copy(alpha = 0.35f)),
        ) {
            Text(
                text = "این سفارش لغو شده است.",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = ArsamRose,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            )
        }
        return
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val isActive = status != OrderStatus.COMPLETED

    // Live 1-second tick for incomplete orders
    LaunchedEffect(isActive, estimatedCompletionAtMs) {
        if (!isActive || estimatedCompletionAtMs <= 0L) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val totalDurationMs = (estimatedCompletionAtMs - createdAtMs).coerceAtLeast(1L)
    val remainingMs = (estimatedCompletionAtMs - nowMs).coerceAtLeast(0L)
    val stageFloor = when (status) {
        OrderStatus.PENDING -> 0.18f
        OrderStatus.REVIEWING -> 0.44f
        OrderStatus.IN_PROGRESS -> 0.72f
        OrderStatus.COMPLETED -> 1f
        OrderStatus.CANCELLED -> 0f
    }
    val timeRatio = if (estimatedCompletionAtMs > createdAtMs) {
        (1f - (remainingMs.toFloat() / totalDurationMs.toFloat())).coerceIn(0f, 0.96f)
    } else stageFloor

    val targetProgress = if (status == OrderStatus.COMPLETED) 1f else maxOf(stageFloor, timeRatio)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "timeline_progress",
    )

    val shimmerTransition = rememberInfiniteTransition(label = "timeline_shimmer")
    val shimmerOffset by shimmerTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "timeline_shimmer_offset",
    )
    val pulseScale by shimmerTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.36f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "active_node_pulse",
    )

    val stages = listOf("ثبت", "بررسی", "انجام", "تحویل")
    val barBrush = Brush.horizontalGradient(
        0f to ArsamBlue,
        (shimmerOffset - 0.18f).coerceIn(0f, 1f) to ArsamBlueLight,
        shimmerOffset.coerceIn(0f, 1f) to Color.White.copy(alpha = 0.9f),
        (shimmerOffset + 0.18f).coerceIn(0f, 1f) to ArsamMint,
        1f to if (status == OrderStatus.COMPLETED) ArsamMint else ArsamPurple,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
    ) {
        // Countdown / Status banner
        if (isActive && estimatedCompletionAtMs > 0L) {
            val remainingText = formatRemainingTime(remainingMs)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = status.color.copy(alpha = if (extra.isDark) 0.18f else 0.12f),
                border = BorderStroke(1.dp, status.color.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = if (compact) 6.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AnimatedPulseDot(color = status.color, size = 6.dp)
                        Text(
                            text = if (remainingMs > 0L) "زمان باقی‌مانده تا تحویل:" else "در حال نهایی‌سازی تحویل",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extra.textPrimary,
                        )
                    }
                    if (remainingMs > 0L) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = status.color,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = remainingText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = status.color,
                            )
                        }
                    }
                }
            }
        } else if (status == OrderStatus.COMPLETED) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ArsamMint.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        tint = ArsamMint,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "کار با موفقیت تکمیل و آماده تحویل است",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ArsamMint,
                    )
                }
            }
        }

        // Animated shimmering progress track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 7.dp else 9.dp)
                .clip(RoundedCornerShape(50))
                .background(extra.cardBorder.copy(alpha = 0.45f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceIn(0.06f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(if (isActive) barBrush else Brush.horizontalGradient(listOf(ArsamMint, ArsamMint)))
            )
        }

        // Stage indicator nodes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            stages.forEachIndexed { idx, label ->
                val done = idx < status.stepIndex || status == OrderStatus.COMPLETED
                val current = idx == status.stepIndex && isActive
                val nodeColor = when {
                    done -> ArsamMint
                    current -> status.color
                    else -> extra.cardBorder
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier.size(if (compact) 22.dp else 28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (current) {
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 20.dp else 26.dp)
                                    .graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                    }
                                    .clip(CircleShape)
                                    .background(nodeColor.copy(alpha = 0.28f))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(if (compact) 18.dp else 22.dp)
                                .clip(CircleShape)
                                .background(nodeColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (done) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (compact) 12.dp else 14.dp),
                                )
                            } else {
                                Text(
                                    text = PersianUtils.toPersianDigits((idx + 1).toString()),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (current) Color.White else extra.textSecondary,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (done || current) FontWeight.Bold else FontWeight.Normal,
                        ),
                        color = if (done || current) extra.textPrimary else extra.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun formatRemainingTime(remainingMs: Long): String {
    val totalSec = (remainingMs / 1000L).coerceAtLeast(0L)
    val hours = totalSec / 3600
    val minutes = (totalSec % 3600) / 60
    val seconds = totalSec % 60
    return when {
        hours > 0 -> PersianUtils.toPersianDigits("${hours} ساعت و ${minutes} دقیقه")
        minutes > 0 -> PersianUtils.toPersianDigits("${minutes} دقیقه و ${seconds} ثانیه")
        else -> PersianUtils.toPersianDigits("${seconds} ثانیه")
    }
}
