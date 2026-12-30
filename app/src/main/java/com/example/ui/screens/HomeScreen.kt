package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.PersianUtils
import com.example.data.local.UserEntity
import com.example.data.model.CatalogPayload
import com.example.data.model.DynamicCategory
import com.example.data.model.DynamicService
import com.example.data.model.FeaturedOffer
import com.example.data.model.ThemeMode
import com.example.ui.components.AnimatedPulseDot
import com.example.ui.components.GlassCard
import com.example.ui.components.RemoteBadge
import com.example.ui.components.iconForKey
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamBlueLight
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamMintBright
import com.example.ui.theme.ArsamOrange
import com.example.ui.theme.ArsamPurple
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    user: UserEntity?,
    guestGender: String,
    catalog: CatalogPayload,
    activeOrdersCount: Int,
    unreadCount: Int,
    searchQuery: String,
    isDarkTheme: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onToggleThemeQuick: (ThemeMode) -> Unit,
    onCategoryClick: (String) -> Unit,
    onRemoteServicesClick: () -> Unit,
    onServiceClick: (String) -> Unit,
    onSeeAllServices: () -> Unit,
    onOrdersClick: () -> Unit,
    onSmartGuideClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onVaultClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onRemindersClick: () -> Unit = {},
    onPackagesClick: () -> Unit = {},
    onPdfBuilderClick: () -> Unit = {},
    onFamilyClick: () -> Unit = {},
    onSavedRecordsClick: () -> Unit = {},
    onStatsClick: () -> Unit = {},
) {
    val extra = ArsamTheme.colors
    val isFemale = user?.isFemale ?: (guestGender == "female")
    val searchResults = remember(searchQuery, catalog) {
        if (searchQuery.isBlank()) emptyList() else catalog.search(searchQuery).take(6)
    }

    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(50)
        contentVisible = true
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                onSearchQueryChange(spoken)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 116.dp),
        ) {
            // 1. Clean Top Header Bar placed COMPLETELY ABOVE the Hero Card (zero face overlap!)
            item {
                HomeCleanHeaderBar(
                    user = user,
                    isFemale = isFemale,
                    unreadCount = unreadCount,
                    isDarkTheme = isDarkTheme,
                    onAccountClick = onAccountClick,
                    onToggleThemeQuick = onToggleThemeQuick,
                    onNotificationsClick = onNotificationsClick,
                )
            }

            // 2. Unobstructed Living Animated Hero Mascot Card
            item {
                LivingHeroCard(
                    user = user,
                    isFemale = isFemale,
                    remoteCount = catalog.remoteCount(),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // 3. Elevated Pill Search Bar + Live Results Dropdown
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(
                                elevation = if (extra.isDark) 10.dp else 8.dp,
                                shape = RoundedCornerShape(50),
                                ambientColor = ArsamBlue.copy(alpha = 0.14f),
                                spotColor = ArsamBlue.copy(alpha = 0.16f),
                            ),
                        shape = RoundedCornerShape(50),
                        color = extra.glassCard,
                        border = BorderStroke(1.dp, if (searchQuery.isNotEmpty()) ArsamBlue else extra.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(ArsamBlue.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "جستجو",
                                    tint = ArsamBlue,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "چه کاری می‌خوای؟ (مثلاً خلافی، ثنا، یارانه...)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extra.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = extra.textPrimary),
                                    cursorBrush = SolidColor(ArsamBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("home_search_input"),
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "پاک کردن جستجو",
                                        tint = extra.textSecondary,
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(
                                                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                                            )
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "نام خدمت را بگویید...")
                                        }
                                        runCatching { voiceLauncher.launch(intent) }
                                    },
                                    modifier = Modifier.testTag("home_voice_search_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = "جستجوی صوتی",
                                        tint = if (extra.isDark) ArsamMintBright else ArsamBlue,
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = searchResults.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                        ) {
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                searchResults.forEach { service ->
                                    val cat = catalog.getCategoryById(service.categoryId)
                                    val iconKey = service.iconKey.ifBlank { cat?.iconKey ?: "doc" }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onSearchQueryChange("")
                                                onServiceClick(service.id)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(service.accentColor.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = iconForKey(iconKey),
                                                contentDescription = null,
                                                tint = service.accentColor,
                                                modifier = Modifier.size(21.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = service.titleFa,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = extra.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = PersianUtils.formatToman(service.feeToman),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = ArsamBlue,
                                                )
                                                RemoteBadge(isRemote = service.isRemote, compact = true)
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = null,
                                            tint = extra.textSecondary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Easy 3-Step Visual Guide Strip
            item {
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(tween(380)) + slideInVertically { 18 },
                ) {
                    EasyThreeStepStrip(
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // 5. Dual Interactive Cards (Smart Guide + Orders Tracker)
            item {
                Spacer(modifier = Modifier.height(14.dp))
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(tween(450)) + slideInVertically { 24 },
                ) {
                    DualQuickCards(
                        activeOrdersCount = activeOrdersCount,
                        onSmartGuideClick = onSmartGuideClick,
                        onOrdersClick = onOrdersClick,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val quickTools = listOf(
                        Triple("کیف مدارک", Icons.Rounded.FolderShared, ArsamMint to onVaultClick),
                        Triple("کیف پول", Icons.Rounded.AccountBalanceWallet, ArsamBlue to onWalletClick),
                        Triple("پکیج‌ها", Icons.Rounded.Inventory2, Color(0xFF0EA5E9) to onPackagesClick),
                        Triple("ساخت PDF", Icons.Rounded.PictureAsPdf, Color(0xFFE11D48) to onPdfBuilderClick),
                        Triple("خانواده", Icons.Rounded.FamilyRestroom, ArsamPurple to onFamilyClick),
                        Triple("یادآورها", Icons.Rounded.EventAvailable, ArsamOrange to onRemindersClick),
                        Triple("کدها و شبا", Icons.Rounded.Bookmark, Color(0xFF14B8A6) to onSavedRecordsClick),
                        Triple("گزارش مالی", Icons.Rounded.BarChart, Color(0xFF6366F1) to onStatsClick),
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(quickTools.size) { idx ->
                            val (label, icon, pair) = quickTools[idx]
                            val (tint, click) = pair
                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_quick_tool_$idx"),
                                shape = RoundedCornerShape(14.dp),
                                color = extra.glassCard,
                                border = BorderStroke(1.dp, tint.copy(alpha = 0.3f)),
                                shadowElevation = if (extra.isDark) 0.dp else 2.dp,
                                onClick = click,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = extra.textPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Featured Offers Carousel
            if (catalog.featuredOffers.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(18.dp))
                    SectionHeader(
                        title = "پیشنهادهای ویژه آرسام",
                        icon = Icons.Rounded.AutoAwesome,
                        iconTint = ArsamPurple,
                        actionText = "خدمات دورکاری",
                        onActionClick = onRemoteServicesClick,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(catalog.featuredOffers, key = { it.id }) { offer ->
                            FeaturedOfferCard(
                                offer = offer,
                                onClick = {
                                    if (offer.serviceId.isNotBlank()) onServiceClick(offer.serviceId)
                                    else onSeeAllServices()
                                },
                            )
                        }
                    }
                }
            }

            // 7. Remote Services Highlight Bar
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_remote_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (extra.isDark) Color(0xFF0C3028) else Color(0xFFE6FBF3),
                    border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.45f)),
                    onClick = onRemoteServicesClick,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(ArsamMint.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HomeWork,
                                contentDescription = null,
                                tint = if (extra.isDark) ArsamMintBright else Color(0xFF0A8F63),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "${PersianUtils.toPersianDigits(catalog.remoteCount().toString())} خدمت دورکاری بدون صف",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (extra.isDark) ArsamMintBright else Color(0xFF065A3E),
                                )
                                AnimatedPulseDot(color = ArsamMint, size = 6.dp)
                            }
                            Text(
                                text = "فقط عکس مدرک رو بفرست، بقیه‌اش با آرسام",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textSecondary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "مشاهده خدمات دورکاری",
                            tint = if (extra.isDark) ArsamMintBright else Color(0xFF0A8F63),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // 8. Dynamic Vibrant Categories Grid
            if (catalog.categories.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    SectionHeader(
                        title = "دسته‌بندی خدمات (${PersianUtils.toPersianDigits(catalog.categories.size.toString())})",
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = ArsamOrange,
                        actionText = "همه (${PersianUtils.toPersianDigits(catalog.services.size.toString())})",
                        onActionClick = onSeeAllServices,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val rows = catalog.categories.chunked(2)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rows.forEachIndexed { rowIdx, pair ->
                            AnimatedVisibility(
                                visible = contentVisible,
                                enter = fadeIn(tween(320, delayMillis = 90 + rowIdx * 65)) +
                                    slideInVertically(tween(340, delayMillis = 90 + rowIdx * 65)) { 22 },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    pair.forEach { cat ->
                                        val count = catalog.services.count { it.categoryId == cat.id }
                                        VibrantCategoryCard(
                                            category = cat,
                                            serviceCount = count,
                                            onClick = { onCategoryClick(cat.id) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 9. Popular Services Carousel
            val popular = catalog.popularServices()
            if (popular.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(22.dp))
                    SectionHeader(
                        title = "پرطرفدارترین خدمات",
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = ArsamOrange,
                        actionText = "مشاهده همه",
                        onActionClick = onSeeAllServices,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(popular, key = { it.id }) { service ->
                            val cat = catalog.getCategoryById(service.categoryId)
                            PopularServiceRichCard(
                                service = service,
                                category = cat,
                                onClick = { onServiceClick(service.id) },
                            )
                        }
                    }
                }
            }

            // 10. Clean User-Facing Footer (Zero offline/server/catalog version text!)
            item {
                Spacer(modifier = Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = extra.textSecondary.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "کافی نت آرسام — دفتر خدمات اینترنتی مستقل و غیردولتی",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCleanHeaderBar(
    user: UserEntity?,
    isFemale: Boolean,
    unreadCount: Int,
    isDarkTheme: Boolean,
    onAccountClick: () -> Unit,
    onToggleThemeQuick: (ThemeMode) -> Unit,
    onNotificationsClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val accent = if (isFemale) Color(0xFFE04892) else ArsamBlue

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onAccountClick)
                .padding(end = 6.dp),
        ) {
            Surface(
                modifier = Modifier
                    .size(46.dp)
                    .testTag("home_avatar_button"),
                shape = CircleShape,
                color = extra.glassCard,
                border = BorderStroke(2.dp, accent.copy(alpha = 0.65f)),
                shadowElevation = 3.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (user != null) {
                        Text(
                            text = user.firstName.take(1),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = accent,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "حساب کاربری",
                            tint = accent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
            Column {
                Text(
                    text = "کافی نت آرسام",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                )
                Text(
                    text = if (user != null) "${user.province}، ${user.city}" else "خوش آمدید",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                )
            }
        }

        // Theme toggle & Notification bell sit completely ABOVE the hero card — never touching the character!
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
                onClick = { onToggleThemeQuick(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK) },
                modifier = Modifier.testTag("home_theme_toggle_button"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = extra.glassCard,
                    border = BorderStroke(1.dp, extra.cardBorder),
                    shadowElevation = 2.dp,
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDarkTheme) "حالت روشن" else "حالت تاریک",
                        tint = if (isDarkTheme) ArsamOrange else ArsamBlue,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(19.dp),
                    )
                }
            }

            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier.testTag("home_notifications_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = extra.glassCard,
                        border = BorderStroke(1.dp, extra.cardBorder),
                        shadowElevation = 2.dp,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "اعلان‌ها",
                            tint = extra.textPrimary,
                            modifier = Modifier
                                .padding(9.dp)
                                .size(19.dp),
                        )
                    }
                }
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-3).dp, y = 3.dp)
                            .size(19.dp)
                            .clip(CircleShape)
                            .background(extra.badgeRed)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = PersianUtils.toPersianDigits(unreadCount.coerceAtMost(9).toString()),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LivingHeroCard(
    user: UserEntity?,
    isFemale: Boolean,
    remoteCount: Int,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val heroRes = when {
        isFemale && extra.isDark -> R.drawable.img_hero_female_dark
        isFemale -> R.drawable.img_hero_female_light
        extra.isDark -> R.drawable.img_hero_dark
        else -> R.drawable.img_hero_light
    }

    val infinite = rememberInfiniteTransition(label = "hero_alive")
    val floatY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_float_y",
    )
    val breatheScale by infinite.animateFloat(
        initialValue = 1.01f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_breathe_scale",
    )
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_halo_alpha",
    )

    val tapScale = remember { Animatable(1f) }
    val tapTilt = remember { Animatable(0f) }
    val speechTips = remember(remoteCount, isFemale) {
        listOf(
            if (isFemale) "سلام عزیزم! هر کاری داری با خیال راحت بسپار به من 😊" else "سلام رفیق! هر کاری داری خیلی سریع برات انجام می‌دم 😊",
            "${PersianUtils.toPersianDigits(remoteCount.toString())} خدمت دورکاری بدون نیاز به صف آماده است! ⚡",
            "روی هر خدمت بزنی، دقیق‌ترین مدارک لازم رو بهت می‌گم 📄",
            "اگه نمی‌دونی چی انتخاب کنی، از راهنمای هوشمند بپرس! 🤖",
        )
    }
    var speechIndex by remember { mutableIntStateOf(0) }

    fun triggerCharacterReaction() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        speechIndex = (speechIndex + 1) % speechTips.size
        scope.launch {
            launch {
                tapScale.animateTo(1.1f, spring(stiffness = 600f, dampingRatio = 0.45f))
                tapScale.animateTo(1f, spring(stiffness = 280f, dampingRatio = 0.55f))
            }
            launch {
                tapTilt.animateTo(if (speechIndex % 2 == 0) 2.2f else -2.2f, tween(130))
                tapTilt.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(216.dp)
            .shadow(
                elevation = if (extra.isDark) 12.dp else 10.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = (if (isFemale) Color(0xFFE04892) else ArsamBlue).copy(alpha = 0.22f),
            )
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    if (extra.isDark) {
                        listOf(Color(0xFF0A1B3B), Color(0xFF0E2958), Color(0xFF09142A))
                    } else {
                        listOf(Color(0xFFDCEAFF), Color(0xFFEEF5FF), Color(0xFFF6F9FF))
                    }
                )
            )
            .border(
                width = 1.dp,
                color = extra.cardBorder.copy(alpha = 0.7f),
                shape = RoundedCornerShape(28.dp),
            ),
    ) {
        // Animated glow halo behind character
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 12.dp, y = 8.dp)
                .size(190.dp)
                .graphicsLayer { alpha = haloAlpha }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            (if (isFemale) Color(0xFFFF75B5) else ArsamBlueLight).copy(alpha = 0.45f),
                            Color.Transparent,
                        )
                    )
                )
        )

        val previewPainter = if (LocalInspectionMode.current) painterResource(heroRes) else null
        AnimatedContent(
            targetState = heroRes,
            transitionSpec = { fadeIn(tween(450)) togetherWith fadeOut(tween(350)) },
            label = "home_hero_gender_swap",
        ) { res ->
            AsyncImage(
                model = res,
                contentDescription = if (isFemale) "شخصیت راهنمای خانم کافی نت آرسام" else "شخصیت راهنمای آقا کافی نت آرسام",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = breatheScale * tapScale.value
                        scaleX = s
                        scaleY = s
                        translationY = floatY
                        rotationZ = tapTilt.value
                    },
            )
        }

        // Smooth scrim on Start (Right side in RTL) for ultra-crisp text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.40f to (if (extra.isDark) Color(0x22081226) else Color(0x18EAF2FF)),
                        0.70f to (if (extra.isDark) Color(0xC9081226) else Color(0xCCEAF2FF)),
                        1.0f to (if (extra.isDark) Color(0xEB081226) else Color(0xF0F4F8FF)),
                    )
                )
        )

        // Tap-reaction hit box directly over character on the left (End in RTL)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth(0.46f)
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = ::triggerCharacterReaction,
                )
                .testTag("home_hero_character_tap"),
        )

        // Greeting + animated speech bubble on the RIGHT side (Start in RTL)
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.58f)
                .padding(start = 18.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
        ) {
            val firstName = user?.firstName?.takeIf { it.isNotBlank() }
            Text(
                text = if (firstName != null) "سلام $firstName عزیز" else "سلام، خوش اومدی!",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isFemale) Color(0xFFD63E86) else ArsamBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "چه کاری برات\nانجام بدم؟",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = extra.textPrimary,
                maxLines = 2,
            )
            Spacer(modifier = Modifier.height(10.dp))

            AnimatedVisibility(
                visible = true,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                    color = extra.glassCard.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, (if (isFemale) Color(0xFFE04892) else ArsamBlue).copy(alpha = 0.35f)),
                    shadowElevation = 4.dp,
                    onClick = ::triggerCharacterReaction,
                    modifier = Modifier.testTag("home_character_speech_bubble"),
                ) {
                    AnimatedContent(
                        targetState = speechTips[speechIndex],
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                        label = "speech_text_anim",
                    ) { tip ->
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = extra.textPrimary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Subtle interactive tap hint pill
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 10.dp),
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.38f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.TouchApp,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "بزن روش",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun EasyThreeStepStrip(modifier: Modifier = Modifier) {
    val extra = ArsamTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = extra.glassCard,
        border = BorderStroke(1.dp, extra.cardBorder),
        shadowElevation = if (extra.isDark) 1.dp else 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MiniStepItem(number = "۱", label = "انتخاب خدمت", color = ArsamBlue, modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = extra.textSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp),
            )
            MiniStepItem(number = "۲", label = "ارسال مدارک", color = ArsamPurple, modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = extra.textSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp),
            )
            MiniStepItem(number = "۳", label = "تحویل آماده", color = ArsamMint, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniStepItem(
    number: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = color,
            )
        }
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = extra.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DualQuickCards(
    activeOrdersCount: Int,
    onSmartGuideClick: () -> Unit,
    onOrdersClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    val infinite = rememberInfiniteTransition(label = "robot_bob")
    val bobY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "robot_bob_y",
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(106.dp)
                .testTag("home_smart_guide_card"),
            shape = RoundedCornerShape(22.dp),
            color = extra.lavenderCardBg,
            border = BorderStroke(1.dp, ArsamPurple.copy(alpha = 0.25f)),
            shadowElevation = if (extra.isDark) 2.dp else 4.dp,
            onClick = onSmartGuideClick,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "راهنمای هوشمند",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = extra.textPrimary,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "بپرس چه مدرکی لازمه",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                        maxLines = 2,
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer { translationY = bobY }
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                ) {
                    val previewRobot = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_smart_robot)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_smart_robot,
                        contentDescription = "ربات راهنمای هوشمند",
                        placeholder = previewRobot,
                        error = previewRobot,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .height(106.dp)
                .testTag("home_track_orders_card"),
            shape = RoundedCornerShape(22.dp),
            color = extra.mintCardBg,
            border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.3f)),
            shadowElevation = if (extra.isDark) 2.dp else 4.dp,
            onClick = onOrdersClick,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "پیگیری سفارش‌ها",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = extra.textPrimary,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (activeOrdersCount > 0) {
                            "${PersianUtils.toPersianDigits(activeOrdersCount.toString())} سفارش فعال دارید"
                        } else {
                            "وضعیت کارهای ثبت‌شده"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (activeOrdersCount > 0) ArsamMint else extra.textSecondary,
                        maxLines = 2,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ArsamMint),
                    contentAlignment = Alignment.Center,
                ) {
                    if (activeOrdersCount > 0) {
                        Text(
                            text = PersianUtils.toPersianDigits(activeOrdersCount.toString()),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedOfferCard(
    offer: FeaturedOffer,
    onClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val isCar = offer.imageKey.equals("car", ignoreCase = true)

    Box(
        modifier = Modifier
            .width(304.dp)
            .height(150.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = offer.primaryColor.copy(alpha = 0.28f),
                spotColor = offer.primaryColor.copy(alpha = 0.3f),
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        offer.primaryColor,
                        offer.primaryColor.copy(alpha = 0.78f),
                        Color(0xFF0A2152),
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = if (extra.isDark) 0.18f else 0.45f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("home_offer_${offer.id}"),
    ) {
        if (isCar) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_promo_car) else null
            AsyncImage(
                model = R.drawable.img_promo_car,
                contentDescription = offer.titleFa,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Transparent,
                            0.4f to Color(0x660B358A),
                            1f to Color(0xE80A2A70),
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 24.dp)
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(offer.accentColor.copy(alpha = 0.22f))
            )
            Icon(
                imageVector = iconForKey(offer.imageKey),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.2f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 18.dp)
                    .size(84.dp),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.70f)
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = offer.accentColor,
            ) {
                Text(
                    text = offer.badgeFa,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF06251B),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = offer.titleFa,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = offer.subtitleFa,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = offer.buttonFa,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0D1B3E),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = Color(0xFF0D1B3E),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = extra.textPrimary,
            )
        }
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ArsamBlueLight,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
                    .testTag("home_see_all_services"),
            )
        }
    }
}

