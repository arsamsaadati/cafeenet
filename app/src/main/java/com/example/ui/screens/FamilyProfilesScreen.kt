package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.data.local.FamilyMemberEntity
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FamilyProfilesScreen(
    members: List<FamilyMemberEntity>,
    onSaveMember: (fullName: String, relationFa: String, nationalCode: String, phone: String, birthDateFa: String) -> Unit,
    onDeleteMember: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    var showAddSheet by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("پدر") }
    var nationalCode by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }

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
                    text = "افزودن عضو خانواده",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("نام و نام خانوادگی *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("family_name_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                Text("نسبت", style = MaterialTheme.typography.labelLarge, color = extra.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("پدر", "مادر", "همسر", "فرزند", "خواهر/برادر", "سایر").forEach { rel ->
                        FilterChip(
                            selected = relation == rel,
                            onClick = { relation = rel },
                            label = { Text(rel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArsamBlue,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = nationalCode,
                    onValueChange = { nationalCode = PersianUtils.toEnglishDigits(it).filter { c -> c.isDigit() }.take(10) },
                    label = { Text("کد ملی ۱۰ رقمی *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("family_national_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = PersianUtils.toEnglishDigits(it).filter { c -> c.isDigit() }.take(11) },
                    label = { Text("شماره موبایل (اختیاری)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { birthDate = it.take(16) },
                    label = { Text("تاریخ تولد (اختیاری، مثلاً ۱۳۶۰/۰۴/۱۲)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        onSaveMember(fullName, relation, nationalCode, phone, birthDate)
                        fullName = ""
                        nationalCode = ""
                        phone = ""
                        birthDate = ""
                        showAddSheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("family_save_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArsamMint),
                ) {
                    Text("ذخیره پروفایل", color = Color.White)
                }
                Spacer(modifier = Modifier.height(22.dp))
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = ArsamBlue,
                contentColor = Color.White,
                modifier = Modifier.testTag("family_fab_add"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "افزودن عضو خانواده")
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
                title = "پروفایل‌های خانوادگی",
                subtitle = "ثبت سریع سفارش برای پدر، مادر، همسر و فرزندان",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ArsamPurple.copy(alpha = if (extra.isDark) 0.16f else 0.1f),
                        border = BorderStroke(1.dp, ArsamPurple.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = ArsamPurple, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "اطلاعات اعضای خانواده فقط روی گوشی شما نگهداری می‌شود و موقع ثبت سفارش با یک لمس فرم را پر می‌کند.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = extra.textPrimary,
                            )
                        }
                    }
                }

                if (members.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = ArsamBlue, modifier = Modifier.size(56.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("هنوز عضوی اضافه نکرده‌اید", style = MaterialTheme.typography.titleMedium, color = extra.textPrimary)
                                Text(
                                    "اگر برای والدین یا فرزندان هم کارهای کافی نت انجام می‌دهید، مشخصاتشان را اینجا ثبت کنید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(members, key = { it.id }) { m ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(ArsamBlue.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = m.fullName.take(1),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = ArsamBlue,
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = m.fullName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = extra.textPrimary,
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = ArsamPurple.copy(alpha = 0.15f),
                                        ) {
                                            Text(
                                                text = m.relationFa,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ArsamPurple,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "کد ملی: ${PersianUtils.toPersianDigits(m.nationalCode)}" +
                                            if (m.phone.isNotBlank()) " • ${PersianUtils.toPersianDigits(m.phone)}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.textSecondary,
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteMember(m.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("family_delete_${m.id}"),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف عضو", tint = ArsamRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
