package com.example.reminder

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ShareCardGenerator {

    suspend fun shareDhikrAsLuxuryImage(
        context: Context,
        title: String,
        dhikrText: String,
        virtue: String,
        source: String
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val width = 1080
            val paddingX = 96f

            val ibmTypeface = runCatching {
                ResourcesCompat.getFont(context, R.font.ibm_plex_sans_arabic)
            }.getOrNull() ?: Typeface.DEFAULT

            val amiriTypeface = runCatching {
                ResourcesCompat.getFont(context, R.font.amiri)
            }.getOrNull() ?: ibmTypeface

            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#30D158")
                textSize = 36f
                typeface = Typeface.create(ibmTypeface, Typeface.BOLD)
            }

            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F5F5F7")
                textSize = 50f
                typeface = amiriTypeface
            }

            val virtuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#A1A1A6")
                textSize = 31f
                typeface = ibmTypeface
            }

            val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#8E8E93")
                textSize = 28f
                typeface = Typeface.create(ibmTypeface, Typeface.BOLD)
            }

            val contentWidth = (width - paddingX * 2 - 110f).toInt()

            val bodyLayout = StaticLayout.Builder
                .obtain(dhikrText, 0, dhikrText.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(16f, 1.38f)
                .setIncludePad(true)
                .build()

            val virtueCombined = buildString {
                if (virtue.isNotBlank()) append(virtue)
                if (source.isNotBlank()) {
                    if (isNotEmpty()) append("\n")
                    append("المصدر: ").append(source)
                }
            }

            val virtueLayout = if (virtueCombined.isNotBlank()) {
                StaticLayout.Builder
                    .obtain(virtueCombined, 0, virtueCombined.length, virtuePaint, contentWidth)
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(10f, 1.25f)
                    .setIncludePad(true)
                    .build()
            } else null

            val cardInnerHeight = 160f + bodyLayout.height + (virtueLayout?.height ?: 0) + 180f
            val height = (cardInnerHeight + 220f).toInt().coerceAtLeast(1080)

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // 1. Deep Apple OLED background
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(
                        Color.parseColor("#050506"),
                        Color.parseColor("#101114"),
                        Color.parseColor("#060608")
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            // 2.Elevated luxury iOS card container
            val cardRect = RectF(72f, 88f, width - 72f, height - 88f)
            val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1C1C1E")
            }
            canvas.drawRoundRect(cardRect, 64f, 64f, cardFillPaint)

            val cardStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.2f
                color = Color.parseColor("#2E2E32")
            }
            canvas.drawRoundRect(cardRect, 64f, 64f, cardStrokePaint)

            // 3. Top pill badge (Category / Title)
            val titleWidth = titlePaint.measureText(title)
            val pillRect = RectF(
                width / 2f - titleWidth / 2f - 42f,
                cardRect.top + 56f,
                width / 2f + titleWidth / 2f + 42f,
                cardRect.top + 130f
            )
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E30D158")
            }
            canvas.drawRoundRect(pillRect, 37f, 37f, pillPaint)
            canvas.drawText(
                title,
                width / 2f - titleWidth / 2f,
                pillRect.centerY() + 13f,
                titlePaint
            )

            // 4. Main Vocalized Dhikr Body
            val textStartX = (width - contentWidth) / 2f
            val bodyTopY = pillRect.bottom + 56f
            canvas.save()
            canvas.translate(textStartX, bodyTopY)
            bodyLayout.draw(canvas)
            canvas.restore()

            var nextY = bodyTopY + bodyLayout.height + 44f

            // 5. Hairline separator + Virtue & Source
            if (virtueLayout != null) {
                val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#2C2C2E")
                    strokeWidth = 2f
                }
                canvas.drawLine(width * 0.25f, nextY, width * 0.75f, nextY, dividerPaint)
                nextY += 34f

                canvas.save()
                canvas.translate(textStartX, nextY)
                virtueLayout.draw(canvas)
                canvas.restore()
            }

            // 6. Signature Footer: ذَكِّر
            val signature = "تطبيق ذَكِّر • ألا بذكر الله تطمئن القلوب"
            val sigWidth = footerPaint.measureText(signature)
            canvas.drawText(
                signature,
                width / 2f - sigWidth / 2f,
                cardRect.bottom - 52f,
                footerPaint
            )

            // 7. Save to cache and share via FileProvider
            val dir = File(context.cacheDir, "shared_cards").apply {
                if (!exists()) mkdirs()
            }
            val outFile = File(dir, "dhikr_card_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )

            val shareText = buildString {
                append(dhikrText)
                if (virtue.isNotBlank()) append("\n\n").append(virtue)
                append("\n— عبر تطبيق ذَكِّر")
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "مشاركة بطاقة الذكر").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    fun shareDhikrAsText(
        context: Context,
        title: String,
        dhikrText: String,
        virtue: String,
        source: String
    ) {
        runCatching {
            val content = buildString {
                append("❖ ").append(title).append("\n\n")
                append(dhikrText).append("\n")
                if (virtue.isNotBlank()) append("\n• الفضل: ").append(virtue)
                if (source.isNotBlank()) append("\n• المصدر: ").append(source)
                append("\n\n— تطبيق ذَكِّر")
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, content)
            }
            val chooser = Intent.createChooser(intent, "مشاركة نص الذكر").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
