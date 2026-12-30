package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Face3
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.data.local.UserEntity
import com.example.data.model.ThemeMode
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.IndependentBureauChip
import com.example.ui.components.ProvinceCityPicker
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    user: UserEntity?,
    guestGender: String,
    themeMode: ThemeMode,
    notificationsEnabled: Boolean,
    vaultLockEnabled: Boolean = false,
    easyModeEnabled: Boolean = false,
    ordersCount: Int,
    vaultCount: Int = 0,
    activeRemindersCount: Int = 0,
    familyCount: Int = 0,
    savedRecordsCount: Int = 0,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    onVaultLockChange: (Boolean) -> Unit = {},
    onEasyModeChange: (Boolean) -> Unit = {},
    onGuestGenderChange: (String) -> Unit,
    onUpdateProfile: (String, String, String, String, String, String, String, (Boolean, String) -> Unit) -> Unit,
    onOpenOrders: () -> Unit,
    onOpenSmartGuide: () -> Unit,
    onOpenVault: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenReminders: () -> Unit = {},
    onOpenFamily: () -> Unit = {},
    onOpenPackages: () -> Unit = {},
    onOpenSavedRecords: () -> Unit = {},
    onOpenPdfBuilder: () -> Unit = {},
    onOpenReceiptsStats: () -> Unit = {},
    onLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current

    var showEditSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("درباره کافی نت آرسام") },
            text = {
                Text(
                    "کافی نت آرسام یک دفتر خدمات اینترنتی مستقل و غیردولتی است که با هدف ساده‌سازی و تسریع خدمات مشاوره‌ای، تنظیم فرم‌ها، پیگیری مدارک و سفارش‌های غیرحضوری طراحی شده است.\n\nاین اپلیکیشن هیچ‌گونه وابستگی رسمی به نهادها یا سازمان‌های دولتی ندارد.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("متوجه شدم") }
            },
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("امنیت و حریم خصوصی") },
            text = {
                Text(
                    "• تصاویر مدارک شناسایی داخل کیف مدارک فقط روی حافظه خصوصی و آفلاین همین گوشی نگهداری می‌شوند، از بکاپ خودکار خارج‌اند و هرگز روی سرور آپلود نمی‌شوند.\n• می‌توانید با فعال‌سازی قفل اثر انگشت / رمز گوشی، ورود به کیف مدارک و کیف پول را قفل کنید.\n• اپلیکیشن هیچ دسترسی به پیامک‌ها، تماس‌ها یا حافظه کامل گوشی شما ندارد.\n• لطفاً هرگز رمز دوم بانکی یا اطلاعات محرمانه کارت را برای کسی ارسال نکنید.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("تأیید") }
            },
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("خروج از حساب") },
            text = { Text("آیا مطمئن هستید که می‌خواهید از حساب کاربری خارج شوید؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    },
                ) {
                    Text("خروج", color = ArsamRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("انصراف") }
            },
        )
    }

    if (showEditSheet && user != null) {
        var fName by remember(user) { mutableStateOf(user.firstName) }
        var lName by remember(user) { mutableStateOf(user.lastName) }
        var nCode by remember(user) { mutableStateOf(user.nationalCode) }
        var province by remember(user) { mutableStateOf(user.province) }
        var city by remember(user) { mutableStateOf(user.city) }
        var gender by remember(user) { mutableStateOf(user.gender) }
        var email by remember(user) { mutableStateOf(user.email) }
        var feedback by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "ویرایش مشخصات کاربری",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "جنسیت",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.textSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GenderOptionCard(
                        label = "آقا",
                        selected = gender != "female",
                        accent = ArsamBlue,
                        icon = Icons.Rounded.Face,
                        onClick = { gender = "male" },
                        modifier = Modifier.weight(1f),
                    )
                    GenderOptionCard(
                        label = "خانم",
                        selected = gender == "female",
                        accent = Color(0xFFE04892),
                        icon = Icons.Rounded.Face3,
                        onClick = { gender = "female" },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = fName,
                    onValueChange = { fName = it },
                    label = { Text("نام") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = lName,
                    onValueChange = { lName = it },
                    label = { Text("نام خانوادگی") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = nCode,
                    onValueChange = { nCode = PersianUtils.toEnglishDigits(it).filter { c -> c.isDigit() }.take(10) },
                    label = { Text("کد ملی") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                ProvinceCityPicker(
                    selectedProvince = province,
                    selectedCity = city,
                    onProvinceSelected = { p, defaultCity ->
                        province = p
                        city = defaultCity
                    },
                    onCitySelected = { c -> city = c },
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("ایمیل (اختیاری)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                if (!feedback.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = feedback!!, color = ArsamRose, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        onUpdateProfile(fName, lName, nCode, province, city, gender, email) { ok, msg ->
                            if (ok) showEditSheet = false else feedback = msg
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
                ) {
                    Text("ذخیره تغییرات")
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        ArsamTopBar(title = "حساب من", subtitle = "تنظیمات و مشخصات کاربری")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Profile Card (Zero admin/server plumbing!)
            item {
                val activeFemale = user?.isFemale ?: (guestGender == "female")
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(
                                        (if (activeFemale) Color(0xFFE04892) else ArsamBlue).copy(alpha = 0.16f)
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (user != null) {
                                    Text(
                                        text = user.firstName.take(1),
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (activeFemale) Color(0xFFE04892) else ArsamBlue,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = if (activeFemale) Color(0xFFE04892) else ArsamBlue,
                                        modifier = Modifier.size(32.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user?.fullName ?: "کاربر مهمان",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = extra.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (user != null) {
                                        "${PersianUtils.toPersianDigits(user.phone)} • ${user.province}، ${user.city}"
                                    } else {
                                        "برای ثبت سفارش و پیگیری وارد شوید"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                )
                            }
                            if (user != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = ArsamBlue.copy(alpha = 0.12f),
                                    onClick = { showEditSheet = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("account_edit_profile_button"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "ویرایش پروفایل",
                                            tint = ArsamBlue,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }

                        if (user == null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "انتخاب شخصیت صفحه اصلی:",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GenderOptionCard(
                                    label = "آقا",
                                    selected = guestGender != "female",
                                    accent = ArsamBlue,
                                    icon = Icons.Rounded.Face,
                                    onClick = { onGuestGenderChange("male") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("guest_gender_male"),
                                )
                                GenderOptionCard(
                                    label = "خانم",
                                    selected = guestGender == "female",
                                    accent = Color(0xFFE04892),
                                    icon = Icons.Rounded.Face3,
                                    onClick = { onGuestGenderChange("female") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("guest_gender_female"),
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onLoginClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("account_login_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ورود یا ثبت‌نام با شماره موبایل")
                            }
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = extra.tileBlueTint,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = PersianUtils.toPersianDigits(ordersCount.toString()),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = ArsamBlue,
                                        )
                                        Text("تعداد سفارش‌ها", style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = extra.tileGreenTint,
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = if (user.isFemale) "خانم" else "آقا",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = ArsamMint,
                                        )
                                        Text("شخصیت فعال", style = MaterialTheme.typography.labelSmall, color = extra.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Theme Mode Switcher
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "پوسته نمایش اپلیکیشن",
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "بین حالت روشن و تاریک جابه‌جا شوید",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeMode.entries.size),
                                    icon = {
                                        Icon(
                                            imageVector = when (mode) {
                                                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                                ThemeMode.DARK -> Icons.Rounded.DarkMode
                                                ThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    modifier = Modifier.testTag("theme_mode_${mode.key}"),
                                ) {
                                    Text(mode.labelFa, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Menu Links
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        AccountMenuRow(
                            icon = Icons.Rounded.FolderShared,
                            iconColor = ArsamMint,
                            title = "کیف مدارک شخصی",
                            subtitle = if (user != null) {
                                "${PersianUtils.toPersianDigits(vaultCount.toString())} مدرک آماده استفاده سریع"
                            } else "ذخیره یک‌بار مدارک پرتکرار",
                            onClick = onOpenVault,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            iconColor = ArsamBlue,
                            title = "کیف پول و کد معرفی",
                            subtitle = if (user != null) {
                                "موجودی: ${PersianUtils.formatToman(user.walletBalanceToman)}"
                            } else "پرداخت مرحله‌ای و هدیه معرفی دوستان",
                            onClick = onOpenWallet,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.EventAvailable,
                            iconColor = ArsamPurple,
                            title = "تقویم یادآور هوشمند",
                            subtitle = if (user != null) {
                                "${PersianUtils.toPersianDigits(activeRemindersCount.toString())} یادآور فعال (بیمه، اقساط، معاینه فنی)"
                            } else "یادآوری موعد تمدید مدارک",
                            onClick = onOpenReminders,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.FamilyRestroom,
                            iconColor = ArsamPurple,
                            title = "پروفایل‌های خانوادگی",
                            subtitle = if (user != null) {
                                "${PersianUtils.toPersianDigits(familyCount.toString())} عضو ثبت‌شده برای تکمیل خودکار"
                            } else "ثبت سفارش سریع برای پدر، مادر و فرزندان",
                            onClick = onOpenFamily,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.Inventory2,
                            iconColor = Color(0xFF0EA5E9),
                            title = "بسته‌های خدماتی اقتصادی",
                            subtitle = "تخفیف ویژه برای پکیج‌های خودرو، کنکور و استخدام",
                            onClick = onOpenPackages,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.Bookmark,
                            iconColor = Color(0xFF14B8A6),
                            title = "آرشیو کدها و شبا (اعتبارسنجی زنده)",
                            subtitle = if (user != null) {
                                "${PersianUtils.toPersianDigits(savedRecordsCount.toString())} مورد ذخیره‌شده (شبا، کد پستی، پلاک...)"
                            } else "بررسی صحت شماره شبا و ذخیره کدهای پرتکرار",
                            onClick = onOpenSavedRecords,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.PictureAsPdf,
                            iconColor = ArsamRose,
                            title = "تبدیل عکس به PDF چندصفحه‌ای",
                            subtitle = "ساخت فایل کم‌حجم با فیلتر سیاه‌وسفید و واترمارک",
                            onClick = onOpenPdfBuilder,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.BarChart,
                            iconColor = Color(0xFF6366F1),
                            title = "گالری فیش و گزارش مالی",
                            subtitle = "مبلغ کل، تخفیف‌ها و زمان صرفه‌جویی‌شده",
                            onClick = onOpenReceiptsStats,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.ReceiptLong,
                            iconColor = ArsamMint,
                            title = "سفارش‌ها و پیگیری",
                            subtitle = "مشاهده تایم‌لاین زنده و گفتگو با کارشناس",
                            onClick = onOpenOrders,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.AutoAwesome,
                            iconColor = ArsamPurple,
                            title = "راهنمای هوشمند",
                            subtitle = "پرسش‌وپاسخ و انتخاب بهترین خدمت",
                            onClick = onOpenSmartGuide,
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ArsamMint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = ArsamMint, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("قفل اثر انگشت / رمز گوشی", style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                                Text("قفل کردن ورود به کیف مدارک و کیف پول", style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                            }
                            Switch(
                                checked = vaultLockEnabled,
                                onCheckedChange = onVaultLockChange,
                                modifier = Modifier.testTag("account_vault_lock_switch"),
                            )
                        }
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ArsamPurple.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = ArsamPurple, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("حالت آسان (سالمندان و کم‌تجربه‌ها)", style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                                Text("نوشته‌های درشت‌تر و برجسته‌سازی راهنمای صوتی", style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                            }
                            Switch(
                                checked = easyModeEnabled,
                                onCheckedChange = onEasyModeChange,
                                modifier = Modifier.testTag("account_easy_mode_switch"),
                            )
                        }
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ArsamBlue.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = ArsamBlue, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("اعلان‌های وضعیت سفارش", style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
                                Text("دریافت پیام تغییر وضعیت سفارش‌ها", style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                            }
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = onNotificationsEnabledChange,
                            )
                        }
                    }
                }
            }

            // Support & Legal Transparency
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        AccountMenuRow(
                            icon = Icons.Rounded.Call,
                            iconColor = ArsamMint,
                            title = "تماس با پشتیبانی آرسام",
                            subtitle = "۰۲۱-۸۸۰۰۱۲۳۴ (پاسخ‌گویی همه‌روزه)",
                            onClick = {
                                val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:02188001234"))
                                runCatching { context.startActivity(dial) }
                            },
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.Security,
                            iconColor = ArsamBlue,
                            title = "امنیت و حریم خصوصی",
                            subtitle = "شفافیت دسترسی‌ها و حفاظت از اطلاعات",
                            onClick = { showPrivacyDialog = true },
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.6f))
                        AccountMenuRow(
                            icon = Icons.Rounded.Info,
                            iconColor = Color(0xFF607496),
                            title = "درباره کافی نت آرسام",
                            subtitle = "نسخه ۳.۰ — دفتر خدمات اینترنتی مستقل",
                            onClick = { showAboutDialog = true },
                        )
                    }
                }
            }

            if (user != null) {
                item {
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        border = BorderStroke(1.dp, ArsamRose.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArsamRose),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("account_logout_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("خروج از حساب کاربری")
                    }
                }
            }

            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    IndependentBureauChip()
                }
            }
        }
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = extra.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null,
            tint = extra.textSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}
