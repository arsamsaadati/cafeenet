package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.OrderEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object OrderReceiptPdfHelper {
    suspend fun generateOrderPdf(context: Context, order: OrderEntity, userFullName: String): File? =
        withContext(Dispatchers.IO) {
            runCatching {
                val doc = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 points
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas

                val font: Typeface = ResourcesCompat.getFont(context, R.font.vazirmatn) ?: Typeface.DEFAULT

                // Header banner
                val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1668F3") }
                canvas.drawRoundRect(RectF(28f, 28f, 567f, 128f), 20f, 20f, headerPaint)

                val whiteTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 24f
                    typeface = Typeface.create(font, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                }
                val whiteSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#DCEBFF")
                    textSize = 13f
                    typeface = font
                    textAlign = Paint.Align.RIGHT
                }
                canvas.drawText("کافی نت آرسام — رسید و فایل تحویل سفارش", 542f, 70f, whiteTitle)
                canvas.drawText("کد پیگیری: ${order.trackingCode}  |  تاریخ: ${PersianUtils.formatTimestamp(order.createdAtMs)}", 542f, 102f, whiteSub)

                // Body card
                val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5F8FF") }
                val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#CFE0FF")
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f
                }
                val bodyRect = RectF(28f, 150f, 567f, 748f)
                canvas.drawRoundRect(bodyRect, 18f, 18f, cardBg)
                canvas.drawRoundRect(bodyRect, 18f, 18f, cardStroke)

                val summaryText = buildString {
                    appendLine("عنوان خدمت: ${order.serviceTitle}")
                    if (userFullName.isNotBlank()) appendLine("نام متقاضی: $userFullName")
                    appendLine("شماره تماس: ${PersianUtils.toPersianDigits(order.userPhone)}")
                    appendLine("وضعیت سفارش: ${if (order.deliverableReady) "تکمیل و آماده تحویل" else order.statusCode}")
                    appendLine("--------------------------------------------")
                    appendLine("مبلغ پایه خدمت: ${PersianUtils.formatToman(order.feeToman)}")
                    if (order.discountToman > 0L) {
                        appendLine("تخفیف (${order.promoCode ?: "ویژه"}): ${PersianUtils.formatToman(order.discountToman)}")
                    }
                    val payable = (order.feeToman - order.discountToman).coerceAtLeast(0L)
                    appendLine("مبلغ نهایی قابل پرداخت: ${PersianUtils.formatToman(payable)}")
                    appendLine("پرداخت‌شده: ${PersianUtils.formatToman(order.paidAmountToman)}")
                    appendLine("مانده حساب: ${PersianUtils.formatToman(order.remainingAmountToman)}")
                    appendLine("--------------------------------------------")
                    if (!order.deliverableTitle.isNullOrBlank()) {
                        appendLine("نتیجه / فایل نهایی: ${order.deliverableTitle}")
                    }
                    if (!order.deliverableSummary.isNullOrBlank()) {
                        appendLine(order.deliverableSummary)
                    }
                    if (order.notes.isNotBlank()) {
                        appendLine()
                        appendLine("جزئیات و اطلاعات ثبت‌شده:")
                        appendLine(order.notes)
                    }
                }

                val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#0F2448")
                    textSize = 13.5f
                    typeface = font
                }
                val layout = StaticLayout.Builder
                    .obtain(summaryText, 0, summaryText.length, textPaint, 490)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(6f, 1.25f)
                    .build()

                canvas.save()
                canvas.translate(52f, 178f)
                layout.draw(canvas)
                canvas.restore()

                // Footer
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#6B7E9E")
                    textSize = 11f
                    typeface = font
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    "دفتر خدمات اینترنتی مستقل کافی نت آرسام — این سند به‌صورت خودکار در اپلیکیشن تولید شده است.",
                    297f,
                    795f,
                    footerPaint,
                )

                doc.finishPage(page)
                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                val file = File(dir, "Arsam_${order.trackingCode}.pdf")
                FileOutputStream(file).use { doc.writeTo(it) }
                doc.close()
                file
            }.getOrNull()
        }

    fun buildShareIntent(context: Context, pdfFile: File, trackingCode: String): Intent {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile,
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "رسید و فایل نهایی سفارش $trackingCode")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    suspend fun writePdfToUri(context: Context, pdfFile: File, targetUri: Uri): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openOutputStream(targetUri)?.use { out ->
                    pdfFile.inputStream().use { inp -> inp.copyTo(out) }
                }
                true
            }.getOrDefault(false)
        }
}
