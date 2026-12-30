package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.core.OrderReceiptPdfHelper
import com.example.core.PersianUtils
import com.example.core.RecordedVoiceClip
import com.example.core.VoiceNotePlayer
import com.example.data.local.DocumentVaultEntity
import com.example.data.local.OrderEntity
import com.example.data.local.OrderMessageEntity
import com.example.data.model.OrderStatus
import com.example.ui.components.AnimatedOrderTimeline
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.ImageEnhanceSheet
import com.example.ui.components.VaultPickerSheet
import com.example.ui.components.VoiceMessageBubbleContent
import com.example.ui.components.VoiceRecorderBar
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

@Composable
fun OrderDetailScreen(
    order: OrderEntity?,
    messages: List<OrderMessageEntity>,
    userFullName: String = "",
    vaultDocuments: List<DocumentVaultEntity> = emptyList(),
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendVoiceMessage: (String, Int) -> Unit = { _, _ -> },
    onResolveMissingDoc: (Long, String) -> Unit = { _, _ -> },
    onSettleRemaining: (Long) -> Unit = {},
    onSubmitRating: (Long, Int, String) -> Unit = { _, _, _ -> },
    onReorderClick: (OrderEntity) -> Unit = {},
    onNotify: (String) -> Unit = {},
    onCancelOrder: (Long, String) -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val voicePlayer = remember { VoiceNotePlayer() }

    var draftMessage by remember { mutableStateOf("") }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showVaultPicker by remember { mutableStateOf(false) }
    var enhanceMissingUri by remember { mutableStateOf<String?>(null) }
    var playingAudioPath by remember { mutableStateOf<String?>(null) }
    var draftVoice by remember { mutableStateOf<RecordedVoiceClip?>(null) }
    var pendingPdfFile by remember { mutableStateOf<File?>(null) }

    var ratingStars by remember(order?.id, order?.ratingStars) { mutableIntStateOf(order?.ratingStars ?: 0) }
    var ratingComment by remember(order?.id, order?.ratingComment) { mutableStateOf(order?.ratingComment.orEmpty()) }

    DisposableEffect(Unit) {
        onDispose { voicePlayer.stop() }
    }

    val missingDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) enhanceMissingUri = uri.toString()
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { targetUri ->
        val file = pendingPdfFile
        if (targetUri != null && file != null) {
            scope.launch {
                val ok = OrderReceiptPdfHelper.writePdfToUri(context, file, targetUri)
                onNotify(if (ok) "فایل PDF با موفقیت ذخیره شد." else "ذخیره فایل انجام نشد.")
            }
        }
        pendingPdfFile = null
    }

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

    if (showVaultPicker) {
        VaultPickerSheet(
            documents = vaultDocuments,
            onDismiss = { showVaultPicker = false },
            onSelectDocument = { doc ->
                showVaultPicker = false
                onResolveMissingDoc(order.id, doc.imageUri)
            },
        )
    }

    enhanceMissingUri?.let { uriStr ->
        ImageEnhanceSheet(
            imageUri = uriStr,
            titleFa = "بهینه‌سازی مدرک جایگزین",
            defaultWatermarkPurpose = order.serviceTitle,
            onDismiss = {
                onResolveMissingDoc(order.id, uriStr)
                enhanceMissingUri = null
            },
            onSaved = { enhancedUri ->
                onResolveMissingDoc(order.id, enhancedUri)
                enhanceMissingUri = null
            },
        )
    }

    val status = OrderStatus.fromCode(order.statusCode)
    val payable = (order.feeToman - order.discountToman).coerceAtLeast(0L)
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
                ) { Text("بله، لغو شود", color = ArsamRose) }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("انصراف") }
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
                    Icon(Icons.Rounded.Call, contentDescription = "تماس با پشتیبانی", tint = ArsamMint)
                }
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Missing Document Action Card
            if (!order.missingDocRequest.isNullOrBlank() && status != OrderStatus.CANCELLED) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ArsamRose.copy(alpha = if (extra.isDark) 0.18f else 0.1f),
                        border = BorderStroke(1.5.dp, ArsamRose.copy(alpha = 0.55f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ArsamRose)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "نیاز به تکمیل مدرک ناقص",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ArsamRose,
                                )
                            }
                            Text(
                                text = order.missingDocRequest,
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textPrimary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        missingDocPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("order_fix_missing_gallery"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ArsamRose),
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ارسال عکس جدید", color = Color.White)
                                }
                                OutlinedButton(
                                    onClick = { showVaultPicker = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("order_fix_missing_vault"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ArsamRose.copy(alpha = 0.5f)),
                                ) {
                                    Icon(Icons.Rounded.FolderShared, contentDescription = null, tint = ArsamRose, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("کیف مدارک", color = ArsamRose)
                                }
                            }
                        }
                    }
                }
            }

            // Deliverable PDF & Share Card (for completed orders or ready deliverables)
            if (order.deliverableReady || status == OrderStatus.COMPLETED) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ArsamMint.copy(alpha = if (extra.isDark) 0.16f else 0.1f),
                        border = BorderStroke(1.5.dp, ArsamMint.copy(alpha = 0.5f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = ArsamMint)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = order.deliverableTitle?.takeIf { it.isNotBlank() } ?: "رسید و فایل نهایی سفارش آماده است",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = extra.textPrimary,
                                )
                            }
                            if (!order.deliverableSummary.isNullOrBlank()) {
                                Text(
                                    text = order.deliverableSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val file = OrderReceiptPdfHelper.generateOrderPdf(context, order, userFullName)
                                            if (file != null) {
                                                pendingPdfFile = file
                                                savePdfLauncher.launch("Arsam_${order.trackingCode}.pdf")
                                            } else {
                                                onNotify("تولید فایل PDF انجام نشد.")
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("order_download_pdf"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ArsamMint),
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ذخیره PDF", color = Color.White)
                                }
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            val file = OrderReceiptPdfHelper.generateOrderPdf(context, order, userFullName)
                                            if (file != null) {
                                                val intent = OrderReceiptPdfHelper.buildShareIntent(context, file, order.trackingCode)
                                                runCatching {
                                                    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری رسید PDF"))
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("order_share_pdf"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.55f)),
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, tint = ArsamMint, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("اشتراک‌گذاری", color = ArsamMint)
                                }
                            }
                        }
                    }
                }
            }

            // Order Summary, Timeline & Payment Breakdown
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
                            text = "تاریخ ثبت: ${PersianUtils.formatTimestamp(order.createdAtMs)} • مبلغ نهایی: ${PersianUtils.formatToman(payable)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                        )
                        if (order.deliverySlotFa.isNotBlank() || order.forFamilyMemberName.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = buildString {
                                    if (order.deliverySlotFa.isNotBlank()) append("زمان تحویل: ${order.deliverySlotFa}")
                                    if (order.deliverySlotFa.isNotBlank() && order.forFamilyMemberName.isNotBlank()) append(" • ")
                                    if (order.forFamilyMemberName.isNotBlank()) append("برای: ${order.forFamilyMemberName}")
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ArsamPurple,
                            )
                        }
                        if (order.discountToman > 0L) {
                            Text(
                                text = "تخفیف اعمال‌شده (${order.promoCode ?: "ویژه"}): ${PersianUtils.formatToman(order.discountToman)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ArsamMint,
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        AnimatedOrderTimeline(
                            status = status,
                            createdAtMs = order.createdAtMs,
                            estimatedCompletionAtMs = order.estimatedCompletionAtMs,
                            compact = false,
                        )

                        if (order.remainingAmountToman > 0L && status != OrderStatus.CANCELLED) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onSettleRemaining(order.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("order_settle_remaining_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ArsamPurple),
                            ) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("تسویه مانده (${PersianUtils.formatToman(order.remainingAmountToman)}) از کیف پول", color = Color.White)
                            }
                        }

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
                                                Text(label, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = extra.textPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!order.attachmentUri.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("مدرک پیوست‌شده", style = MaterialTheme.typography.labelMedium, color = extra.textSecondary)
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

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onReorderClick(order) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("order_detail_reorder_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("سفارش دوباره")
                            }
                            if (status == OrderStatus.PENDING) {
                                OutlinedButton(
                                    onClick = { showCancelDialog = true },
                                    border = BorderStroke(1.dp, ArsamRose.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArsamRose),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("order_cancel_button"),
                                ) {
                                    Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("لغو سفارش")
                                }
                            }
                        }
                    }
                }
            }

            // Star Rating Card for Completed Orders
            if (status == OrderStatus.COMPLETED) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = if (order.ratingStars > 0) "امتیاز ثبت‌شده شما" else "از کیفیت انجام این سفارش راضی بودید؟",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = extra.textPrimary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { star ->
                                    IconButton(
                                        onClick = { ratingStars = star },
                                        modifier = Modifier.testTag("order_star_$star"),
                                    ) {
                                        Icon(
                                            imageVector = if (star <= ratingStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = "امتیاز $star",
                                            tint = if (star <= ratingStars) ArsamAmber else extra.textSecondary,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = ratingComment,
                                onValueChange = { ratingComment = it },
                                label = { Text("نظر کوتاه شما (اختیاری)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                maxLines = 2,
                            )
                            Button(
                                enabled = ratingStars > 0,
                                onClick = { onSubmitRating(order.id, ratingStars, ratingComment.trim()) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("order_submit_rating_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
                            ) {
                                Text("ثبت امتیاز و نظر")
                            }
                        }
                    }
                }
            }

            // Messages Header
            item {
                Text(
                    text = "گفتگو و ارسال مدارک یا ویس به کارشناس",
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
                            if (!msg.attachmentUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = Uri.parse(msg.attachmentUri),
                                    contentDescription = "مدرک پیوست‌شده",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(12.dp)),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            if (!msg.audioPath.isNullOrBlank()) {
                                VoiceMessageBubbleContent(
                                    audioPath = msg.audioPath,
                                    durationSec = msg.audioDurationSec,
                                    isFromUser = msg.isFromUser,
                                    player = voicePlayer,
                                    currentlyPlayingPath = playingAudioPath,
                                    onPlayingPathChanged = { playingAudioPath = it },
                                )
                            } else {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isFromUser) Color.White else extra.textPrimary,
                                )
                            }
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

        // Message Composer with Voice Recorder
        Surface(
            color = extra.bottomBarBg,
            border = BorderStroke(1.dp, extra.cardBorder),
            shadowElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (draftVoice != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            VoiceRecorderBar(
                                recordedClip = draftVoice,
                                onClipRecorded = { draftVoice = it },
                                onClearClip = { draftVoice = null },
                            )
                        }
                        IconButton(
                            onClick = {
                                val clip = draftVoice
                                if (clip != null) {
                                    onSendVoiceMessage(clip.path, clip.durationSec)
                                    draftVoice = null
                                }
                            },
                            modifier = Modifier.testTag("order_send_voice_button"),
                        ) {
                            Surface(shape = CircleShape, color = ArsamMint) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "ارسال ویس",
                                    tint = Color.White,
                                    modifier = Modifier.padding(10.dp).size(20.dp),
                                )
                            }
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VoiceRecorderBar(
                            recordedClip = null,
                            onClipRecorded = { draftVoice = it },
                            onClearClip = {},
                            compactIconOnly = true,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(
                            value = draftMessage,
                            onValueChange = { draftMessage = it },
                            placeholder = { Text("پیام یا سوال خود را بنویسید...") },
                            modifier = Modifier.weight(1f).testTag("order_message_input"),
                            maxLines = 3,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ArsamBlue,
                                unfocusedBorderColor = extra.cardBorder,
                            ),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (draftMessage.isNotBlank()) {
                                    onSendMessage(draftMessage)
                                    draftMessage = ""
                                }
                            },
                            modifier = Modifier.testTag("order_send_message_button"),
                        ) {
                            Surface(shape = CircleShape, color = ArsamBlue) {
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
    }
}
