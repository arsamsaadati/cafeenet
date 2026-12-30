package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object DocumentImageHelper {
    private const val MAX_DIM = 1600

    suspend fun loadPreviewBitmap(context: Context, uriString: String): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val uri = Uri.parse(uriString)
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
                var sample = 1
                while (opts.outWidth / sample > MAX_DIM || opts.outHeight / sample > MAX_DIM) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                }
            }.getOrNull()
        }

    fun applyAdjustments(
        source: Bitmap,
        rotationDegrees: Float,
        brightness: Float, // -60f .. +60f
        contrast: Float,   // 0.7f .. 1.6f
        highClarityBw: Boolean,
        watermarkText: String? = null,
        context: Context? = null,
    ): Bitmap {
        val rotated = if (rotationDegrees % 360f != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } else {
            source
        }

        val out = Bitmap.createBitmap(rotated.width, rotated.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val cm = ColorMatrix()
        if (highClarityBw) {
            cm.setSaturation(0f)
        }
        val t = (-.5f * contrast + .5f) * 255f + brightness
        val adjust = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, t,
                0f, contrast, 0f, 0f, t,
                0f, 0f, contrast, 0f, t,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        cm.postConcat(adjust)
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(rotated, 0f, 0f, paint)

        // Optional diagonal security watermark to protect ID cards against misuse
        if (!watermarkText.isNullOrBlank()) {
            val wmTypeface = context?.let {
                runCatching {
                    androidx.core.content.res.ResourcesCompat.getFont(it, com.example.R.font.vazirmatn)
                }.getOrNull()
            } ?: android.graphics.Typeface.DEFAULT_BOLD
            val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.argb(115, 22, 60, 150)
                textSize = (minOf(out.width, out.height) * 0.048f).coerceIn(18f, 54f)
                typeface = android.graphics.Typeface.create(wmTypeface, android.graphics.Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val shadowPaint = Paint(wmPaint).apply {
                color = android.graphics.Color.argb(95, 255, 255, 255)
            }
            canvas.save()
            canvas.rotate(-26f, out.width / 2f, out.height / 2f)
            val stepY = (out.height * 0.24f).coerceAtLeast(90f)
            var y = -out.height * 0.3f
            while (y < out.height * 1.4f) {
                canvas.drawText(watermarkText, out.width / 2f + 2f, y + 2f, shadowPaint)
                canvas.drawText(watermarkText, out.width / 2f, y, wmPaint)
                y += stepY
            }
            canvas.restore()
        }
        return out
    }

    suspend fun saveBitmapToVault(context: Context, bitmap: Bitmap, prefix: String = "doc"): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "vault").apply { mkdirs() }
                val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                Uri.fromFile(file).toString()
            }.getOrNull()
        }

    suspend fun copyUriToVault(context: Context, uriString: String, prefix: String = "doc"): String? =
        withContext(Dispatchers.IO) {
            val bmp = loadPreviewBitmap(context, uriString) ?: return@withContext uriString
            saveBitmapToVault(context, bmp, prefix) ?: uriString
        }
}
