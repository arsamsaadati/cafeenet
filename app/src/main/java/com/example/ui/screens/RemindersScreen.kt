package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.core.ReminderNotificationHelper
import com.example.data.local.ReminderEntity
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import java.util.concurrent.TimeUnit

private data class ReminderTemplate(
    val title: String,
    val categoryKey: String,
    val defaultDays: Int,
    val dueLabel: String,
)

private val reminderTemplates = listOf(
    ReminderTemplate("تمدید بیمه شخص ثالث خودرو", "insurance", 30, "۳۰ روز آینده"),
    ReminderTemplate("گرفتن نوبت معاینه فنی", "car", 14, "۱۴ روز آینده"),
    ReminderTemplate("پرداخت قسط ماهانه / وام", "finance", 7, "۷ روز آینده"),
    ReminderTemplate("مهلت ثبت‌نام کنکور / دانشگاه", "edu", 10, "۱۰ روز آینده"),
    ReminderTemplate("تمدید گذرنامه یا کارت ملی", "general", 45, "۴۵ روز آینده"),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    reminders: List<ReminderEntity>,
    onAddReminder: (title: String, categoryKey: String, dueDateFa: String, daysFromNow: Int, note: String) -> Unit,
    onToggleDone: (Long, Boolean) -> Unit,
    onDeleteReminder: (Long) -> Unit,
    onNotify: (String) -> Unit = {},
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    var showAddSheet by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var draftCategory by remember { mutableStateOf("insurance") }
    var draftDays by remember { mutableIntStateOf(7) }
    var draftNote by remember { mutableStateOf("") }
    var notifGranted by remember {
        mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notifGranted = granted
        if (granted) {
            onNotify("مجوز اعلان فعال شد؛ آلارم‌های محلی سر موعد ارسال می‌شوند.")
        } else {
            onNotify("مجوز اعلان داده نشد؛ یادآورها داخل برنامه نمایش داده می‌شوند.")
        }
    }

    val testAlertPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notifGranted = granted
        if (granted) {
            ReminderNotificationHelper.showNotificationNow(
                context = context,
                notificationId = 9001,
                title = "تست اعلان کافی نت آرسام",
                body = "آلارم‌های محلی روی گوشی شما فعال و آماده یادآوری سررسیدها هستند.",
            )
        } else {
            onNotify("برای ارسال اعلان آزمایشی، لطفاً مجوز نوتیفیکیشن را تأیید کنید.")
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "ثبت یادآور هوشمند جدید",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                )
                OutlinedTextField(
                    value = draftTitle,
                    onValueChange = { draftTitle = it },
                    label = { Text("عنوان یادآور") },
                    placeholder = { Text("مثلاً تمدید بیمه پراید") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_title_input"),
                    shape = RoundedCornerShape(14.dp),
                )

                Text("دسته‌بندی", style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "insurance" to "بیمه",
                        "car" to "خودرو",
                        "finance" to "مالی/قسط",
                        "edu" to "تحصیلی",
                        "general" to "سایر",
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = draftCategory == key,
                            onClick = { draftCategory = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArsamBlue,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }

                Text("زمان یادآوری", style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "فردا", 3 to "۳ روز دیگر", 7 to "۱ هفته دیگر", 14 to "۲ هفته دیگر", 30 to "۱ ماه دیگر", 90 to "۳ ماه دیگر")
                        .forEach { (days, label) ->
                            FilterChip(
                                selected = draftDays == days,
                                onClick = { draftDays = days },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArsamMint,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                }

                OutlinedTextField(
                    value = draftNote,
                    onValueChange = { draftNote = it },
                    label = { Text("توضیح یا نکته (اختیاری)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )

                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        val dueLabel = "${PersianUtils.toPersianDigits(draftDays.toString())} روز آینده"
                        onAddReminder(draftTitle.trim(), draftCategory, dueLabel, draftDays, draftNote.trim())
                        draftTitle = ""
                        draftNote = ""
                        draftDays = 7
                        showAddSheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reminder_save_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
                ) {
                    Text("ذخیره یادآور")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = ArsamBlue,
                contentColor = Color.White,
                modifier = Modifier.testTag("reminder_fab_add"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "افزودن یادآور")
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
                title = "تقویم یادآور هوشمند",
                subtitle = "${PersianUtils.toPersianDigits(reminders.count { !it.isDone }.toString())} یادآور فعال",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ArsamMint.copy(alpha = if (extra.isDark) 0.16f else 0.1f),
                        border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.4f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = ArsamMint,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (notifGranted) {
                                        "آلارم محلی فعال است؛ حتی اگر برنامه بسته باشد سر موعد به شما اعلان می‌دهد."
                                    } else {
                                        "برای دریافت اعلان سررسیدها حتی در زمان بسته بودن برنامه، مجوز اعلان را فعال کنید."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = extra.textPrimary,
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !ReminderNotificationHelper.hasNotificationPermission(context)) {
                                        testAlertPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val ok = ReminderNotificationHelper.showNotificationNow(
                                            context = context,
                                            notificationId = 9001,
                                            title = "تست اعلان کافی نت آرسام",
                                            body = "آلارم‌های محلی روی گوشی شما فعال و آماده یادآوری سررسیدها هستند.",
                                        )
                                        if (ok) onNotify("اعلان آزمایشی ارسال شد.")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reminder_test_notification"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.5f)),
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = ArsamMint, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تست اعلان محلی", color = ArsamMint)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "الگوهای آماده (با یک لمس اضافه کنید)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = extra.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(reminderTemplates) { tpl ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = extra.glassCard,
                                border = BorderStroke(1.dp, ArsamBlue.copy(alpha = 0.35f)),
                                onClick = {
                                    draftTitle = tpl.title
                                    draftCategory = tpl.categoryKey
                                    draftDays = tpl.defaultDays
                                    showAddSheet = true
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = ArsamBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tpl.title,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = extra.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }

                if (reminders.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = ArsamMint, modifier = Modifier.size(52.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("یادآوری ثبت نشده است", style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                Text(
                                    "موعد تمدید بیمه، معاینه فنی، اقساط یا ثبت‌نام‌ها را اینجا ثبت کنید تا فراموش نشوند.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                )
                            }
                        }
                    }
                } else {
                    items(reminders, key = { it.id }) { item ->
                        val (icon, color) = when (item.categoryKey) {
                            "insurance" -> Icons.Rounded.HealthAndSafety to ArsamMint
                            "car" -> Icons.Rounded.DirectionsCar to ArsamAmber
                            "finance" -> Icons.Rounded.Payments to ArsamPurple
                            "edu" -> Icons.Rounded.School to ArsamBlue
                            else -> Icons.Rounded.CalendarMonth to Color(0xFF64748B)
                        }
                        val daysLeft = TimeUnit.MILLISECONDS.toDays(item.dueEpochMs - System.currentTimeMillis()).toInt()
                        val countdownLabel = when {
                            item.isDone -> "انجام شد"
                            daysLeft < 0 -> "سررسید گذشته"
                            daysLeft == 0 -> "امروز!"
                            else -> "${PersianUtils.toPersianDigits(daysLeft.toString())} روز مانده"
                        }

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = item.isDone,
                                    onCheckedChange = { onToggleDone(item.id, it) },
                                    colors = CheckboxDefaults.colors(checkedColor = ArsamMint),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(color.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(21.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                        color = if (item.isDone) extra.textSecondary else extra.textPrimary,
                                    )
                                    if (item.note.isNotBlank()) {
                                        Text(
                                            text = item.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.textSecondary,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = (if (item.isDone) ArsamMint else if (daysLeft <= 2) ArsamRose else color).copy(alpha = 0.15f),
                                    ) {
                                        Text(
                                            text = countdownLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (item.isDone) ArsamMint else if (daysLeft <= 2) ArsamRose else color,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteReminder(item.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("reminder_delete_${item.id}"),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف یادآور", tint = ArsamRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
