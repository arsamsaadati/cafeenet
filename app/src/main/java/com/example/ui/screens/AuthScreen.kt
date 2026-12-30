package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Face3
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.PersianUtils
import com.example.data.model.AuthState
import com.example.data.model.AuthStep
import com.example.ui.components.GlassCard
import com.example.ui.components.IndependentBureauChip
import com.example.ui.components.ProvinceCityPicker
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamBlueLight
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme

@Composable
fun AuthScreen(
    authState: AuthState,
    previewGender: String = "male",
    onPhoneChange: (String) -> Unit,
    onSubmitPhone: () -> Unit,
    onOtpChange: (String) -> Unit,
    onVerifyOtp: () -> Unit,
    onResendOtp: () -> Unit,
    onBackToPhone: () -> Unit,
    onCompleteRegistration: (
        firstName: String,
        lastName: String,
        nationalCode: String,
        province: String,
        city: String,
        gender: String,
        email: String,
    ) -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    val extra = ArsamTheme.colors
    var selectedGender by rememberSaveable { mutableStateOf(previewGender) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(1.dp, extra.cardBorder, RoundedCornerShape(28.dp)),
                ) {
                    val isFemale = selectedGender == "female"
                    val heroRes = when {
                        isFemale && extra.isDark -> R.drawable.img_hero_female_dark
                        isFemale -> R.drawable.img_hero_female_light
                        extra.isDark -> R.drawable.img_hero_dark
                        else -> R.drawable.img_hero_light
                    }
                    val previewPainter = if (LocalInspectionMode.current) painterResource(heroRes) else null
                    AnimatedContent(
                        targetState = heroRes,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "auth_hero_gender",
                    ) { res ->
                        AsyncImage(
                            model = res,
                            contentDescription = "خوش‌آمدگویی به کافی نت آرسام",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color.Transparent,
                                    0.45f to (if (extra.isDark) Color(0x9908142C) else Color(0xBBF4F8FF)),
                                    1f to (if (extra.isDark) Color(0xE008142C) else Color(0xEBF4F8FF)),
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.62f)
                            .padding(start = 18.dp, top = 12.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Text(
                            text = "کافی نت آرسام",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = extra.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ساده، سریع و مطمئن\nبرای همه کارهای اینترنتی شما",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                IndependentBureauChip()
                Spacer(modifier = Modifier.height(16.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        AnimatedContent(
                            targetState = authState.step,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "auth_step",
                        ) { step ->
                            when (step) {
                                AuthStep.PHONE_INPUT -> PhoneInputStep(
                                    state = authState,
                                    onPhoneChange = onPhoneChange,
                                    onSubmit = onSubmitPhone,
                                )
                                AuthStep.OTP_VERIFY -> OtpVerifyStep(
                                    state = authState,
                                    onOtpChange = onOtpChange,
                                    onVerify = onVerifyOtp,
                                    onResend = onResendOtp,
                                    onBack = onBackToPhone,
                                )
                                AuthStep.REGISTER_PROFILE -> RegistrationProfileStep(
                                    state = authState,
                                    selectedGender = selectedGender,
                                    onGenderChange = { selectedGender = it },
                                    onComplete = onCompleteRegistration,
                                    onBack = onBackToPhone,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onContinueAsGuest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("auth_guest_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, extra.cardBorder),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "مشاهده فهرست خدمات بدون ورود",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "در این نسخه آزمایشی، کد تأیید موقت «۱۲۳۴۵۶» فعال است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PhoneInputStep(
    state: AuthState,
    onPhoneChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val extra = ArsamTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(ArsamBlue.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = null,
                    tint = ArsamBlue,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "ورود یا ثبت‌نام",
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.textPrimary,
                )
                Text(
                    text = "فقط شماره موبایل خود را وارد کنید",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "سیستم به‌صورت هوشمند تشخیص می‌دهد که قبلاً ثبت‌نام کرده‌اید یا کاربر جدید هستید.",
            style = MaterialTheme.typography.bodyMedium,
            color = extra.textSecondary,
        )
        Spacer(modifier = Modifier.height(18.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = state.phoneInput,
                onValueChange = onPhoneChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_phone_input"),
                label = {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text("شماره موبایل (مثال: 09123456789)")
                    }
                },
                placeholder = { Text("09123456789") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = ArsamBlue,
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArsamBlue,
                    unfocusedBorderColor = extra.cardBorder,
                ),
            )
        }

        if (!state.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            AuthMessageBanner(text = state.errorMessage, isError = true)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onSubmit,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("auth_send_otp_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                )
            } else {
                Icon(imageVector = Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("دریافت کد تأیید پیامکی", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun OtpVerifyStep(
    state: AuthState,
    onOtpChange: (String) -> Unit,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("otp_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "ویرایش شماره موبایل",
                    tint = extra.textPrimary,
                )
            }
            Column {
                Text(
                    text = if (state.isExistingUser) "ورود به حساب کاربری" else "تأیید شماره و ثبت‌نام",
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.textPrimary,
                )
                Text(
                    text = "کد ارسال‌شده به ${PersianUtils.toPersianDigits(state.normalizedPhone)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (state.isExistingUser) ArsamMint.copy(alpha = 0.14f) else ArsamBlue.copy(alpha = 0.14f),
        ) {
            Text(
                text = if (state.isExistingUser) {
                    "حساب کاربری با این شماره شناسایی شد — پس از تأیید وارد می‌شوید."
                } else {
                    "این شماره جدید است — پس از تأیید کد، فرم تکمیل مشخصات نمایش داده می‌شود."
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (state.isExistingUser) ArsamMint else ArsamBlueLight,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }

        if (!state.statusMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            AuthMessageBanner(text = state.statusMessage, isError = false)
        }

        Spacer(modifier = Modifier.height(16.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = state.otpInput,
                onValueChange = onOtpChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_otp_input"),
                label = {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text("کد تأیید پیامک‌شده (۱۲۳۴۵۶)")
                    }
                },
                placeholder = { Text("123456") },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    textAlign = TextAlign.Center,
                    color = extra.textPrimary,
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onVerify() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArsamBlue,
                    unfocusedBorderColor = extra.cardBorder,
                ),
            )
        }

        if (!state.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            AuthMessageBanner(text = state.errorMessage, isError = true)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (state.resendSecondsLeft > 0) {
                Text(
                    text = "ارسال مجدد تا ${PersianUtils.formatCountdown(state.resendSecondsLeft)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            } else {
                TextButton(
                    onClick = onResend,
                    enabled = !state.isLoading,
                    modifier = Modifier.testTag("auth_resend_otp_button"),
                ) {
                    Text("ارسال مجدد کد تأیید")
                }
            }
            TextButton(onClick = onBack) {
                Text("تغییر شماره")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onVerify,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("auth_verify_otp_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ArsamMint),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isExistingUser) "تأیید و ورود" else "تأیید و ادامه ثبت‌نام",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun RegistrationProfileStep(
    state: AuthState,
    selectedGender: String,
    onGenderChange: (String) -> Unit,
    onComplete: (String, String, String, String, String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var nationalCode by rememberSaveable { mutableStateOf("") }
    var province by rememberSaveable { mutableStateOf("تهران") }
    var city by rememberSaveable { mutableStateOf("تهران") }
    var email by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Prominent accuracy notice at the top of Registration
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (extra.isDark) Color(0xFF3E2B0C) else Color(0xFFFFF6E5),
            border = BorderStroke(1.5.dp, ArsamAmber.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_accuracy_notice"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ArsamAmber.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (extra.isDark) ArsamAmber else Color(0xFFB36B00),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "لطفاً مشخصات واقعی و درست وارد کنید؛ خدمات بر اساس این مشخصات انجام خواهد شد.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (extra.isDark) Color(0xFFFFE5B4) else Color(0xFF6B3E00),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ArsamMint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = ArsamMint)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "تکمیل مشخصات ثبت‌نام",
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.textPrimary,
                )
                Text(
                    text = "شماره تأییدشده: ${PersianUtils.toPersianDigits(state.normalizedPhone)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "جنسیت *",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = extra.textPrimary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GenderOptionCard(
                label = "آقا",
                selected = selectedGender == "male",
                accent = ArsamBlue,
                icon = Icons.Rounded.Face,
                onClick = { onGenderChange("male") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("reg_gender_male"),
            )
            GenderOptionCard(
                label = "خانم",
                selected = selectedGender == "female",
                accent = Color(0xFFE04892),
                icon = Icons.Rounded.Face3,
                onClick = { onGenderChange("female") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("reg_gender_female"),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = firstName,
            onValueChange = { firstName = it },
            label = { Text("نام *") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = ArsamBlue) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_first_name_input"),
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = lastName,
            onValueChange = { lastName = it },
            label = { Text("نام خانوادگی *") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = ArsamBlue) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_last_name_input"),
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = nationalCode,
                onValueChange = { nationalCode = PersianUtils.toEnglishDigits(it).filter { c -> c.isDigit() }.take(10) },
                label = {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text("کد ملی ۱۰ رقمی *")
                    }
                },
                leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = ArsamBlue) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_national_code_input"),
                shape = RoundedCornerShape(14.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Sleek Separated Searchable Province + City Picker
        ProvinceCityPicker(
            selectedProvince = province,
            selectedCity = city,
            onProvinceSelected = { newProv, defaultCity ->
                province = newProv
                city = defaultCity
            },
            onCitySelected = { newCity -> city = newCity },
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("ایمیل (اختیاری)") },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = ArsamBlue) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_email_input"),
            shape = RoundedCornerShape(14.dp),
        )

        if (!state.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            AuthMessageBanner(text = state.errorMessage, isError = true)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { onComplete(firstName, lastName, nationalCode, province, city, selectedGender, email) },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("reg_submit_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ArsamBlue),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.5.dp)
            } else {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("تکمیل ثبت‌نام و ورود", style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("شروع مجدد با شماره دیگر")
        }
    }
}

@Composable
fun GenderOptionCard(
    label: String,
    selected: Boolean,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = if (extra.isDark) 0.25f else 0.14f) else extra.glassCard,
        label = "gender_bg",
    )
    val border by animateColorAsState(
        targetValue = if (selected) accent else extra.cardBorder,
        label = "gender_border",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "gender_scale",
    )
    Surface(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else extra.textSecondary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (selected) accent else extra.textPrimary,
            )
        }
    }
}

@Composable
private fun AuthMessageBanner(text: String, isError: Boolean) {
    val color = if (isError) ArsamRose else ArsamMint
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = ArsamTheme.colors.textPrimary,
            )
        }
    }
}
