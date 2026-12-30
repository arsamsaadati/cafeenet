package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.core.IranValidators
import com.example.data.local.SavedRecordEntity
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme

private val recordTypeSpecs = listOf(
    "sheba" to "شماره شبا",
    "postal_code" to "کد پستی",
    "tracking_code" to "کد رهگیری",
    "plate" to "پلاک خودرو",
    "bill_id" to "شناسه قبض",
    "other" to "سایر",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SavedRecordsScreen(
    records: List<SavedRecordEntity>,
    onSaveRecord: (recordType: String, labelFa: String, valueText: String, note: String) -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onCopyNotice: (String) -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    var filterType by remember { mutableStateOf("all") }
    var showAddSheet by remember { mutableStateOf(false) }

    var draftType by remember { mutableStateOf("sheba") }
    var draftLabel by remember { mutableStateOf("") }
    var draftValue by remember { mutableStateOf("") }
    var draftNote by remember { mutableStateOf("") }

    val liveValidation = remember(draftType, draftValue) {
        when {
            draftValue.isBlank() -> null
            draftType == "sheba" -> IranValidators.validateSheba(draftValue)
            draftType == "postal_code" -> IranValidators.validatePostalCode(draftValue)
            else -> null
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "ذخیره در آرشیو امن",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    recordTypeSpecs.forEach { (key, label) ->
                        FilterChip(
                            selected = draftType == key,
                            onClick = { draftType = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArsamBlue,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = draftLabel,
                    onValueChange = { draftLabel = it },
                    label = { Text("عنوان (مثلاً شبا بانک ملت / کد پستی منزل)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("archive_label_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = draftValue,
                    onValueChange = { draftValue = it },
                    label = { Text("کد یا شماره") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("archive_value_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                liveValidation?.let { v ->
                    Text(
                        text = v.messageFa,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = if (v.isValid) ArsamMint else ArsamRose,
                    )
                }
                OutlinedTextField(
                    value = draftNote,
                    onValueChange = { draftNote = it },
                    label = { Text("توضیح کوتاه (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Button(
                    onClick = {
                        val finalVal = if (liveValidation != null && liveValidation.normalizedValue.isNotBlank()) {
                            liveValidation.normalizedValue
                        } else draftValue.trim()
                        onSaveRecord(draftType, draftLabel.trim(), finalVal, draftNote.trim())
                        draftLabel = ""
                        draftValue = ""
                        draftNote = ""
                        showAddSheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("archive_save_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
                ) {
                    Text("ذخیره روی گوشی")
                }
                Spacer(modifier = Modifier.height(22.dp))
            }
        }
    }

    val filtered = remember(records, filterType) {
        if (filterType == "all") records else records.filter { it.recordType == filterType }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = ArsamBlue,
                contentColor = Color.White,
                modifier = Modifier.testTag("archive_fab_add"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "افزودن کد")
            }
        },
        containerColor = Color.Transparent,
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(extra.bgBrush)
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            ArsamTopBar(
                title = "آرشیو کدها و شبا",
                subtitle = "کد پستی، شبا (با بررسی صحت)، پلاک و کدهای رهگیری",
                onBack = onBack,
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = filterType == "all",
                        onClick = { filterType = "all" },
                        label = { Text("همه") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArsamBlue,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
                items(recordTypeSpecs) { (key, label) ->
                    FilterChip(
                        selected = filterType == key,
                        onClick = { filterType = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArsamBlue,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ArsamBlue, modifier = Modifier.size(52.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("موردی ذخیره نشده است", style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                Text(
                                    "شماره شبا، کد پستی منزل، پلاک خودرو یا کد رهگیری ثنا را یک‌بار ذخیره کنید و همیشه آماده کپی داشته باشید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { rec ->
                        val (icon, color) = when (rec.recordType) {
                            "sheba" -> Icons.Rounded.AccountBalance to ArsamMint
                            "postal_code" -> Icons.Rounded.LocationOn to ArsamBlue
                            "plate" -> Icons.Rounded.DirectionsCar to ArsamAmber
                            "tracking_code" -> Icons.Rounded.QrCode2 to ArsamPurple
                            "bill_id" -> Icons.Rounded.Receipt to Color(0xFF0EA5E9)
                            else -> Icons.Rounded.Bookmark to Color(0xFF64748B)
                        }
                        val displayVal = if (rec.recordType == "sheba") IranValidators.formatShebaDisplay(rec.valueText) else rec.valueText

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(color.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.labelFa, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = extra.textPrimary)
                                    Text(displayVal, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = color)
                                    if (rec.note.isNotBlank()) {
                                        Text(rec.note, style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText(rec.labelFa, rec.valueText))
                                        onCopyNotice("«${rec.labelFa}» کپی شد.")
                                    },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی", tint = ArsamBlue)
                                }
                                IconButton(
                                    onClick = { onDeleteRecord(rec.id) },
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = ArsamRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
