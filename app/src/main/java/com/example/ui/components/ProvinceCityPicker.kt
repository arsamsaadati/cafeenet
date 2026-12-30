package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.IranProvinces
import com.example.core.PersianUtils
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProvinceCityPicker(
    selectedProvince: String,
    selectedCity: String,
    onProvinceSelected: (province: String, defaultCity: String) -> Unit,
    onCitySelected: (city: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showProvinceSheet by remember { mutableStateOf(false) }
    var showCitySheet by remember { mutableStateOf(false) }

    val availableCities = remember(selectedProvince) {
        IranProvinces.citiesFor(selectedProvince)
    }

    if (showProvinceSheet) {
        SearchableListBottomSheet(
            title = "انتخاب استان",
            subtitle = "${PersianUtils.toPersianDigits(IranProvinces.provinceNames.size.toString())} استان ایران",
            placeholder = "نام استان را جستجو کنید (مثلاً تهران، فارس...)",
            items = IranProvinces.provinceNames,
            selectedItem = selectedProvince,
            icon = Icons.Rounded.Map,
            accent = ArsamBlue,
            onDismiss = { showProvinceSheet = false },
            onSelect = { prov ->
                val defaultCity = IranProvinces.citiesFor(prov).firstOrNull().orEmpty()
                onProvinceSelected(prov, defaultCity)
                showProvinceSheet = false
            },
        )
    }

    if (showCitySheet) {
        SearchableListBottomSheet(
            title = "انتخاب شهر",
            subtitle = "شهرهای استان $selectedProvince",
            placeholder = "نام شهر را جستجو کنید...",
            items = availableCities,
            selectedItem = selectedCity,
            icon = Icons.Rounded.LocationCity,
            accent = ArsamMint,
            onDismiss = { showCitySheet = false },
            onSelect = { city ->
                onCitySelected(city)
                showCitySheet = false
            },
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PickerFieldCard(
            label = "استان محل سکونت *",
            value = selectedProvince.ifBlank { "انتخاب استان..." },
            hasValue = selectedProvince.isNotBlank(),
            icon = Icons.Rounded.Map,
            accent = ArsamBlue,
            onClick = { showProvinceSheet = true },
            modifier = Modifier.testTag("province_picker_button"),
        )

        PickerFieldCard(
            label = "شهر محل سکونت *",
            value = selectedCity.ifBlank { "انتخاب شهر..." },
            hasValue = selectedCity.isNotBlank(),
            icon = Icons.Rounded.LocationCity,
            accent = ArsamMint,
            onClick = {
                if (selectedProvince.isBlank()) showProvinceSheet = true
                else showCitySheet = true
            },
            modifier = Modifier.testTag("city_picker_button"),
        )
    }
}

@Composable
private fun PickerFieldCard(
    label: String,
    value: String,
    hasValue: Boolean,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = ArsamTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (extra.isDark) Color(0xFF10203B) else Color(0xFFF6F9FF),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (hasValue) accent.copy(alpha = 0.45f) else extra.cardBorder,
        ),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = if (extra.isDark) 0.22f else 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSecondary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (hasValue) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (hasValue) extra.textPrimary else extra.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.12f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "باز کردن لیست",
                    tint = accent,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchableListBottomSheet(
    title: String,
    subtitle: String,
    placeholder: String,
    items: List<String>,
    selectedItem: String,
    icon: ImageVector,
    accent: Color,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val extra = ArsamTheme.colors
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, items) {
        val q = query.trim()
        if (q.isEmpty()) items else items.filter { it.contains(q, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (extra.isDark) Color(0xFF0D1B33) else Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = extra.textPrimary,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textSecondary,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = extra.textSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(placeholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = accent) },
                trailingIcon = {
                    AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = extra.cardBorder,
                    focusedContainerColor = if (extra.isDark) Color(0xFF132645) else Color(0xFFF3F7FE),
                    unfocusedContainerColor = if (extra.isDark) Color(0xFF132645) else Color(0xFFF3F7FE),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("location_search_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = extra.textSecondary,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "موردی با این نام پیدا نشد",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textSecondary,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                ) {
                    items(filtered, key = { it }) { item ->
                        val isSelected = item == selectedItem
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) accent.copy(alpha = 0.14f) else Color.Transparent
                                )
                                .clickable { onSelect(item) }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                ),
                                color = if (isSelected) accent else extra.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "انتخاب شده",
                                    tint = accent,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }
}
