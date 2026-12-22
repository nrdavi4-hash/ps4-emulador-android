
package com.exemplo.ps4emu

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import kotlin.math.min

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        requestedOrientation =
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        setContentView(PS4Dashboard(this))
    }
}

class PS4Dashboard(private val activity: Activity) : View(activity) {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val names = arrayOf(
        "PlayStation Store",
        "What's New",
        "Jogos",
        "Biblioteca",
        "Capturas",
        "PlayStation Now",
        "Vídeos",
        "Galeria"
    )

    private val symbols = arrayOf(
        "PS", "✦", "▶", "▣", "▤", "▷", "▤", "▧"
    )

    private var selected = 1

    private val blue = Color.rgb(20, 48, 190)
    private val lightBlue = Color.rgb(80, 155, 255)
    private val white = Color.WHITE

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val sx = width / 1536f
        val sy = height / 849f
        val scale = min(sx, sy)

        canvas.save()
        canvas.scale(scale, scale)
        canvas.translate(
            (width / scale - 1536f) / 2f,
            (height / scale - 849f) / 2f
        )

        drawBackground(canvas)
        drawTopBar(canvas)
        drawTiles(canvas)
        drawController(canvas)

        canvas.restore()
    }

    private fun drawBackground(c: Canvas) {
        p.shader = LinearGradient(
            0f, 0f, 1200f, 849f,
            intArrayOf(
                Color.rgb(15, 32, 145),
                Color.rgb(24, 51, 185),
                Color.rgb(5, 18, 85)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, 1536f, 849f, p)
        p.shader = null

        p.color = Color.argb(45, 90, 145, 255)
        c.drawCircle(780f, 390f, 390f, p)

        p.shader = RadialGradient(
            760f, 390f, 480f,
            intArrayOf(
                Color.argb(65, 80, 145, 255),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, 1536f, 849f, p)
        p.shader = null

        p.color = Color.argb(20, 255, 255, 255)
        c.drawRect(0f, 0f, 1536f, 849f, p)
    }

    private fun text(
        c: Canvas,
        value: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ) {
        p.color = color
        p.textSize = size
        p.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        p.style = Paint.Style.FILL
        p.shader = null
        c.drawText(value, x, y, p)
    }

    private fun rounded(
        c: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radius: Float,
        color: Int
    ) {
        p.color = color
        p.shader = null
        p.style = Paint.Style.FILL
        c.drawRoundRect(left, top, right, bottom, radius, radius, p)
    }

    private fun drawTopBar(c: Canvas) {
        text(c, "✚", 65f, 88f, 42f, Color.rgb(255, 215, 40), true)
        text(c, "ⓘ", 145f, 87f, 38f)

        rounded(
            c, 665f, 52f, 715f, 101f, 13f,
            Color.argb(45, 255, 255, 255)
        )
        text(c, "▦", 677f, 87f, 30f)

        rounded(
            c, 727f, 48f, 777f, 98f, 12f,
            Color.rgb(230, 230, 255)
        )
        text(c, "H", 743f, 83f, 25f, blue, true)
        text(c, "Henry Bayle", 789f, 84f, 23f, white, true)

        text(c, "🏆", 1040f, 83f, 28f)
        text(c, "2", 1090f, 83f, 25f, white, true)

        text(c, "19:33", 1395f, 85f, 27f, white, true)

        p.color = Color.argb(35, 255, 255, 255)
        p.strokeWidth = 1f
        c.drawLine(45f, 125f, 1490f, 125f, p)
    }

    private fun drawTiles(c: Canvas) {
        val startX = 48f
        val normalY = 163f
        val normalW = 165f
        val normalH = 164f
        val spacing = 12f

        for (i in names.indices) {
            val x = startX + i * (normalW + spacing)

            if (i == selected) {
                drawSelectedTile(c, x, 155f, i)
            } else {
                drawNormalTile(c, x, normalY, i)
            }
        }

        val labelY = 474f
        text(c, names[selected], 510f, labelY, 46f, white)
        text(
            "Explore novidades, jogos e conteúdos do PlayStation.",
            512f, 525f, 19f,
            Color.rgb(205, 220, 255)
        )

        rounded(
            c, 510f, 555f, 760f, 610f, 22f,
            Color.argb(35, 255, 255, 255)
        )
        text(c, "ABRIR", 555f, 590f, 19f, white, true)
    }

    private fun drawNormalTile(c: Canvas, x: Float, y: Float, i: Int) {
        val w = 165f
        val h = 164f

        rounded(
            c, x, y, x + w, y + h, 8f,
            Color.argb(75, 5, 20, 95)
        )

        rounded(
            c, x + 2f, y + 2f, x + w - 2f, y + h - 2f, 7f,
            Color.argb(65, 65, 130, 255)
        )

        text(
            c, symbols[i], x + 53f, y + 94f,
            55f, Color.WHITE, true
        )

        text(
            c, names[i], x + 12f, y + h + 30f,
            15f, Color.rgb(220, 230, 255)
        )
    }

    private fun drawSelectedTile(c: Canvas, x: Float, y: Float, i: Int) {
        val w = 280f
        val h = 330f

        p.color = Color.argb(100, 0, 0, 0)
        p.setShadowLayer(28f, 0f, 10f, Color.BLACK)
        c.drawRoundRect(x, y, x + w, y + h, 8f, 8f, p)
        p.clearShadowLayer()

        rounded(
            c, x, y, x + w, y + h, 8f,
            Color.rgb(105, 150, 255)
        )

        rounded(
            c, x + 5f, y + 5f, x + w - 5f, y + h - 5f, 5f,
            Color.rgb(30, 68, 190)
        )

        p.color = Color.argb(45, 255, 255, 255)
        c.drawRect(x + 8f, y + 8f, x + w - 8f, y + 265f, p)

        text(
            c, symbols[i], x + 83f, y + 177f,
            95f, white, true
        )

        rounded(
            c, x + 8f, y + 267f, x + w - 8f, y + h - 8f,
            3f, Color.argb(45, 0, 0, 0)
        )

        text(c, "▼", x + 128f, y + 305f, 25f, white, true)
    }

    private fun drawController(c: Canvas) {
        val color = Color.argb(170, 170, 210, 255)

        // D-pad
        drawOutlineButton(c, 90f, 680f, 52f, color)
        drawOutlineButton(c, 90f, 770f, 52f, color)
        drawOutlineButton(c, 45f, 725f, 52f, color)
        drawOutlineButton(c, 135f, 725f, 52f, color)

        // Shoulder buttons
        text(c, "L2", 35f, 480f, 27f, color, true)
        text(c, "L1", 115f, 550f, 27f, color, true)
        text(c, "R2", 1430f, 480f, 27f, color, true)
        text(c, "R1", 1355f, 550f, 27f, color, true)

        // Action buttons
        drawOutlineButton(c, 1440f, 625f, 38f, color)
        drawOutlineButton(c, 1385f, 680f, 38f, color)
        drawOutlineButton(c, 1495f, 680f, 38f, color)
        drawOutlineButton(c, 1440f, 735f, 38f, color)

        text(c, "△", 1427f, 635f, 28f, color, true)
        text(c, "□", 1372f, 690f, 28f, color, true)
        text(c, "○", 1482f, 690f, 28f, color, true)
        text(c, "×", 1428f, 745f, 28f, color, true)
    }

    private fun drawOutlineButton(
        c: Canvas,
        x: Float,
        y: Float,
        radius: Float,
        color: Int
    ) {
        p.color = color
        p.style = Paint.Style.STROKE
        p.strokeWidth = 5f
        c.drawCircle(x, y, radius, p)
        p.style = Paint.Style.FILL
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val scale = min(width / 1536f, height / 849f)
            val offsetX = (width / scale - 1536f) / 2f
            val x = event.x / scale - offsetX

            val startX = 48f
            val tileWidth = 165f
            val spacing = 12f

            for (i in names.indices) {
                val left = startX + i * (tileWidth + spacing)
                val right = if (i == selected) left + 280f else left + tileWidth

                if (x in left..right) {
                    selected = i
                    invalidate()
                    Toast.makeText(
                        activity,
                        names[i],
                        Toast.LENGTH_SHORT
                    ).show()
                    return true
                }
            }
        }
        return true
    }
}
