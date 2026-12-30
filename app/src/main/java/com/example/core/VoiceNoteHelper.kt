package com.example.core

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

data class RecordedVoiceClip(
    val path: String,
    val durationSec: Int,
)

class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L

    fun start(): Boolean {
        return runCatching {
            val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
            val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
            outputFile = file
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(64_000)
            mr.setAudioSamplingRate(22_050)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            startedAtMs = System.currentTimeMillis()
            true
        }.getOrDefault(false)
    }

    fun stop(): RecordedVoiceClip? {
        val mr = recorder ?: return null
        val file = outputFile
        val elapsedSec = (((System.currentTimeMillis() - startedAtMs) / 1000L).toInt()).coerceAtLeast(1)
        recorder = null
        return runCatching {
            mr.stop()
            mr.release()
            if (file != null && file.exists() && file.length() > 0L) {
                RecordedVoiceClip(file.absolutePath, elapsedSec)
            } else null
        }.getOrElse {
            runCatching { mr.release() }
            null
        }
    }

    fun cancel() {
        val mr = recorder
        recorder = null
        if (mr != null) {
            runCatching { mr.stop() }
            runCatching { mr.release() }
        }
        outputFile?.delete()
        outputFile = null
    }
}

class VoiceNotePlayer {
    private var player: MediaPlayer? = null
    var currentPath: String? = null
        private set

    fun toggle(path: String, onFinished: () -> Unit): Boolean {
        if (currentPath == path && player?.isPlaying == true) {
            stop()
            return false
        }
        stop()
        return runCatching {
            val mp = MediaPlayer().apply {
                setDataSource(path)
                prepare()
                setOnCompletionListener {
                    stop()
                    onFinished()
                }
                start()
            }
            player = mp
            currentPath = path
            true
        }.getOrDefault(false)
    }

    fun stop() {
        val mp = player
        player = null
        currentPath = null
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
    }
}
