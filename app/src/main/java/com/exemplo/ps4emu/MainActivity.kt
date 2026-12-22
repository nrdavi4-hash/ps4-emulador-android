package com.exemplo.ps4emu

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.view.WindowManager

class MainActivity : Activity() {

    private val games = listOf(
        "What's New",
        "Jogos",
        "Capturas",
        "Biblioteca",
        "PlayStation Store",
        "Vídeos",
        "Perfil"
    )

    private lateinit var gameTitle: TextView
    private lateinit var gameContainer: LinearLayout

    private var selected = 0

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation =
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        createInterface()
    }

    private fun createInterface() {

        val root = FrameLayout(this)

        val background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.rgb(20, 40, 180),
                Color.rgb(10, 15, 105),
                Color.rgb(0, 10, 65)
            )
        )

        root.background = background

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(30), dp(12), dp(30), dp(10))
        }

        // BARRA SUPERIOR

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        fun topText(text: String, size: Float): TextView {
            return TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(dp(12), 0, dp(12), 0)
            }
        }

        top.addView(topText("✚", 27f))
        top.addView(topText("ⓘ", 25f))

        val spacer = View(this)

        top.addView(
            spacer,
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        top.addView(topText("♟  Jogador", 16f))
        top.addView(topText("🏆 2", 17f))
        top.addView(topText("19:33", 17f))

        main.addView(
            top,
            LinearLayout.LayoutParams(
                -1,
                dp(65)
            )
        )

        // MENU HORIZONTAL

        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        gameContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        scroll.addView(gameContainer)

        games.forEachIndexed { index, name ->

            val tile = TextView(this).apply {
                text = when (index) {
                    0 -> "□\n△\n×  ○"
                    1 -> "🎮"
                    2 -> "▶"
                    3 -> "▱"
                    4 -> "▦"
                    5 -> "🎬"
                    else -> "▧"
                }

                gravity = Gravity.CENTER
                textSize = 32f
                setTextColor(Color.WHITE)

                background = GradientDrawable().apply {
                    setColor(
                        Color.argb(100, 20, 75, 210)
                    )
                    setStroke(
                        dp(1),
                        Color.argb(100, 255, 255, 255)
                    )
                }

                setOnClickListener {
                    selected = index
                    updateSelection(scroll)
                }
            }

            gameContainer.addView(
                tile,
                LinearLayout.LayoutParams(
                    dp(115),
                    dp(125)
                ).apply {
                    setMargins(dp(3), 0, dp(3), 0)
                }
            )
        }

        main.addView(
            scroll,
            LinearLayout.LayoutParams(
                -1,
                dp(190)
            )
        )

        // NOME DO JOGO SELECIONADO

        gameTitle = TextView(this).apply {
            text = games[selected]
            textSize = 27f
            setTextColor(Color.WHITE)
            setPadding(dp(8), dp(15), 0, 0)
        }

        main.addView(
            gameTitle,
            LinearLayout.LayoutParams(
                -1,
                dp(65)
            )
        )

        root.addView(
            main,
            FrameLayout.LayoutParams(-1, -1)
        )

        // CONTROLES VIRTUAIS

        val leftControls = TextView(this).apply {
            text = "L2       L1\n\n\n◀\n▲  ●  ▼"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            alpha = 0.65f
        }

        val rightControls = TextView(this).apply {
            text = "R2       R1\n\n\n△\n□  ○  ×"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            alpha = 0.65f
        }

        root.addView(
            leftControls,
            FrameLayout.LayoutParams(
                dp(115),
                dp(190),
                Gravity.BOTTOM or Gravity.START
            ).apply {
                setMargins(dp(5), 0, 0, dp(5))
            }
        )

        root.addView(
            rightControls,
            FrameLayout.LayoutParams(
                dp(115),
                dp(190),
                Gravity.BOTTOM or Gravity.END
            ).apply {
                setMargins(0, 0, dp(5), dp(5))
            }
        )

        setContentView(root)

        updateSelection(scroll)
    }

    private fun updateSelection(scroll: HorizontalScrollView) {

        gameTitle.text = games[selected]

        for (i in 0 until gameContainer.childCount) {

            val tile = gameContainer.getChildAt(i)

            if (i == selected) {
                tile.background = GradientDrawable().apply {
                    setColor(Color.rgb(45, 85, 190))
                    setStroke(dp(4), Color.WHITE)
                }

                tile.scaleX = 1.15f
                tile.scaleY = 1.15f

            } else {
                tile.background = GradientDrawable().apply {
                    setColor(Color.argb(100, 20, 75, 210))
                    setStroke(
                        dp(1),
                        Color.argb(100, 255, 255, 255)
                    )
                }

                tile.scaleX = 1f
                tile.scaleY = 1f
            }
        }

        val selectedView =
            gameContainer.getChildAt(selected)

        scroll.post {
            scroll.smoothScrollTo(
                selectedView.left - dp(100),
                0
            )
        }
    }
}
