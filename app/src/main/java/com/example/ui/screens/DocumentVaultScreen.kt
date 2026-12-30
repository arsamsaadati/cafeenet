package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.DocumentImageHelper
import com.example.core.PersianUtils
import com.example.data.local.DocumentVaultEntity
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.ImageEnhanceSheet
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.launch

private data class VaultSlotSpec(
    val docType: String,
    val titleFa: String,
    val hintFa: String,
    val icon: ImageVector,
    val color: Color,
)

private val vaultSlots = listOf(
    VaultSlotSpec("national_front", "روی کارت ملی", "عکس واضح و بدون انعکاس نور از روی کارت ملی", Icons.Rounded.Badge, ArsamBlue),
    VaultSlotSpec("national_back", "پشت کارت ملی", "برای خدمات ثبت‌احوال، بانکی و یارانه", Icons.Rounded.Badge, ArsamPurple),
    VaultSlotSpec("shenasnameh", "صفحه اول شناسنامه", "موردنیاز برای بیشتر فرم‌های اداری و تحصیلی", Icons.Rounded.MenuBook, ArsamMint),
    VaultSlotSpec("car_card", "کارت خودرو", "برای خلافی، نوبت تعویض پلاک و معاینه فنی", Icons.Rounded.DirectionsCar, ArsamAmber),
    VaultSlotSpec("license", "گواهینامه رانندگی", "روی گواهینامه برای خدمات بیمه‌ای و خودرویی", Icons.Rounded.DirectionsCar, Color(0xFF0EA5E9)),
    VaultSlotSpec("insurance", "بیمه‌نامه شخص ثالث / بدنه", "برای یادآور تمدید و استعلام بیمه", Icons.Rounded.HealthAndSafety, ArsamRose),
    VaultSlotSpec("other", "سایر مدارک پرتکرار", "کارت دانشجویی، سند، فیش یا گواهی", Icons.Rounded.FolderShared, Color(0xFF64748B)),
)

@Composable
fun DocumentVaultScreen(
    documents: List<DocumentVaultEntity>,
    vaultLockEnabled: Boolean = false,
    onToggleVaultLock: (Boolean) -> Unit = {},
    onSaveDocument: (docType: String, titleFa: String, imageUri: String) -> Unit,
    onDeleteDocument: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingSlot by remember { mutableStateOf<VaultSlotSpec?>(null) }
    var enhanceTarget by remember { mutableStateOf<Pair<VaultSlotSpec, String>?>(null) }
    var deleteCandidate by remember { mutableStateOf<DocumentVaultEntity?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val slot = pendingSlot
        if (uri != null && slot != null) {
            scope.launch {
                val localUri = DocumentImageHelper.copyUriToVault(context, uri.toString(), slot.docType) ?: uri.toString()
                enhanceTarget = slot to localUri
            }
        }
        pendingSlot = null
    }

    enhanceTarget?.let { (slot, uriString) ->
        ImageEnhanceSheet(
            imageUri = uriString,
            titleFa = "بهینه‌سازی «${slot.titleFa}»",
            defaultWatermarkPurpose = slot.titleFa,
            onDismiss = {
                onSaveDocument(slot.docType, slot.titleFa, uriString)
                enhanceTarget = null
            },
            onSaved = { enhancedUri ->
                onSaveDocument(slot.docType, slot.titleFa, enhancedUri)
                enhanceTarget = null
            },
        )
    }

    deleteCandidate?.let { doc ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("حذف مدرک") },
            text = { Text("آیا «${doc.titleFa}» از کیف مدارک حذف شود؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDocument(doc.id)
                        deleteCandidate = null
                    },
                ) { Text("حذف", color = ArsamRose) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("انصراف") }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        ArsamTopBar(
            title = "کیف مدارک شخصی",
            subtitle = "${PersianUtils.toPersianDigits(documents.size.toString())} مدرک آماده استفاده مجدد",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ArsamMint.copy(alpha = if (extra.isDark) 0.16f else 0.1f),
                    border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = ArsamMint,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "حریم خصوصی قطعی: تصاویر مدارک شناسایی شما فقط داخل حافظه خصوصی و آفلاین همین گوشی نگهداری می‌شوند، از بکاپ خودکار خارج هستند و هرگز روی سرور آپلود نمی‌شوند.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = extra.textPrimary,
                        )
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = null,
                            tint = ArsamBlue,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "قفل اثر انگشت / رمز گوشی",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = extra.textPrimary,
                            )
                            Text(
                                text = "محافظت از ورود به کیف مدارک و کیف پول",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textSecondary,
                            )
                        }
                        Switch(
                            checked = vaultLockEnabled,
                            onCheckedChange = onToggleVaultLock,
                            modifier = Modifier.testTag("vault_lock_switch"),
                        )
                    }
                }
            }

            items(vaultSlots, key = { it.docType }) { slot ->
                val saved = documents.firstOrNull { it.docType == slot.docType }
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(slot.color.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(slot.icon, contentDescription = null, tint = slot.color, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = slot.titleFa,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = extra.textPrimary,
                                )
                                Text(
                                    text = if (saved != null) {
                                        "ذخیره‌شده در ${PersianUtils.formatTimestamp(saved.updatedAtMs)}"
                                    } else {
                                        slot.hintFa
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (saved != null) ArsamMint else extra.textSecondary,
                                )
                            }
                        }

                        if (saved != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            AsyncImage(
                                model = Uri.parse(saved.imageUri),
                                contentDescription = saved.titleFa,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { enhanceTarget = slot to saved.imageUri },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("vault_enhance_${slot.docType}"),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ArsamBlue.copy(alpha = 0.4f)),
                                ) {
                                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("اصلاح نور")
                                }
                                OutlinedButton(
                                    onClick = {
                                        pendingSlot = slot
                                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("جایگزینی")
                                }
                                IconButton(
                                    onClick = { deleteCandidate = saved },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("vault_delete_${slot.docType}"),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف مدرک", tint = ArsamRose)
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    pendingSlot = slot
                                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("vault_add_${slot.docType}"),
                                shape = RoundedCornerShape(13.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = slot.color),
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("افزودن و بهینه‌سازی تصویر", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
