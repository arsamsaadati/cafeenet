package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.PersianUtils
import com.example.core.RecordedVoiceClip
import com.example.core.VoiceNotePlayer
import com.example.core.VoiceNoteRecorder
import com.example.ui.theme.ArsamBlue
import com.example.ui.theme.ArsamMint
import com.example.ui.theme.ArsamRose
import com.example.ui.theme.ArsamTheme
import kotlinx.coroutines.delay

fun formatVoiceDuration(sec: Int): String {
    val safe = sec.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    val raw = "%02d:%02d".format(m, s)
    return PersianUtils.toPersianDigits(raw)
}

@Composable
fun VoiceRecorderBar(
    recordedClip: RecordedVoiceClip?,
    onClipRecorded: (RecordedVoiceClip) -> Unit,
    onClearClip: () -> Unit,
    modifier: Modifier = Modifier,
    compactIconOnly: Boolean = false,
) {
    val context = LocalContext.current
    val extra = ArsamTheme.colors
    val recorder = remember { VoiceNoteRecorder(context) }
    val player = remember { VoiceNotePlayer() }

    var isRecording by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var permissionDeniedMsg by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            if (isRecording) recorder.cancel()
            player.stop()
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            elapsedSec = 0
            while (isRecording) {
                delay(1000L)
                elapsedSec += 1
            }
        }
    }

    fun startRecordingNow() {
        permissionDeniedMsg = null
        player.stop()
        isPlaying = false
        val started = recorder.start()
        if (started) {
            isRecording = true
        } else {
            permissionDeniedMsg = "شروع ضبط صدا ناموفق بود. لطفاً دوباره امتحان کنید."
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startRecordingNow()
        } else {
            permissionDeniedMsg = "برای ضبط پیام صوتی، اجازه دسترسی به میکروفون لازم است."
        }
    }

    fun requestOrStart() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) startRecordingNow() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    if (compactIconOnly && !isRecording) {
        IconButton(
            onClick = { requestOrStart() },
            modifier = modifier
                .size(48.dp)
                .testTag("voice_record_compact_button"),
        ) {
            Surface(
                shape = CircleShape,
                color = ArsamMint.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.4f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "ضبط پیام صوتی",
                    tint = ArsamMint,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(20.dp),
                )
            }
        }
        return
    }

    val infinite = rememberInfiniteTransition(label = "voice_pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_alpha",
    )

    when {
        isRecording -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ArsamRose.copy(alpha = if (extra.isDark) 0.2f else 0.1f),
                border = BorderStroke(1.dp, ArsamRose.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .clip(CircleShape)
                            .background(ArsamRose),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "در حال ضبط... ${formatVoiceDuration(elapsedSec)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ArsamRose,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            isRecording = false
                            recorder.cancel()
                        },
                        modifier = Modifier.testTag("voice_record_cancel_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "لغو ضبط", tint = extra.textSecondary)
                    }
                    IconButton(
                        onClick = {
                            isRecording = false
                            val clip = recorder.stop()
                            if (clip != null) onClipRecorded(clip)
                        },
                        modifier = Modifier.testTag("voice_record_stop_button"),
                    ) {
                        Surface(shape = CircleShape, color = ArsamRose) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "پایان و ذخیره صدا",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        recordedClip != null -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ArsamMint.copy(alpha = if (extra.isDark) 0.18f else 0.12f),
                border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            val nowPlaying = player.toggle(recordedClip.path) { isPlaying = false }
                            isPlaying = nowPlaying
                        },
                        modifier = Modifier.testTag("voice_preview_play_button"),
                    ) {
                        Surface(shape = CircleShape, color = ArsamMint) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "توقف پخش" else "پخش ویس",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(20.dp),
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = ArsamMint,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "پیام صوتی ضمیمه شد (${formatVoiceDuration(recordedClip.durationSec)})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = extra.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            player.stop()
                            isPlaying = false
                            onClearClip()
                        },
                        modifier = Modifier.testTag("voice_preview_delete_button"),
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "حذف صدا", tint = ArsamRose)
                    }
                }
            }
        }

        else -> {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("voice_record_start_button"),
                shape = RoundedCornerShape(14.dp),
                color = ArsamMint.copy(alpha = if (extra.isDark) 0.14f else 0.1f),
                border = BorderStroke(1.dp, ArsamMint.copy(alpha = 0.4f)),
                onClick = { requestOrStart() },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = ArsamMint,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = permissionDeniedMsg ?: "ضبط توضیحات با صدا (به‌جای تایپ)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (permissionDeniedMsg != null) ArsamRose else extra.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceMessageBubbleContent(
    audioPath: String,
    durationSec: Int,
    isFromUser: Boolean,
    player: VoiceNotePlayer,
    currentlyPlayingPath: String?,
    onPlayingPathChanged: (String?) -> Unit,
) {
    val isPlaying = currentlyPlayingPath == audioPath
    val tint = if (isFromUser) Color.White else ArsamBlue
    val bg = if (isFromUser) Color.White.copy(alpha = 0.22f) else ArsamBlue.copy(alpha = 0.14f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 2.dp),
    ) {
        IconButton(
            onClick = {
                val started = player.toggle(audioPath) {
                    if (player.currentPath == null) onPlayingPathChanged(null)
                }
                onPlayingPathChanged(if (started) audioPath else null)
            },
            modifier = Modifier.testTag("voice_bubble_toggle"),
        ) {
            Surface(shape = CircleShape, color = bg) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "توقف صدا" else "پخش پیام صوتی",
                    tint = tint,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp),
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = tint.copy(alpha = 0.9f),
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = if (isPlaying) "در حال پخش..." else "پیام صوتی • ${formatVoiceDuration(durationSec)}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = tint,
        )
    }
}
