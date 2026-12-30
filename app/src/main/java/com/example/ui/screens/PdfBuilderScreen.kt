package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.core.MultiPagePdfHelper
import com.example.core.OrderReceiptPdfHelper
import com.example.core.PersianUtils
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun PdfBuilderScreen(
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val selectedUris = remember { mutableStateListOf<String>() }
    var docTitle by remember { mutableStateOf("Madarek_Arsam") }
    var highClarityBw by remember { mutableStateOf(true) }
    var compactSize by remember { mutableStateOf(true) }
    var addWatermark by remember { mutableStateOf(false) }
    var watermarkText by remember { mutableStateOf("فقط جهت ارائه در سامانه مربوطه") }
    var isBuilding by remember { mutableStateOf(false) }
    var generatedFile by remember { mutableStateOf<File?>(null) }

    val multiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(12),
    ) { uris ->
        uris.forEach { u ->
            val str = u.toString()
            if (!selectedUris.contains(str)) selectedUris.add(str)
        }
        generatedFile = null
    }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { targetUri ->
        val file = generatedFile
        if (targetUri != null && file != null) {
            scope.launch {
                val ok = OrderReceiptPdfHelper.writePdfToUri(context, file, targetUri)
                onNotify(if (ok) "فایل PDF چندصفحه‌ای ذخیره شد." else "ذخیره فایل انجام نشد.")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        ArsamTopBar(
            title = "تبدیل عکس به PDF چندصفحه‌ای",
            subtitle = "ساخت کاملاً محلی روی گوشی بدون آپلود روی سرور",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = docTitle,
                            onValueChange = { docTitle = it.take(40) },
                            label = { Text("نام فایل PDF") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("حالت سند واضح (سیاه‌وسفید)", style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                            Switch(checked = highClarityBw, onCheckedChange = { highClarityBw = it; generatedFile = null })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("فشرده‌سازی کم‌حجم (مناسب سایت‌های اداری)", style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                            Switch(checked = compactSize, onCheckedChange = { compactSize = it; generatedFile = null })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("درج واترمارک امنیتی روی همه صفحات", style = MaterialTheme.typography.bodyMedium, color = extra.textPrimary)
                            Switch(checked = addWatermark, onCheckedChange = { addWatermark = it; generatedFile = null })
                        }
                        if (addWatermark) {
                            OutlinedTextField(
                                value = watermarkText,
                                onValueChange = { watermarkText = it.take(60); generatedFile = null },
                                label = { Text("متن واترمارک") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                            )
                        }

                        Button(
                            onClick = {
                                multiPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pdf_builder_add_images"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("انتخاب عکس‌های صفحات (${PersianUtils.toPersianDigits(selectedUris.size.toString())} صفحه)", color = Color.White)
                        }
                    }
                }
            }

            itemsIndexed(selectedUris) { idx, uriStr ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = Uri.parse(uriStr),
                            contentDescription = "صفحه ${idx + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "صفحه ${PersianUtils.toPersianDigits((idx + 1).toString())}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = extra.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            enabled = idx > 0,
                            onClick = {
                                val item = selectedUris.removeAt(idx)
                                selectedUris.add(idx - 1, item)
                                generatedFile = null
                            },
                        ) { Icon(Icons.Rounded.ArrowUpward, contentDescription = "بالا") }
                        IconButton(
                            enabled = idx < selectedUris.lastIndex,
                            onClick = {
                                val item = selectedUris.removeAt(idx)
                                selectedUris.add(idx + 1, item)
                                generatedFile = null
                            },
                        ) { Icon(Icons.Rounded.ArrowDownward, contentDescription = "پایین") }
                        IconButton(
                            onClick = {
                                selectedUris.removeAt(idx)
                                generatedFile = null
                            },
                        ) { Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = ArsamRose) }
                    }
                }
            }

            if (selectedUris.isNotEmpty()) {
                item {
                    Button(
                        enabled = !isBuilding,
                        onClick = {
                            isBuilding = true
                            scope.launch {
                                val file = MultiPagePdfHelper.buildMultiPagePdf(
                                    context = context,
                                    title = docTitle,
                                    imageUris = selectedUris.toList(),
                                    highClarityBw = highClarityBw,
                                    compactSize = compactSize,
                                    watermarkText = if (addWatermark) watermarkText else null,
                                )
                                isBuilding = false
                                generatedFile = file
                                onNotify(
                                    if (file != null) "فایل PDF با حجم ${MultiPagePdfHelper.formatFileSize(file.length())} ساخته شد."
                                    else "ساخت PDF ناموفق بود."
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("pdf_builder_generate"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ArsamMint),
                    ) {
                        if (isBuilding) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ساخت فایل PDF مرتب", color = Color.White)
                        }
                    }
                }
            }

            generatedFile?.let { file ->
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ArsamMint.copy(alpha = if (extra.isDark) 0.16f else 0.1f),
                        border = BorderStroke(1.5.dp, ArsamMint.copy(alpha = 0.5f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "فایل آماده است • حجم: ${MultiPagePdfHelper.formatFileSize(file.length())}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = extra.textPrimary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = { saveLauncher.launch(file.name) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ArsamMint),
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ذخیره", color = Color.White)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val share = OrderReceiptPdfHelper.buildShareIntent(context, file, docTitle)
                                        runCatching { context.startActivity(Intent.createChooser(share, "اشتراک‌گذاری PDF")) }
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ArsamMint),
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, tint = ArsamMint)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("اشتراک‌گذاری", color = ArsamMint)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
