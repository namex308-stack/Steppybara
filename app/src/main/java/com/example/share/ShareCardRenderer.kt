package com.example.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withRotation
import androidx.core.graphics.withTranslation
import androidx.compose.ui.graphics.toArgb
import com.example.R
import com.example.core.Accessories
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.StepEngine
import com.example.ui.components.CapyDrawableMapper
import com.example.ui.theme.SteppyColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ShareCardRenderer {
    const val CARD_WIDTH = 1080
    const val CARD_HEIGHT = 1350

    suspend fun renderAndShare(
        context: Context,
        language: AppLanguage,
        petName: String,
        steps: Int,
        stageTitle: String,
        headline: String,
        tagline: String,
        pose: CapyPose,
        accessoryKey: String = Accessories.KEY_NONE
    ) {
        val file = withContext(Dispatchers.IO) {
            val bitmap = renderBitmap(
                context = context,
                language = language,
                petName = petName,
                steps = steps,
                stageTitle = stageTitle,
                headline = headline,
                tagline = tagline,
                pose = pose,
                accessoryKey = accessoryKey
            )
            val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
            val outFile = File(dir, "steppybara_moment.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
            }
            bitmap.recycle()
            outFile
        }

        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, headline)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, null).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    internal fun renderBitmap(
        context: Context,
        language: AppLanguage,
        petName: String,
        steps: Int,
        stageTitle: String,
        headline: String,
        tagline: String,
        pose: CapyPose,
        accessoryKey: String = Accessories.KEY_NONE
    ): Bitmap {
        val bitmap = createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Warm sunlit ivory background matching SteppyColors.Cream (#FAF6EE)
        canvas.drawColor(SteppyColors.Cream.toArgb())

        // Subtle warm golden glow behind character
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                CARD_WIDTH / 2f,
                530f,
                420f,
                intArrayOf(SteppyColors.CardWhite.toArgb(), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(CARD_WIDTH / 2f, 530f, 420f, glowPaint)

        // Subtle outer border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SteppyColors.CreamDeep.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(42f, 42f, CARD_WIDTH - 42f, CARD_HEIGHT - 42f), 48f, 48f, borderPaint)

        val displayFontRes = if (language == AppLanguage.AR) R.font.cairo else R.font.outfit
        val bodyFontRes = if (language == AppLanguage.AR) R.font.ibm_plex_sans_arabic else R.font.plus_jakarta_sans
        val baseTypeface = runCatching { ResourcesCompat.getFont(context, bodyFontRes) }.getOrNull()
            ?: Typeface.SANS_SERIF
        val displayTypeface = runCatching { ResourcesCompat.getFont(context, displayFontRes) }.getOrNull()
            ?: baseTypeface
        val boldTypeface = Typeface.create(displayTypeface, Typeface.BOLD)
        val textDir = if (language.isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.LTR

        // Top wordmark
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SteppyColors.Gold.toArgb()
            textSize = 36f
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.16f
        }
        canvas.drawText("STEPPYBARA", CARD_WIDTH / 2f, 128f, brandPaint)

        // Soft shadow under capybara
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SteppyColors.Shadow.toArgb()
        }
        canvas.drawOval(RectF(330f, 755f, 750f, 808f), shadowPaint)

        // Capybara drawable blended cleanly using feathered offscreen layer + Multiply
        val drawableRes = CapyDrawableMapper.drawableFor(pose)
        val rawCapy = BitmapFactory.decodeResource(context.resources, drawableRes)
        if (rawCapy != null) {
            val size = 560
            val left = (CARD_WIDTH - size) / 2f
            val top = 215f
            val capyLayer = createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val layerCanvas = Canvas(capyLayer)
            val src = Rect(0, 0, rawCapy.width, rawCapy.height)
            val dst = RectF(0f, 0f, size.toFloat(), size.toFloat())
            layerCanvas.drawBitmap(rawCapy, src, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))

            val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
                shader = RadialGradient(
                    size / 2f,
                    size / 2f,
                    size / 2f,
                    intArrayOf(Color.BLACK, Color.BLACK, Color.TRANSPARENT),
                    floatArrayOf(0f, 0.78f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            layerCanvas.drawRect(dst, maskPaint)

            val blendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
            }
            canvas.drawBitmap(capyLayer, left, top, blendPaint)
            capyLayer.recycle()
            rawCapy.recycle()

            drawAccessory(
                canvas = canvas,
                accessoryKey = accessoryKey,
                left = left,
                top = top,
                w = size.toFloat(),
                h = size.toFloat()
            )
        }

        // Big step numeral
        val numberPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SteppyColors.Ink.toArgb()
            textSize = 132f
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(StepEngine.formatNumber(steps), CARD_WIDTH / 2f, 945f, numberPaint)

        // BiDi-safe wrapped headline via StaticLayout (fixes mixed Arabic + Western digit ordering)
        val headlinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SteppyColors.Ink.toArgb()
            textSize = 38f
            typeface = baseTypeface
        }
        val headlineLayout = StaticLayout.Builder
            .obtain(headline, 0, headline.length, headlinePaint, CARD_WIDTH - 180)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(textDir)
            .setMaxLines(2)
            .build()
        val headlineTop = 980f
        canvas.withTranslation(90f, headlineTop) {
            headlineLayout.draw(this)
        }

        // Pill badge: pet name + stage title
        val pillText = "$petName · $stageTitle"
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SteppyColors.Pill.toArgb() }
        val pillTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SteppyColors.PillContent.toArgb()
            textSize = 32f
            typeface = boldTypeface
        }
        val textWidth = pillTextPaint.measureText(pillText)
        val pillWidth = (textWidth + 96f).coerceIn(280f, CARD_WIDTH - 140f)
        val pillTop = headlineTop + headlineLayout.height + 28f
        val pillRect = RectF(
            (CARD_WIDTH - pillWidth) / 2f,
            pillTop,
            (CARD_WIDTH + pillWidth) / 2f,
            pillTop + 76f
        )
        canvas.drawRoundRect(pillRect, 999f, 999f, pillPaint)
        val pillLayout = StaticLayout.Builder
            .obtain(pillText, 0, pillText.length, pillTextPaint, pillWidth.toInt() - 24)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(textDir)
            .setMaxLines(1)
            .build()
        canvas.withTranslation(pillRect.left + 12f, pillTop + (76f - pillLayout.height) / 2f) {
            pillLayout.draw(this)
        }

        // BiDi-safe tagline footer
        val taglinePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SteppyColors.Muted.toArgb()
            textSize = 28f
            typeface = baseTypeface
        }
        val taglineLayout = StaticLayout.Builder
            .obtain(tagline, 0, tagline.length, taglinePaint, CARD_WIDTH - 180)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(textDir)
            .setMaxLines(1)
            .build()
        canvas.withTranslation(90f, 1245f) {
            taglineLayout.draw(this)
        }

        return bitmap
    }

    private fun drawAccessory(
        canvas: Canvas,
        accessoryKey: String,
        left: Float,
        top: Float,
        w: Float,
        h: Float
    ) {
        if (accessoryKey == Accessories.KEY_NONE || accessoryKey.isBlank()) return
        val cx = left + w * 0.50f
        val headTopY = top + h * 0.16f

        when (accessoryKey) {
            Accessories.KEY_SPROUT -> {
                val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#4C9A5F")
                    style = Paint.Style.STROKE
                    strokeWidth = w * 0.022f
                    strokeCap = Paint.Cap.ROUND
                }
                val stemPath = Path().apply {
                    moveTo(cx, headTopY + h * 0.05f)
                    quadTo(cx, headTopY - h * 0.02f, cx, headTopY - h * 0.055f)
                }
                canvas.drawPath(stemPath, stemPaint)
                val leafLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#6AB878") }
                canvas.withRotation(-28f, cx - w * 0.04f, headTopY - h * 0.045f) {
                    drawOval(
                        RectF(
                            cx - w * 0.095f,
                            headTopY - h * 0.072f,
                            cx - w * 0.005f,
                            headTopY - h * 0.024f
                        ),
                        leafLeft
                    )
                }
                val leafRight = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4C9A5F") }
                canvas.withRotation(24f, cx + w * 0.04f, headTopY - h * 0.05f) {
                    drawOval(
                        RectF(
                            cx + w * 0.005f,
                            headTopY - h * 0.078f,
                            cx + w * 0.093f,
                            headTopY - h * 0.032f
                        ),
                        leafRight
                    )
                }
            }

            Accessories.KEY_YUZU -> {
                val oy = headTopY - h * 0.005f
                val r = w * 0.078f
                val yuzuPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cx - r * 0.3f,
                        oy - r * 0.3f,
                        r * 1.6f,
                        Color.parseColor("#FFB74D"),
                        Color.parseColor("#F57C00"),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(cx, oy, r, yuzuPaint)
                val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#5D4037")
                    strokeWidth = w * 0.014f
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(cx, oy - r * 0.85f, cx + r * 0.1f, oy - r * 1.25f, stemPaint)
                val leafPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4C9A5F") }
                canvas.withRotation(-20f, cx - r * 0.35f, oy - r * 1.05f) {
                    drawOval(
                        RectF(
                            cx - r * 0.95f,
                            oy - r * 1.28f,
                            cx - r * 0.10f,
                            oy - r * 0.84f
                        ),
                        leafPaint
                    )
                }
            }

            Accessories.KEY_BLOSSOM -> {
                val fx = cx + w * 0.10f
                val fy = headTopY + h * 0.02f
                val petalR = w * 0.036f
                val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFBF2") }
                repeat(5) { i ->
                    val angle = i * (2f * PI.toFloat() / 5f)
                    val px = fx + cos(angle) * petalR * 1.05f
                    val py = fy + sin(angle) * petalR * 1.05f
                    canvas.drawCircle(px, py, petalR, petalPaint)
                }
                val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E5B54D") }
                canvas.drawCircle(fx, fy, petalR * 0.72f, centerPaint)
            }

            Accessories.KEY_SCARF -> {
                val ribbonY = top + h * 0.68f
                val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CC4C9A5F") }
                canvas.drawRoundRect(
                    RectF(cx - w * 0.16f, ribbonY, cx + w * 0.16f, ribbonY + h * 0.048f),
                    99f,
                    99f,
                    mainPaint
                )
                val tailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#3A7B4A") }
                canvas.drawRoundRect(
                    RectF(cx + w * 0.08f, ribbonY + h * 0.02f, cx + w * 0.145f, ribbonY + h * 0.115f),
                    14f,
                    14f,
                    tailPaint
                )
                val trimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F4EAD2") }
                canvas.drawRoundRect(
                    RectF(cx + w * 0.08f, ribbonY + h * 0.095f, cx + w * 0.145f, ribbonY + h * 0.109f),
                    8f,
                    8f,
                    trimPaint
                )
            }

            Accessories.KEY_HALO -> {
                val haloY = headTopY - h * 0.055f
                val glowStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#40A8873A")
                    style = Paint.Style.STROKE
                    strokeWidth = w * 0.042f
                }
                canvas.drawOval(
                    RectF(cx - w * 0.18f, haloY - h * 0.018f, cx + w * 0.18f, haloY + h * 0.057f),
                    glowStroke
                )
                val ringStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#E5BE5B")
                    style = Paint.Style.STROKE
                    strokeWidth = w * 0.02f
                }
                canvas.drawOval(
                    RectF(cx - w * 0.17f, haloY - h * 0.01f, cx + w * 0.17f, haloY + h * 0.05f),
                    ringStroke
                )
            }

            Accessories.KEY_STARS -> {
                val spots = listOf(
                    Triple(cx - w * 0.26f, headTopY + h * 0.02f, w * 0.042f),
                    Triple(cx + w * 0.28f, headTopY + h * 0.06f, w * 0.036f),
                    Triple(cx, headTopY - h * 0.045f, w * 0.048f)
                )
                val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E5B54D") }
                spots.forEach { (sx, sy, r) ->
                    val inner = r * 0.3f
                    val path = Path().apply {
                        moveTo(sx, sy - r)
                        lineTo(sx + inner, sy - inner)
                        lineTo(sx + r, sy)
                        lineTo(sx + inner, sy + inner)
                        lineTo(sx, sy + r)
                        lineTo(sx - inner, sy + inner)
                        lineTo(sx - r, sy)
                        lineTo(sx - inner, sy - inner)
                        close()
                    }
                    canvas.drawPath(path, starPaint)
                }
            }

            Accessories.KEY_CROWN -> {
                val baseY = headTopY + h * 0.01f
                val leftX = cx - w * 0.145f
                val rightX = cx + w * 0.145f
                val crownPath = Path().apply {
                    moveTo(leftX, baseY)
                    lineTo(leftX - w * 0.02f, baseY - h * 0.105f)
                    lineTo(cx - w * 0.06f, baseY - h * 0.055f)
                    lineTo(cx, baseY - h * 0.13f)
                    lineTo(cx + w * 0.06f, baseY - h * 0.055f)
                    lineTo(rightX + w * 0.02f, baseY - h * 0.105f)
                    lineTo(rightX, baseY)
                    close()
                }
                val crownFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        cx,
                        baseY - h * 0.13f,
                        cx,
                        baseY,
                        Color.parseColor("#F3D477"),
                        Color.parseColor("#A8873A"),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawPath(crownPath, crownFill)
                val crownStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#8C6E28")
                    style = Paint.Style.STROKE
                    strokeWidth = w * 0.012f
                }
                canvas.drawPath(crownPath, crownStroke)
                val pearlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFCF2") }
                canvas.drawCircle(cx, baseY - h * 0.13f, w * 0.017f, pearlPaint)
                canvas.drawCircle(leftX - w * 0.02f, baseY - h * 0.105f, w * 0.013f, pearlPaint)
                canvas.drawCircle(rightX + w * 0.02f, baseY - h * 0.105f, w * 0.013f, pearlPaint)
            }
        }
    }
}
