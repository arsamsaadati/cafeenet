package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.PersianTtsHelper
import com.example.core.PersianUtils
import com.example.core.PromoCodes
import com.example.core.PromoEvaluation
import com.example.core.RecordedVoiceClip
import com.example.data.local.DocumentVaultEntity
import com.example.data.local.FamilyMemberEntity
import com.example.data.model.DynamicCategory
import com.example.data.model.DynamicService
import com.example.data.model.ServiceFormField
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.ImageEnhanceSheet
import com.example.ui.components.IndependentBureauChip
import com.example.ui.components.RemoteBadge
import com.example.ui.components.VaultPickerSheet
import com.example.ui.components.VoiceRecorderBar
import com.example.ui.components.iconForKey
import com.example.ui.theme.ArsamAmber
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import org.json.JSONObject

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceDetailScreen(
    service: DynamicService,
    category: DynamicCategory?,
    isLoggedIn: Boolean,
    vaultDocuments: List<DocumentVaultEntity> = emptyList(),
    familyMembers: List<FamilyMemberEntity> = emptyList(),
    easyModeEnabled: Boolean = false,
    initialPromoCode: String? = null,
    walletBalanceToman: Long = 0L,
    prefillFieldsJson: String? = null,
    onBack: () -> Unit,
    onSubmitOrder: (
        fieldValues: Map<String, String>,
        notes: String,
        attachmentUri: String?,
        promoCode: String?,
        discountToman: Long,
        paymentMode: String,
        voiceNotePath: String?,
        voiceDurationSec: Int,
        isExpress: Boolean,
        expressFeeToman: Long,
        deliverySlotFa: String,
        forFamilyMemberName: String,
    ) -> Unit,
) {
    val extra = ArsamTheme.colors
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(0) } // 0: Intro, 1: Fields & Docs, 2: Review
    val fieldValues = remember(service.id) { mutableStateMapOf<String, String>() }
    var extraNotes by remember(service.id) { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var activeImageFieldKey by remember { mutableStateOf<String?>(null) }
    var vaultPickerFieldKey by remember { mutableStateOf<String?>(null) }
    var enhanceTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var recordedVoice by remember(service.id) { mutableStateOf<RecordedVoiceClip?>(null) }
    var promoInput by remember(service.id) { mutableStateOf("") }
    var appliedPromo by remember(service.id) { mutableStateOf<PromoEvaluation?>(null) }
    var paymentMode by remember(service.id) { mutableStateOf("pay_later") }
    var isExpress by remember(service.id) { mutableStateOf(false) }
    var deliverySlotFa by remember(service.id) { mutableStateOf("اولین فرصت") }
    var selectedFamilyMemberName by remember(service.id) { mutableStateOf("") }

    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    val ttsHelper = remember(context) {
        PersianTtsHelper(context) { ready -> ttsReady = ready }
    }
    DisposableEffect(ttsHelper) {
        onDispose { ttsHelper.release() }
    }

    // Apply reorder prefill values once when arriving from "سفارش دوباره"
    LaunchedEffect(prefillFieldsJson) {
        if (!prefillFieldsJson.isNullOrBlank()) {
            runCatching {
                val obj = JSONObject(prefillFieldsJson)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optString(k, "")
                    if (v.isNotBlank()) fieldValues[k] = v
                }
                currentStep = 1
            }
        }
    }

    // Apply bundle promo code if user arrived from PackagesScreen
    LaunchedEffect(initialPromoCode, service.id) {
        val code = initialPromoCode?.trim()?.uppercase()
        if (!code.isNullOrBlank()) {
            promoInput = code
            appliedPromo = PromoCodes.evaluate(code, service.feeToman)
        }
    }

    val expressFeeToman = if (isExpress) 35_000L else 0L
    val subtotalToman = service.feeToman + expressFeeToman
    val discountToman = if (appliedPromo?.isValid == true) appliedPromo!!.discountToman.coerceAtMost(subtotalToman) else 0L
    val finalPayableToman = (subtotalToman - discountToman).coerceAtLeast(0L)
    val neededNowToman = when (paymentMode) {
        "wallet_full" -> finalPayableToman
        "split_50" -> finalPayableToman / 2L
        else -> 0L
    }

    vaultPickerFieldKey?.let { key ->
        VaultPickerSheet(
            documents = vaultDocuments,
            onDismiss = { vaultPickerFieldKey = null },
            onSelectDocument = { doc ->
                fieldValues[key] = doc.imageUri
                validationError = null
                vaultPickerFieldKey = null
            },
        )
    }

    enhanceTarget?.let { (key, uriStr) ->
        ImageEnhanceSheet(
            imageUri = uriStr,
            defaultWatermarkPurpose = service.shortTitleFa,
            onDismiss = { enhanceTarget = null },
            onSaved = { enhancedUri ->
                fieldValues[key] = enhancedUri
                enhanceTarget = null
            },
        )
    }

    // Intercept back press to walk back through the 3-step wizard smoothly
    BackHandler(enabled = currentStep > 0) {
        validationError = null
        currentStep -= 1
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val key = activeImageFieldKey
        if (uri != null && key != null) {
            fieldValues[key] = uri.toString()
            validationError = null
        }
        activeImageFieldKey = null
    }

    fun validateStepTwo(): Boolean {
        for (field in service.formFields) {
            val value = fieldValues[field.key].orEmpty().trim()
            if (field.required && (value.isEmpty() || (field.type == "CHECKBOX" && value != "true"))) {
                validationError = if (field.type == "CHECKBOX") {
                    "لطفاً گزینه «${field.labelFa}» را تأیید کنید."
                } else {
                    "لطفاً «${field.labelFa}» را کامل کنید."
                }
                return false
            }
            if (field.type == "NATIONAL_CODE" && value.isNotEmpty() && !PersianUtils.isValidNationalCode(value)) {
                validationError = "«${field.labelFa}» معتبر نیست (کد ملی ۱۰ رقمی صحیح وارد کنید)."
                return false
            }
        }
        validationError = null
        return true
    }

    val accent = service.accentColor
    val firstAttachedImage = remember(fieldValues.values.toList()) {
        fieldValues.values.firstOrNull { it.startsWith("content://") || it.startsWith("file://") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding(),
    ) {
        ArsamTopBar(
            title = service.shortTitleFa,
            subtitle = category?.titleFa ?: "خدمات کافی نت آرسام",
            onBack = {
                if (currentStep > 0) {
                    validationError = null
                    currentStep -= 1
                } else {
                    onBack()
                }
            },
        )

        // Easy 3-Step Visual Wizard Stepper
        WizardStepperBar(
            currentStep = currentStep,
            accent = accent,
            onStepClick = { target ->
                if (target < currentStep) {
                    validationError = null
                    currentStep = target
                } else if (target == 1) {
                    currentStep = 1
                } else if (target == 2 && validateStepTwo()) {
                    currentStep = 2
                }
            },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )

        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                val forward = targetState > initialState
                (fadeIn() + slideInHorizontally { if (forward) -it / 4 else it / 4 }) togetherWith
                    (fadeOut() + slideOutHorizontally { if (forward) it / 4 else -it / 4 })
            },
            modifier = Modifier.weight(1f),
            label = "wizard_step_content",
        ) { step ->
            when (step) {
                // STEP 1: Simple Overview, Price, Turnaround & Required Docs Checklist
                0 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = iconForKey(service.iconKey.ifBlank { category?.iconKey ?: "doc" }),
                                            contentDescription = service.titleFa,
                                            tint = accent,
                                            modifier = Modifier.size(34.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = service.titleFa,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = extra.textPrimary,
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            RemoteBadge(isRemote = service.isRemote)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Friendly plain-language tip box for minimal-literacy users
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ArsamAmber.copy(alpha = if (extra.isDark) 0.14f else 0.12f),
                                    border = BorderStroke(1.dp, ArsamAmber.copy(alpha = 0.35f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = if (extra.isDark) ArsamAmber else Color(0xFFB36B00),
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = service.simpleTipFa,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = extra.textPrimary,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = service.descriptionFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.textSecondary,
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                if (easyModeEnabled) {
                                    Button(
                                        onClick = {
                                            if (isSpeaking) {
                                                ttsHelper.stop()
                                                isSpeaking = false
                                            } else {
                                                val docsText = if (service.requiredDocs.isNotEmpty()) {
                                                    "مدارک لازم: " + service.requiredDocs.joinToString("، ")
                                                } else ""
                                                val readout = "${service.titleFa}. ${service.simpleTipFa}. ${service.descriptionFa}. هزینه: ${PersianUtils.formatToman(service.feeToman)}. زمان انجام: ${service.turnaroundFa}. $docsText"
                                                isSpeaking = ttsHelper.speak(readout)
                                            }
                                        },
                                        enabled = ttsReady,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("service_tts_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSpeaking) ArsamRose else ArsamPurple,
                                        ),
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                            contentDescription = "خواندن صوتی توضیحات",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isSpeaking) "توقف خواندن صوتی" else "خواندن صوتی توضیحات و مدارک",
                                            color = Color.White,
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            if (isSpeaking) {
                                                ttsHelper.stop()
                                                isSpeaking = false
                                            } else {
                                                val docsText = if (service.requiredDocs.isNotEmpty()) {
                                                    "مدارک لازم: " + service.requiredDocs.joinToString("، ")
                                                } else ""
                                                val readout = "${service.titleFa}. ${service.simpleTipFa}. ${service.descriptionFa}. هزینه: ${PersianUtils.formatToman(service.feeToman)}. زمان انجام: ${service.turnaroundFa}. $docsText"
                                                isSpeaking = ttsHelper.speak(readout)
                                            }
                                        },
                                        enabled = ttsReady,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("service_tts_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, ArsamPurple.copy(alpha = 0.4f)),
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                            contentDescription = "خواندن صوتی توضیحات",
                                            tint = if (isSpeaking) ArsamRose else ArsamPurple,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isSpeaking) "توقف خواندن صوتی" else "خواندن صوتی توضیحات",
                                            color = if (isSpeaking) ArsamRose else ArsamPurple,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    InfoStatPill(
                                        icon = Icons.Rounded.Payments,
                                        label = "هزینه خدمت",
                                        value = PersianUtils.formatToman(service.feeToman),
                                        color = ArsamBlue,
                                        modifier = Modifier.weight(1f),
                                    )
                                    InfoStatPill(
                                        icon = Icons.Rounded.Schedule,
                                        label = "زمان تقریبی",
                                        value = service.turnaroundFa,
                                        color = ArsamMint,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "چه مدارک و اطلاعاتی لازم است؟",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = extra.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                service.requiredDocs.forEach { doc ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = ArsamMint,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = doc,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = extra.textPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "چطور انجام می‌شود؟",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = extra.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                service.stepsFa.forEachIndexed { idx, s ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(ArsamBlue.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = PersianUtils.toPersianDigits((idx + 1).toString()),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = ArsamBlue,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = s,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = extra.textPrimary,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                IndependentBureauChip()
                            }
                        }
                    }
                }

                // STEP 2: Exact Dynamic Fields & Document Uploads for THIS Service
                1 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ArsamBlue.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, ArsamBlue.copy(alpha = 0.25f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = ArsamBlue,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "لطفاً اطلاعات واقعی وارد کنید و هرگز رمز کارت بانکی یا رمز دوم را ارسال نکنید.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = extra.textPrimary,
                                )
                            }
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Text(
                                    text = "اطلاعات و مدارک لازم برای «${service.shortTitleFa}»",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = extra.textPrimary,
                                )

                                if (familyMembers.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ArsamPurple.copy(alpha = if (extra.isDark) 0.14f else 0.08f),
                                        border = BorderStroke(1.dp, ArsamPurple.copy(alpha = 0.3f)),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Rounded.FamilyRestroom,
                                                    contentDescription = null,
                                                    tint = ArsamPurple,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "این سفارش برای کیست؟ (تکمیل خودکار)",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = extra.textPrimary,
                                                )
                                            }
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                FilterChip(
                                                    selected = selectedFamilyMemberName.isBlank(),
                                                    onClick = { selectedFamilyMemberName = "" },
                                                    label = { Text("خودم") },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = ArsamPurple,
                                                        selectedLabelColor = Color.White,
                                                    ),
                                                )
                                                familyMembers.forEach { member ->
                                                    val label = "${member.fullName} (${member.relationFa})"
                                                    FilterChip(
                                                        selected = selectedFamilyMemberName == member.fullName,
                                                        onClick = {
                                                            selectedFamilyMemberName = member.fullName
                                                            service.formFields.forEach { f ->
                                                                val kLower = f.key.lowercase()
                                                                val lLower = f.labelFa.lowercase()
                                                                when {
                                                                    f.type == "NATIONAL_CODE" || kLower.contains("national") || lLower.contains("کد ملی") -> {
                                                                        if (member.nationalCode.isNotBlank()) fieldValues[f.key] = member.nationalCode
                                                                    }
                                                                    f.type == "PHONE" || kLower.contains("phone") || kLower.contains("mobile") || lLower.contains("موبایل") || lLower.contains("شماره تماس") -> {
                                                                        if (member.phone.isNotBlank()) fieldValues[f.key] = member.phone
                                                                    }
                                                                    kLower.contains("name") || lLower.contains("نام") -> {
                                                                        fieldValues[f.key] = member.fullName
                                                                    }
                                                                    kLower.contains("birth") || lLower.contains("تولد") -> {
                                                                        if (member.birthDateFa.isNotBlank()) fieldValues[f.key] = member.birthDateFa
                                                                    }
                                                                }
                                                            }
                                                            validationError = null
                                                        },
                                                        label = { Text(label) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = ArsamPurple,
                                                            selectedLabelColor = Color.White,
                                                        ),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                service.formFields.forEach { field ->
                                    DynamicFormFieldInput(
                                        field = field,
                                        value = fieldValues[field.key].orEmpty(),
                                        onValueChange = { newVal ->
                                            fieldValues[field.key] = newVal
                                            validationError = null
                                        },
                                        onPickImage = {
                                            activeImageFieldKey = field.key
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        onPickFromVault = { vaultPickerFieldKey = field.key },
                                        onEnhanceImage = {
                                            val cur = fieldValues[field.key]
                                            if (!cur.isNullOrBlank()) enhanceTarget = field.key to cur
                                        },
                                        vaultHasItems = vaultDocuments.isNotEmpty(),
                                        onClearImage = { fieldValues.remove(field.key) },
                                    )
                                }

                                OutlinedTextField(
                                    value = extraNotes,
                                    onValueChange = { extraNotes = it },
                                    label = { Text("توضیحات تکمیلی (اختیاری)") },
                                    placeholder = { Text("اگر نکته خاصی هست اینجا بنویسید...") },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("service_order_notes_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ArsamBlue,
                                        unfocusedBorderColor = extra.cardBorder,
                                    ),
                                )

                                VoiceRecorderBar(
                                    recordedClip = recordedVoice,
                                    onClipRecorded = { recordedVoice = it },
                                    onClearClip = { recordedVoice = null },
                                )

                                if (!validationError.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ArsamRose.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, ArsamRose.copy(alpha = 0.4f)),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                Icons.Rounded.ErrorOutline,
                                                contentDescription = null,
                                                tint = ArsamRose,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = validationError!!,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = extra.textPrimary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // STEP 3: Simple Final Review & Confirmation
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(ArsamMint.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ArsamMint)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "بررسی نهایی قبل از ثبت",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = extra.textPrimary,
                                        )
                                        Text(
                                            text = "اگر همه‌چیز درست است، دکمه سبز پایین را بزنید",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.textSecondary,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                InfoStatPill(
                                    icon = Icons.Rounded.Payments,
                                    label = "خدمت انتخاب‌شده • ${service.turnaroundFa}",
                                    value = "${service.titleFa} — ${PersianUtils.formatToman(service.feeToman)}",
                                    color = ArsamBlue,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "اطلاعات و مدارک واردشده توسط شما:",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = extra.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                val filledFields = service.formFields.filter { !fieldValues[it.key].isNullOrBlank() }
                                if (filledFields.isEmpty()) {
                                    Text(
                                        text = "اطلاعات اختیاری وارد نشده؛ کارشناس با شما هماهنگ می‌کند.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.textSecondary,
                                    )
                                } else {
                                    filledFields.forEach { f ->
                                        val v = fieldValues[f.key].orEmpty()
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (extra.isDark) Color(0xFF132645) else Color(0xFFF3F7FE),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = f.labelFa,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = extra.textSecondary,
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                if (f.type == "IMAGE") {
                                                    AsyncImage(
                                                        model = Uri.parse(v),
                                                        contentDescription = f.labelFa,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .aspectRatio(16f / 9f)
                                                            .clip(RoundedCornerShape(10.dp)),
                                                    )
                                                } else {
                                                    Text(
                                                        text = if (f.type == "CHECKBOX") {
                                                            if (v == "true") "تأیید شده" else "تأیید نشده"
                                                        } else v,
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = extra.textPrimary,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (extraNotes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "توضیحات تکمیلی: $extraNotes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.textSecondary,
                                    )
                                }

                                if (recordedVoice != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    VoiceRecorderBar(
                                        recordedClip = recordedVoice,
                                        onClipRecorded = { recordedVoice = it },
                                        onClearClip = { recordedVoice = null },
                                    )
                                }
                            }
                        }
                    }

                    // Express / Urgent Priority & Delivery Slot Card
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ArsamAmber)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "سرعت انجام و زمان تحویل",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = extra.textPrimary,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    FilterChip(
                                        selected = !isExpress,
                                        onClick = {
                                            isExpress = false
                                            deliverySlotFa = "اولین فرصت"
                                        },
                                        label = { Text("عادی (رایگان)") },
                                        modifier = Modifier.weight(1f).testTag("checkout_speed_normal"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ArsamBlue,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                    FilterChip(
                                        selected = isExpress,
                                        onClick = {
                                            isExpress = true
                                            if (deliverySlotFa == "اولین فرصت") deliverySlotFa = "تا ۲ ساعت آینده"
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("فوری (+۳۵,۰۰۰ ت)") },
                                        modifier = Modifier.weight(1f).testTag("checkout_speed_express"),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ArsamAmber,
                                            selectedLabelColor = Color.White,
                                        ),
                                    )
                                }
                                Text(
                                    text = "بازه زمانی پیشنهادی برای تحویل:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extra.textSecondary,
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("اولین فرصت", "تا ۲ ساعت آینده", "عصر امروز", "فردا صبح").forEach { slot ->
                                        FilterChip(
                                            selected = deliverySlotFa == slot,
                                            onClick = { deliverySlotFa = slot },
                                            label = { Text(slot) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ArsamMint,
                                                selectedLabelColor = Color.White,
                                            ),
                                        )
                                    }
                                }
                                if (selectedFamilyMemberName.isNotBlank()) {
                                    Text(
                                        text = "این سفارش برای: $selectedFamilyMemberName",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ArsamPurple,
                                    )
                                }
                            }
                        }
                    }

                    // Promo Code & Flexible Payment Mode Card
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = ArsamPurple)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "کد تخفیف و روش پرداخت",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = extra.textPrimary,
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = promoInput,
                                        onValueChange = { promoInput = it.uppercase().take(16) },
                                        label = { Text("کد تخفیف (مثلاً ARSAM10)") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("checkout_promo_input"),
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    Button(
                                        onClick = { appliedPromo = PromoCodes.evaluate(promoInput, subtotalToman) },
                                        modifier = Modifier
                                            .height(54.dp)
                                            .testTag("checkout_promo_apply"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ArsamPurple),
                                    ) {
                                        Text("اعمال", color = Color.White)
                                    }
                                }

                                appliedPromo?.let { ev ->
                                    Text(
                                        text = ev.messageFa,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (ev.isValid) ArsamMint else ArsamRose,
                                    )
                                }

                                Text(
                                    text = "روش پرداخت (موجودی کیف پول: ${PersianUtils.formatToman(walletBalanceToman)})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = extra.textPrimary,
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    listOf(
                                        "pay_later" to "پرداخت پس از بررسی",
                                        "split_50" to "مرحله‌ای (۵۰٪ الان / ۵۰٪ تحویل)",
                                        "wallet_full" to "کسر کامل از کیف پول",
                                    ).forEach { (modeKey, modeLabel) ->
                                        FilterChip(
                                            selected = paymentMode == modeKey,
                                            onClick = { paymentMode = modeKey },
                                            label = { Text(modeLabel) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ArsamBlue,
                                                selectedLabelColor = Color.White,
                                            ),
                                        )
                                    }
                                }

                                if (paymentMode != "pay_later" && walletBalanceToman < neededNowToman) {
                                    Text(
                                        text = "موجودی کیف پول برای این گزینه کافی نیست؛ می‌توانید سفارش را به صورت «پرداخت پس از بررسی» ثبت کنید یا کیف پول را از بخش حساب من شارژ نمایید.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ArsamAmber,
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ArsamMint.copy(alpha = if (extra.isDark) 0.14f else 0.1f),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text("مبلغ پایه", style = MaterialTheme.typography.bodySmall, color = extra.textSecondary)
                                            Text(PersianUtils.formatToman(service.feeToman), style = MaterialTheme.typography.bodySmall, color = extra.textPrimary)
                                        }
                                        if (expressFeeToman > 0L) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text("اولویت فوری / خارج از نوبت", style = MaterialTheme.typography.bodySmall, color = ArsamAmber)
                                                Text("+ ${PersianUtils.formatToman(expressFeeToman)}", style = MaterialTheme.typography.bodySmall, color = ArsamAmber)
                                            }
                                        }
                                        if (discountToman > 0L) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text("تخفیف (${appliedPromo?.code})", style = MaterialTheme.typography.bodySmall, color = ArsamMint)
                                                Text("- ${PersianUtils.formatToman(discountToman)}", style = MaterialTheme.typography.bodySmall, color = ArsamMint)
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text("مبلغ نهایی", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = extra.textPrimary)
                                            Text(PersianUtils.formatToman(finalPayableToman), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = ArsamBlue)
                                        }
                                        if (paymentMode == "split_50") {
                                            Text(
                                                text = "الان: ${PersianUtils.formatToman(finalPayableToman / 2L)} • موقع تحویل: ${PersianUtils.formatToman(finalPayableToman - finalPayableToman / 2L)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = extra.textSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Navigation Bar for the 3-step Wizard
        Surface(
            color = extra.bottomBarBg,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, extra.cardBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = {
                            validationError = null
                            currentStep -= 1
                        },
                        modifier = Modifier.height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, extra.cardBorder),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "مرحله قبل",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("قبلی")
                    }
                } else {
                    Column(modifier = Modifier.weight(0.8f)) {
                        Text(
                            text = "هزینه خدمت",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                        )
                        Text(
                            text = PersianUtils.formatToman(service.feeToman),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = extra.textPrimary,
                            maxLines = 1,
                        )
                    }
                }

                Button(
                    onClick = {
                        when (currentStep) {
                            0 -> currentStep = 1
                            1 -> if (validateStepTwo()) currentStep = 2
                            else -> {
                                val effectiveMode = if (paymentMode != "pay_later" && walletBalanceToman < neededNowToman) {
                                    "pay_later"
                                } else {
                                    paymentMode
                                }
                                onSubmitOrder(
                                    fieldValues.toMap(),
                                    extraNotes,
                                    firstAttachedImage,
                                    appliedPromo?.takeIf { it.isValid }?.code,
                                    discountToman,
                                    effectiveMode,
                                    recordedVoice?.path,
                                    recordedVoice?.durationSec ?: 0,
                                    isExpress,
                                    expressFeeToman,
                                    deliverySlotFa,
                                    selectedFamilyMemberName,
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp)
                        .testTag(
                            when (currentStep) {
                                0 -> "wizard_next_step_1"
                                1 -> "wizard_next_step_2"
                                else -> "service_submit_order_button"
                            }
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (currentStep == 2) ArsamMint else ArsamBlue,
                    ),
                ) {
                    if (currentStep == 2) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isLoggedIn) "ثبت نهایی سفارش" else "ورود و ثبت سفارش",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                    } else {
                        Text(
                            text = if (currentStep == 0) "شروع و ارسال مدارک" else "بررسی نهایی",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardStepperBar(
    currentStep: Int,
    accent: Color,
    onStepClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val steps = listOf("۱. آشنایی", "۲. مدارک", "۳. تأیید")
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        steps.forEachIndexed { idx, label ->
            val active = idx == currentStep
            val done = idx < currentStep
            val bg by animateColorAsState(
                targetValue = when {
                    active -> accent
                    done -> ArsamMint.copy(alpha = 0.2f)
                    else -> ArsamTheme.colors.glassCard
                },
                label = "step_bg_$idx",
            )
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = bg,
                border = BorderStroke(
                    1.dp,
                    when {
                        active -> accent
                        done -> ArsamMint
                        else -> ArsamTheme.colors.cardBorder
                    },
                ),
                onClick = { onStepClick(idx) },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (done) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ArsamMint,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (active || done) FontWeight.ExtraBold else FontWeight.Medium
                        ),
                        color = when {
                            active -> Color.White
                            done -> ArsamMint
                            else -> ArsamTheme.colors.textSecondary
                        },
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DynamicFormFieldInput(
    field: ServiceFormField,
    value: String,
    onValueChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onPickFromVault: () -> Unit,
    onEnhanceImage: () -> Unit,
    vaultHasItems: Boolean,
    onClearImage: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val labelText = if (field.required) "${field.labelFa} *" else field.labelFa

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        when (field.type) {
            "IMAGE" -> {
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = extra.textPrimary,
                )
                if (field.hintFa.isNotBlank()) {
                    Text(
                        text = field.hintFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
                if (value.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(16.dp)),
                    ) {
                        AsyncImage(
                            model = Uri.parse(value),
                            contentDescription = field.labelFa,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        IconButton(
                            onClick = onClearImage,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp),
                        ) {
                            Surface(shape = CircleShape, color = ArsamRose) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "حذف تصویر",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(18.dp),
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onEnhanceImage,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("field_enhance_${field.key}"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ArsamBlue.copy(alpha = 0.45f)),
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اصلاح نور و چرخش")
                        }
                        if (vaultHasItems) {
                            OutlinedButton(
                                onClick = onPickFromVault,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Rounded.FolderShared, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("از کیف مدارک")
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onPickImage,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("field_image_${field.key}"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, ArsamBlue.copy(alpha = 0.45f)),
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (field.required) "از گالری *" else "از گالری",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        OutlinedButton(
                            onClick = onPickFromVault,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("field_vault_${field.key}"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, ArsamMint.copy(alpha = 0.5f)),
                        ) {
                            Icon(Icons.Rounded.FolderShared, contentDescription = null, tint = ArsamMint, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "کیف مدارک",
                                style = MaterialTheme.typography.labelLarge,
                                color = ArsamMint,
                            )
                        }
                    }
                }
            }

            "SELECT" -> {
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = extra.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    field.options.forEach { option ->
                        val selected = value == option
                        FilterChip(
                            selected = selected,
                            onClick = { onValueChange(option) },
                            label = { Text(option) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArsamBlue,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            "CHECKBOX" -> {
                val checked = value == "true"
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_checkbox_${field.key}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (checked) ArsamMint.copy(alpha = 0.12f) else extra.glassCard,
                    border = BorderStroke(1.dp, if (checked) ArsamMint else extra.cardBorder),
                    onClick = { onValueChange(if (checked) "" else "true") },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked -> onValueChange(if (isChecked) "true" else "") },
                            colors = CheckboxDefaults.colors(
                                checkedColor = ArsamMint,
                                uncheckedColor = extra.textSecondary,
                            ),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = extra.textPrimary,
                            )
                            if (field.hintFa.isNotBlank()) {
                                Text(
                                    text = field.hintFa,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.textSecondary,
                                )
                            }
                        }
                    }
                }
            }

            "NATIONAL_CODE", "PHONE", "NUMBER" -> {
                val maxLen = if (field.type == "NATIONAL_CODE") 10 else if (field.type == "PHONE") 13 else 24
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = value,
                        onValueChange = { input ->
                            val clean = PersianUtils.toEnglishDigits(input).filter { it.isDigit() }.take(maxLen)
                            onValueChange(clean)
                        },
                        label = {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(labelText)
                            }
                        },
                        placeholder = {
                            if (field.hintFa.isNotBlank()) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(field.hintFa)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (field.type == "PHONE") KeyboardType.Phone else KeyboardType.Number
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("field_input_${field.key}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArsamBlue,
                            unfocusedBorderColor = extra.cardBorder,
                        ),
                    )
                }
            }

            "MULTILINE" -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(labelText) },
                    placeholder = if (field.hintFa.isNotBlank()) {
                        { Text(field.hintFa) }
                    } else null,
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_input_${field.key}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArsamBlue,
                        unfocusedBorderColor = extra.cardBorder,
                    ),
                )
            }

            else -> { // TEXT, PLATE, DATE
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(labelText) },
                    placeholder = if (field.hintFa.isNotBlank()) {
                        { Text(field.hintFa) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_input_${field.key}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArsamBlue,
                        unfocusedBorderColor = extra.cardBorder,
                    ),
                )
            }
        }
    }
}

@Composable
private fun InfoStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = ArsamTheme.colors.textSecondary)
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ArsamTheme.colors.textPrimary,
                )
            }
        }
    }
}
