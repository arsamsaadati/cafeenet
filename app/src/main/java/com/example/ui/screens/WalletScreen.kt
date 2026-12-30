package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.core.PromoCodes
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletScreen(
    user: UserEntity?,
    transactions: List<WalletTransactionEntity>,
    onTopUp: (Long) -> Unit,
    onApplyReferralCode: (String) -> Unit,
    onCopyNotice: (String) -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    var friendCode by remember { mutableStateOf("") }
    val balance = user?.walletBalanceToman ?: 0L
    val myCode = user?.referralCode?.takeIf { it.isNotBlank() }
        ?: PromoCodes.generateReferralCode(user?.phone.orEmpty())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        ArsamTopBar(
            title = "کیف پول و کد معرفی",
            subtitle = "پرداخت سریع، تسویه مرحله‌ای و هدیه دوستان",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Balance Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0E4EC7), Color(0xFF1A73F8), Color(0xFF0CB882))
                            )
                        )
                        .padding(22.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(24.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "موجودی فعلی کیف پول آرسام",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Text(
                                    text = PersianUtils.formatToman(balance),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.18f),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "افزایش موجودی فعلاً در حالت نمایشی است و آماده اتصال به درگاه پرداخت بانکی می‌باشد.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                )
                            }
                        }
                    }
                }
            }

            // Preset Top-Up Amounts
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AddCard, contentDescription = null, tint = ArsamBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "افزایش سریع موجودی (نمایشی)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = extra.textPrimary,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        val amounts = listOf(50_000L, 100_000L, 200_000L, 500_000L)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            amounts.forEach { amt ->
                                Button(
                                    onClick = { onTopUp(amt) },
                                    shape = RoundedCornerShape(13.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue.copy(alpha = 0.12f), contentColor = ArsamBlue),
                                    elevation = ButtonDefaults.buttonElevation(0.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("wallet_topup_$amt"),
                                ) {
                                    Text(
                                        text = "+ ${PersianUtils.formatToman(amt)}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Referral Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = ArsamPurple)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "معرفی به دوستان (+۲۵ هزار تومان هدیه)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = extra.textPrimary,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "کد اختصاصی خود را برای دوستان بفرستید؛ با ثبت کد، کیف پول شما شارژ هدیه می‌گیرد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ArsamPurple.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, ArsamPurple.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = myCode,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ArsamPurple,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("referral_code", myCode))
                                            onCopyNotice("کد معرفی $myCode کپی شد.")
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("کپی")
                                    }
                                    Button(
                                        onClick = {
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "من کارهای اینترنتی و اداری‌ام را غیرحضوری با «کافی نت آرسام» انجام می‌دهم. با کد معرف $myCode هدیه عضویت بگیر!",
                                                )
                                            }
                                            runCatching { context.startActivity(Intent.createChooser(share, "ارسال کد معرفی")) }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ArsamPurple),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = "اشتراک‌گذاری", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        if (user?.referredByCode.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = friendCode,
                                    onValueChange = { friendCode = it.uppercase().take(12) },
                                    label = { Text("کد معرف دوستتان") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("wallet_referral_input"),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                Button(
                                    onClick = {
                                        onApplyReferralCode(friendCode)
                                        friendCode = ""
                                    },
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("wallet_referral_apply_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ArsamMint),
                                ) {
                                    Text("ثبت", color = Color.White)
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "کد معرف ثبت‌شده: ${user?.referredByCode}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ArsamMint,
                            )
                        }
                    }
                }
            }

            // Promo Codes Hint Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ArsamAmber.copy(alpha = if (extra.isDark) 0.14f else 0.12f),
                    border = BorderStroke(1.dp, ArsamAmber.copy(alpha = 0.35f)),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                        Text(
                            text = "کدهای تخفیف فعال در مرحله پرداخت:",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = extra.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ARSAM10 (۱۰٪) • WELCOME15 (۱۵٪) • KONKUR20 (۲۰٪)",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = if (extra.isDark) ArsamAmber else Color(0xFF9A5B00),
                        )
                    }
                }
            }

            // Transaction History
            item {
                Text(
                    text = "گردش حساب کیف پول",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            if (transactions.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "هنوز تراکنشی ثبت نشده است.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textSecondary,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    val isCredit = tx.amountToman >= 0L
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background((if (isCredit) ArsamMint else ArsamRose).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isCredit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                    contentDescription = null,
                                    tint = if (isCredit) ArsamMint else ArsamRose,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extra.textPrimary,
                                )
                                Text(
                                    text = PersianUtils.formatTimestamp(tx.timestampMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                            }
                            Text(
                                text = (if (isCredit) "+ " else "- ") + PersianUtils.formatToman(kotlin.math.abs(tx.amountToman)),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (isCredit) ArsamMint else ArsamRose,
                            )
                        }
                    }
                }
            }
        }
    }
}
