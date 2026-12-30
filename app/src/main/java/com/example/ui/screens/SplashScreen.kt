package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.IndependentBureauChip
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamBlueDeep
import com.example.ui.theme.ArsamBlueLight
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    sessionLoaded: Boolean,
    isAuthenticatedOrGuest: Boolean,
    onNavigateHome: () -> Unit,
    onNavigateAuth: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 240f))
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(550))
    }
    LaunchedEffect(sessionLoaded) {
        if (sessionLoaded) {
            delay(1450L)
            if (isAuthenticatedOrGuest) onNavigateHome() else onNavigateAuth()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush),
        contentAlignment = Alignment.Center,
    ) {
        // Ambient radial glows
        Box(
            modifier = Modifier
                .size(340.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            ArsamBlue.copy(alpha = if (extra.isDark) 0.28f else 0.18f),
                            Color.Transparent,
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .scale(scale.value)
                    .size(124.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(34.dp),
                        ambientColor = ArsamBlue,
                        spotColor = ArsamBlueLight,
                    )
                    .clip(RoundedCornerShape(34.dp))
                    .border(2.dp, Color.White.copy(alpha = if (extra.isDark) 0.22f else 0.7f), RoundedCornerShape(34.dp)),
                contentAlignment = Alignment.Center,
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.arsam_launcher_icon)
                } else null
                AsyncImage(
                    model = R.drawable.arsam_launcher_icon,
                    contentDescription = "لوگوی کافی نت آرسام",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "کافی نت آرسام",
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = extra.textPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "سامانه هوشمند و غیرحضوری خدمات اینترنتی",
                style = MaterialTheme.typography.bodyLarge,
                color = extra.textSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(20.dp))

            IndependentBureauChip()

            Spacer(modifier = Modifier.height(36.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .size(width = 160.dp, height = 5.dp)
                    .clip(CircleShape),
                color = ArsamBlue,
                trackColor = if (extra.isDark) Color(0xFF1C3257) else Color(0xFFD6E5FF),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = ArsamMint.copy(alpha = if (extra.isDark) 0.16f else 0.14f),
            ) {
                Text(
                    text = "سریع • مطمئن • بدون مراجعه حضوری",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (extra.isDark) ArsamMint else ArsamBlueDeep,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "نسخه ۱.۰",
                style = MaterialTheme.typography.bodySmall,
                color = extra.textSecondary,
            )
        }
    }
}
