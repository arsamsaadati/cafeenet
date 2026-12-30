package com.example.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object MultiPagePdfHelper {
    /**
     * Generates a real multi-page A4 PDF locally on the user's phone with zero server uploads.
     * Supports compact compression, B&W high-clarity document mode, and security watermarking.
     */
    suspend fun buildMultiPagePdf(
        context: Context,
        title: String,
        imageUris: List<String>,
        highClarityBw: Boolean,
        compactSize: Boolean,
        watermarkText: String?,
    ): File? = withContext(Dispatchers.IO) {
        if (imageUris.isEmpty()) return@withContext null
        runCatching {
            val doc = PdfDocument()
            val pageW = 595
            val pageH = 842
            val margin = 28f
            val bgPaint = Paint().apply { color = Color.WHITE }

            imageUris.forEachIndexed { idx, uriStr ->
                val rawBmp = DocumentImageHelper.loadPreviewBitmap(context, uriStr) ?: return@forEachIndexed
                val scaledMax = if (compactSize) 1100 else 1500
                val ratio = minOf(
                    1f,
                    scaledMax.toFloat() / maxOf(rawBmp.width, rawBmp.height).coerceAtLeast(1),
                )
                val baseBmp = if (ratio < 1f) {
                    Bitmap.createScaledBitmap(
                        rawBmp,
                        (rawBmp.width * ratio).toInt().coerceAtLeast(1),
                        (rawBmp.height * ratio).toInt().coerceAtLeast(1),
                        true,
                    )
                } else {
                    rawBmp
                }

                val processed = DocumentImageHelper.applyAdjustments(
                    source = baseBmp,
                    rotationDegrees = 0f,
                    brightness = if (highClarityBw) 12f else 2f,
                    contrast = if (highClarityBw) 1.32f else 1.05f,
                    highClarityBw = highClarityBw,
                    watermarkText = watermarkText?.takeIf { it.isNotBlank() },
                    context = context,
                )

                val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, idx + 1).create()
                val page = doc.startPage(pageInfo)
                val canvas: Canvas = page.canvas
                canvas.drawRect(0f, 0f, pageW.toFloat(), pageH.toFloat(), bgPaint)

                val availW = pageW - margin * 2
                val availH = pageH - margin * 2 - 24f
                val fitScale = minOf(
                    availW / processed.width.coerceAtLeast(1),
                    availH / processed.height.coerceAtLeast(1),
                )
                val drawW = processed.width * fitScale
                val drawH = processed.height * fitScale
                val left = (pageW - drawW) / 2f
                val top = (pageH - 20f - drawH) / 2f

                canvas.drawBitmap(processed, null, RectF(left, top, left + drawW, top + drawH), null)

                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#6B7E9E")
                    textSize = 10f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    "کافی نت آرسام — صفحه ${idx + 1} از ${imageUris.size}",
                    pageW / 2f,
                    pageH - 12f,
                    footerPaint,
                )
                doc.finishPage(page)
            }

            if (doc.pages.isEmpty()) {
                doc.close()
                return@withContext null
            }

            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = title.replace(Regex("[^a-zA-Z0-9آ-ی_-]+"), "_").trim('_').ifBlank { "Madarek" }
            val outFile = File(dir, "Arsam_${safeName}_${System.currentTimeMillis() % 10000}.pdf")
            FileOutputStream(outFile).use { doc.writeTo(it) }
            doc.close()
            outFile
        }.getOrNull()
    }

    fun formatFileSize(bytes: Long): String {
        val kb = bytes / 1024.0
        return if (kb >= 1024.0) {
            PersianUtils.toPersianDigits(String.format("%.1f مگابایت", kb / 1024.0))
        } else {
            PersianUtils.toPersianDigits(String.format("%.0f کیلوبایت", kb.coerceAtLeast(1.0)))
        }
    }
}
