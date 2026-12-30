package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DocumentImageHelper
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageEnhanceSheet(
    imageUri: String,
    titleFa: String = "بهینه‌سازی و صاف‌کردن تصویر مدرک",
    defaultWatermarkPurpose: String = "خدمات کافی نت آرسام",
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit,
) {
    val context = LocalContext.current
    val extra = ArsamTheme.colors
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    var rotation by remember { mutableFloatStateOf(0f) }
    var brightness by remember { mutableFloatStateOf(8f) }
    var contrast by remember { mutableFloatStateOf(1.12f) }
    var highClarityBw by remember { mutableStateOf(false) }
    var watermarkEnabled by remember { mutableStateOf(false) }
    var watermarkPurpose by remember { mutableStateOf("فقط جهت $defaultWatermarkPurpose — کافی نت آرسام") }

    LaunchedEffect(imageUri) {
        isLoading = true
        sourceBitmap = DocumentImageHelper.loadPreviewBitmap(context, imageUri)
        isLoading = false
    }

    LaunchedEffect(sourceBitmap, rotation, brightness, contrast, highClarityBw, watermarkEnabled, watermarkPurpose) {
        val src = sourceBitmap ?: return@LaunchedEffect
        previewBitmap = withContext(Dispatchers.Default) {
            DocumentImageHelper.applyAdjustments(
                source = src,
                rotationDegrees = rotation,
                brightness = brightness,
                contrast = contrast,
                highClarityBw = highClarityBw,
                watermarkText = if (watermarkEnabled) watermarkPurpose.trim() else null,
                context = context,
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = ArsamBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = titleFa,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (extra.isDark) Color(0xFF0E1B33) else Color(0xFFEAF0FB)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isLoading -> CircularProgressIndicator(color = ArsamBlue)
                    previewBitmap != null -> Image(
                        bitmap = previewBitmap!!.asImageBitmap(),
                        contentDescription = "پیش‌نمایش مدرک بهینه‌شده",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> Text("بارگذاری تصویر ممکن نشد.", color = extra.textSecondary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { rotation = (rotation + 90f) % 360f },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("enhance_rotate_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ArsamBlue.copy(alpha = 0.4f)),
                ) {
                    Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("چرخش ۹۰°")
                }

                Surface(
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (highClarityBw) ArsamBlue.copy(alpha = 0.14f) else extra.glassCard,
                    border = BorderStroke(1.dp, if (highClarityBw) ArsamBlue else extra.cardBorder),
                    onClick = { highClarityBw = !highClarityBw },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Contrast, contentDescription = null, tint = ArsamBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "حالت سند واضح",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = extra.textPrimary,
                            )
                        }
                        Switch(
                            checked = highClarityBw,
                            onCheckedChange = { highClarityBw = it },
                        )
                    }
                }
            }

            // Security Watermark Toggle & Custom Purpose Text
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (watermarkEnabled) ArsamMint.copy(alpha = 0.14f) else extra.glassCard,
                border = BorderStroke(1.dp, if (watermarkEnabled) ArsamMint else extra.cardBorder),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ArsamMint, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "واترمارک امنیتی روی عکس مدرک",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = extra.textPrimary,
                                )
                                Text(
                                    text = "جلوگیری از سوءاستفاده از کارت ملی و شناسنامه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textSecondary,
                                )
                            }
                        }
                        Switch(
                            checked = watermarkEnabled,
                            onCheckedChange = { watermarkEnabled = it },
                            modifier = Modifier.testTag("enhance_watermark_switch"),
                        )
                    }
                    if (watermarkEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = watermarkPurpose,
                            onValueChange = { watermarkPurpose = it.take(70) },
                            label = { Text("متن واترمارک") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }
                }
            }

            Column {
                Text(
                    text = "روشنایی تصویر",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textSecondary,
                )
                Slider(
                    value = brightness,
                    onValueChange = { brightness = it },
                    valueRange = -50f..60f,
                    colors = SliderDefaults.colors(thumbColor = ArsamBlue, activeTrackColor = ArsamBlue),
                )
                Text(
                    text = "وضوح و کنتراست",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textSecondary,
                )
                Slider(
                    value = contrast,
                    onValueChange = { contrast = it },
                    valueRange = 0.75f..1.65f,
                    colors = SliderDefaults.colors(thumbColor = ArsamMint, activeTrackColor = ArsamMint),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        rotation = 0f
                        brightness = 8f
                        contrast = 1.12f
                        highClarityBw = false
                        watermarkEnabled = false
                    },
                    modifier = Modifier
                        .weight(0.75f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("بازنشانی")
                }
                Button(
                    enabled = previewBitmap != null && !isSaving,
                    onClick = {
                        val bmp = previewBitmap ?: return@Button
                        isSaving = true
                        scope.launch {
                            val savedUri = DocumentImageHelper.saveBitmapToVault(context, bmp, "enhanced")
                            isSaving = false
                            if (savedUri != null) {
                                onSaved(savedUri)
                            } else {
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.25f)
                        .height(50.dp)
                        .testTag("enhance_save_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArsamMint),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ذخیره تصویر واضح", color = Color.White)
                    }
                }
            }
        }
    }
}
