package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.BiometricCheckResult
import com.example.core.BiometricLockHelper
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme

@Composable
fun SecurityLockGate(
    enabled: Boolean,
    titleFa: String,
    subtitleFa: String = "این بخش حاوی اطلاعات شخصی است و با قفل امنیتی گوشی محافظت می‌شود.",
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        content()
        return
    }

    val context = LocalContext.current
    val extra = ArsamTheme.colors
    var unlocked by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    fun triggerAuth() {
        BiometricLockHelper.authenticate(
            context = context,
            titleFa = titleFa,
            subtitleFa = subtitleFa,
        ) { result ->
            when (result) {
                BiometricCheckResult.AUTHENTICATED -> unlocked = true
                BiometricCheckResult.NOT_AVAILABLE -> {
                    statusMsg = "روی این دستگاه قفل صفحه یا اثر انگشت تنظیم نشده است."
                    unlocked = true
                }
                BiometricCheckResult.FAILED -> statusMsg = "تأیید هویت انجام نشد؛ دوباره تلاش کنید."
                BiometricCheckResult.CANCELLED -> statusMsg = "برای ورود، احراز هویت لازم است."
            }
        }
    }

    LaunchedEffect(Unit) {
        triggerAuth()
    }

    if (unlocked) {
        content()
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(extra.bgBrush)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = extra.glassCard,
                border = BorderStroke(1.dp, extra.cardBorder),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(ArsamBlue.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = ArsamBlue,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    Text(
                        text = titleFa,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = extra.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = subtitleFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    if (!statusMsg.isNullOrBlank()) {
                        Text(
                            text = statusMsg!!,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = ArsamRose,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = ::triggerAuth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("security_unlock_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArsamMint),
                    ) {
                        Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("باز کردن با اثر انگشت یا رمز گوشی", color = Color.White)
                    }
                    TextButton(onClick = onBack) {
                        Text("بازگشت")
                    }
                }
            }
        }
    }
}
