package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.PersianUtils
import com.example.data.model.CatalogPayload
import com.example.data.model.DynamicCategory
import com.example.data.model.DynamicService
import com.example.ui.components.ArsamTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.RemoteBadge
import com.example.ui.components.iconForKey
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamTheme

@Composable
fun ServicesScreen(
    catalog: CatalogPayload,
    initialCategoryId: String?,
    initialRemoteOnly: Boolean = false,
    onServiceClick: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val extra = ArsamTheme.colors
    var query by rememberSaveable { mutableStateOf("") }
    var remoteOnly by rememberSaveable(initialRemoteOnly) { mutableStateOf(initialRemoteOnly) }
    var selectedCategoryId by remember(initialCategoryId) {
        mutableStateOf(
            if (initialCategoryId == "all" || initialCategoryId.isNullOrBlank()) null
            else initialCategoryId
        )
    }

    var listVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { listVisible = true }

    val selectedCategory = remember(selectedCategoryId, catalog) {
        selectedCategoryId?.let { catalog.getCategoryById(it) }
    }

    val filtered = remember(query, selectedCategoryId, remoteOnly, catalog) {
        catalog.search(query, selectedCategoryId, remoteOnly)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        ArsamTopBar(
            title = selectedCategory?.titleFa ?: if (remoteOnly) "خدمات دورکاری آرسام" else "تمام خدمات کافی نت آرسام",
            subtitle = "${PersianUtils.toPersianDigits(filtered.size.toString())} خدمت • ${PersianUtils.toPersianDigits(filtered.count { it.isRemote }.toString())} مورد قابل انجام از راه دور",
            onBack = onBack,
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("جستجو با نام خدمت، مدرک یا سامانه...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ArsamBlue) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("services_search_input"),
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ArsamBlue,
                unfocusedBorderColor = extra.cardBorder,
                focusedContainerColor = extra.glassCard,
                unfocusedContainerColor = extra.glassCard,
            ),
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = remoteOnly,
                    onClick = { remoteOnly = !remoteOnly },
                    label = { Text("فقط دورکاری") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.HomeWork,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ArsamMint,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                    ),
                    modifier = Modifier.testTag("filter_chip_remote_only"),
                )
            }
            item {
                FilterChip(
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null },
                    label = { Text("همه (${PersianUtils.toPersianDigits(catalog.services.size.toString())})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ArsamBlue,
                        selectedLabelColor = Color.White,
                    ),
                    modifier = Modifier.testTag("filter_chip_all"),
                )
            }
            items(catalog.categories, key = { it.id }) { category ->
                FilterChip(
                    selected = selectedCategoryId == category.id,
                    onClick = { selectedCategoryId = category.id },
                    label = { Text(category.shortTitleFa) },
                    leadingIcon = {
                        Icon(
                            imageVector = iconForKey(category.iconKey),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = category.accentColor,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                    ),
                    modifier = Modifier.testTag("filter_chip_${category.id}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = extra.textSecondary,
                        modifier = Modifier.size(64.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "خدمتی با این مشخصات پیدا نشد",
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "فیلتر «فقط دورکاری» یا عبارت جستجو را تغییر دهید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(filtered, key = { _, it -> it.id }) { index, service ->
                    val cat = catalog.getCategoryById(service.categoryId)
                    AnimatedVisibility(
                        visible = listVisible,
                        enter = fadeIn() + slideInVertically { (index.coerceAtMost(8) * 14) + 18 },
                    ) {
                        ServiceListCard(
                            service = service,
                            category = cat,
                            onClick = { onServiceClick(service.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceListCard(
    service: DynamicService,
    category: DynamicCategory?,
    onClick: () -> Unit,
) {
    val extra = ArsamTheme.colors
    val accent = service.accentColor

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("service_card_${service.id}"),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accent.copy(alpha = if (extra.isDark) 0.24f else 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = iconForKey(service.iconKey.ifBlank { category?.iconKey ?: "doc" }),
                        contentDescription = category?.titleFa ?: service.titleFa,
                        tint = accent,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = service.titleFa,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = extra.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (!service.badgeTextFa.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accent.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = service.badgeTextFa,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = service.simpleTipFa,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = extra.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RemoteBadge(isRemote = service.isRemote)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = extra.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = service.turnaroundFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Assignment,
                            contentDescription = null,
                            tint = extra.textSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${PersianUtils.toPersianDigits(service.formFields.size.toString())} مورد",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textSecondary,
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArsamBlue.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ArsamBlue.copy(alpha = 0.2f)),
                ) {
                    Text(
                        text = PersianUtils.formatToman(service.feeToman),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ArsamBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}