@Composable
private fun VibrantCategoryCard(
    category: DynamicCategory,
    serviceCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    val accent = category.accentColor
    Surface(
        modifier = modifier
            .height(82.dp)
            .testTag("category_tile_${category.id}"),
        shape = RoundedCornerShape(20.dp),
        color = extra.glassCard,
        border = BorderStroke(1.dp, accent.copy(alpha = if (extra.isDark) 0.35f else 0.2f)),
        shadowElevation = if (extra.isDark) 2.dp else 4.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = if (extra.isDark) 0.12f else 0.08f),
                            Color.Transparent,
                        )
                    )
                )
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent, accent.copy(alpha = 0.72f))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = iconForKey(category.iconKey),
                    contentDescription = category.titleFa,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.shortTitleFa,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = if (extra.isDark) 0.22f else 0.12f),
                ) {
                    Text(
                        text = "${PersianUtils.toPersianDigits(serviceCount.toString())} خدمت",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (extra.isDark) Color.White else accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PopularServiceRichCard(
    service: DynamicService,
    category: DynamicCategory?,
    onClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val accent = service.accentColor
    val iconKey = service.iconKey.ifBlank { category?.iconKey ?: "doc" }

    Surface(
        modifier = Modifier
            .width(156.dp)
            .height(148.dp)
            .testTag("popular_service_${service.id}"),
        shape = RoundedCornerShape(22.dp),
        color = extra.glassCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        shadowElevation = if (extra.isDark) 2.dp else 4.dp,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = iconForKey(iconKey),
                        contentDescription = service.shortTitleFa,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                RemoteBadge(isRemote = service.isRemote, compact = true)
            }

            Column {
                Text(
                    text = service.shortTitleFa,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = extra.textSecondary,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = service.turnaroundFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ArsamBlue.copy(alpha = if (extra.isDark) 0.2f else 0.1f),
            ) {
                Text(
                    text = PersianUtils.formatToman(service.feeToman),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (extra.isDark) ArsamBlueLight else ArsamBlue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    maxLines = 1,
                )
            }
        }
    }
}
