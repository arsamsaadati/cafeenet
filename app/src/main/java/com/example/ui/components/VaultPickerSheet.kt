package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.PersianUtils
import com.example.data.local.DocumentVaultEntity
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultPickerSheet(
    documents: List<DocumentVaultEntity>,
    onDismiss: () -> Unit,
    onSelectDocument: (DocumentVaultEntity) -> Unit,
) {
    val extra = ArsamTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FolderShared, contentDescription = null, tint = ArsamBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "انتخاب سریع از کیف مدارک",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = extra.textPrimary,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "روی هر مدرک بزنید تا بدون نیاز به عکس‌گرفتن دوباره پیوست شود.",
                style = MaterialTheme.typography.bodySmall,
                color = extra.textSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (documents.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = extra.glassCard,
                    border = BorderStroke(1.dp, extra.cardBorder),
                ) {
                    Text(
                        text = "هنوز مدرکی در کیف مدارک شما ذخیره نشده است.\nمی‌توانید از بخش «حساب من ← کیف مدارک» مدارک پرتکرارتان را یک‌بار ذخیره کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(documents, key = { it.id }) { doc ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vault_picker_item_${doc.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = extra.glassCard,
                            border = BorderStroke(1.dp, extra.cardBorder),
                            onClick = { onSelectDocument(doc) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AsyncImage(
                                    model = Uri.parse(doc.imageUri),
                                    contentDescription = doc.titleFa,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = doc.titleFa,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = extra.textPrimary,
                                    )
                                    Text(
                                        text = "آخرین بروزرسانی: ${PersianUtils.formatTimestamp(doc.updatedAtMs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.textSecondary,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "انتخاب",
                                    tint = ArsamMint,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
