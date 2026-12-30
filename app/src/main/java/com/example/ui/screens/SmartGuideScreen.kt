package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CatalogPayload
import com.example.data.model.ChatMessage
import com.example.ui.components.ArsamTopBar
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import com.example.ui.viewmodel.SmartGuideUiState

private val quickPrompts = listOf(
    "برای استعلام خلافی خودرو چه مدارکی لازمه؟",
    "ثبت‌نام ثنا دورکاری انجام می‌شه؟",
    "هزینه اظهارنامه مالیاتی چقدره؟",
    "برای گواهی سوء پیشینه چی لازمه؟",
    "چک صیادی چطور استعلام بگیرم؟",
)

@Composable
fun SmartGuideScreen(
    uiState: SmartGuideUiState,
    catalog: CatalogPayload,
    onSendMessage: (String) -> Unit,
    onOpenService: (String) -> Unit,
    onResetChat: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
) {
    val extra = ArsamTheme.colors
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size, uiState.streamingText) {
        val target = (uiState.messages.size + if (uiState.isLoading) 1 else 0).coerceAtLeast(1) - 1
        listState.animateScrollToItem(target)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding(),
    ) {
        ArsamTopBar(
            title = "راهنمای هوشمند آرسام",
            subtitle = "پاسخ ساده برای انتخاب خدمت و مدارک",
            onBack = onBack,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val previewRobot = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_smart_robot)
                    } else null
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, ArsamBlue.copy(alpha = 0.5f), CircleShape),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_smart_robot,
                            contentDescription = "ربات راهنمای هوشمند",
                            placeholder = previewRobot,
                            error = previewRobot,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    IconButton(
                        onClick = onResetChat,
                        modifier = Modifier.testTag("smart_guide_reset_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "شروع گفتگوی جدید",
                            tint = extra.textSecondary,
                        )
                    }
                }
            },
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = { onSendMessage(prompt) },
                    enabled = !uiState.isLoading,
                    label = { Text(prompt, style = MaterialTheme.typography.bodySmall, maxLines = 1) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ArsamBlue,
                            modifier = Modifier.size(15.dp),
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = extra.glassCard,
                        labelColor = extra.textPrimary,
                    ),
                    border = BorderStroke(1.dp, extra.cardBorder),
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(uiState.messages, key = { it.id }) { msg ->
                SmartChatBubble(
                    message = msg,
                    catalog = catalog,
                    onOpenService = onOpenService,
                )
            }

            if (uiState.isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = extra.glassCard,
                            border = BorderStroke(1.dp, extra.cardBorder),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                if (uiState.streamingText.isNotBlank()) {
                                    Text(
                                        text = uiState.streamingText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extra.textPrimary,
                                    )
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = ArsamBlue,
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "در حال بررسی بهترین پیشنهاد...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ArsamRose.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, ArsamRose.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = ArsamRose,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onDismissError) {
                                Text("بستن")
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = extra.bottomBarBg,
            border = BorderStroke(1.dp, extra.cardBorder),
            shadowElevation = 10.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("سوال خود را درباره خدمات کافی‌نت بپرسید...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("smart_guide_input"),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank() && !uiState.isLoading) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        }
                    ),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArsamBlue,
                        unfocusedBorderColor = extra.cardBorder,
                    ),
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() && !uiState.isLoading) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.testTag("smart_guide_send_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (uiState.isLoading) extra.cardBorder else ArsamBlue,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "ارسال پیام",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartChatBubble(
    message: ChatMessage,
    catalog: CatalogPayload,
    onOpenService: (String) -> Unit,
) {
    val extra = ArsamTheme.colors
    val suggested = remember(message.suggestedServiceId, catalog) {
        message.suggestedServiceId?.let { catalog.getServiceById(it) }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.Start else Alignment.End,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 4.dp else 18.dp,
                bottomEnd = if (message.isUser) 18.dp else 4.dp,
            ),
            color = if (message.isUser) ArsamBlue else extra.glassCard,
            border = if (message.isUser) null else BorderStroke(1.dp, extra.cardBorder),
            shadowElevation = if (message.isUser) 4.dp else 2.dp,
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (message.isUser) Color.White else extra.textPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }

        if (suggested != null && !message.isUser) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                onClick = { onOpenService(suggested.id) },
                shape = RoundedCornerShape(50),
                color = ArsamMint.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("smart_guide_suggested_${suggested.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ثبت سفارش: ${suggested.shortTitleFa}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ArsamMint,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = ArsamMint,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
