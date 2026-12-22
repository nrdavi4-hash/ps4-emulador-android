package com.exemplo.ps4emu

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.pm.ActivityInfo

class MainActivity : Activity() {

private val games = mutableListOf(
    "What's New",
    "Jogos",
    "Capturas",
    "Biblioteca",
    "PlayStation Store",
    "Vídeos",
    "Galeria"
)

private var selectedIndex = 0

private lateinit var gameTitle: TextView
private lateinit var gameContainer: LinearLayout
private lateinit var scrollView: HorizontalScrollView

private fun dp(value: Int): Int {
    return (value * resources.displayMetrics.density).toInt()
}

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

    window.addFlags(
        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
    )

    window.decorView.systemUiVisibility =
        View.SYSTEM_UI_FLAG_FULLSCREEN or
        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

    createInterface()
}

private fun createInterface() {

    val root = FrameLayout(this)

    val background = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(
            Color.rgb(35, 65, 205),
            Color.rgb(15, 35, 145),
            Color.rgb(0, 10, 75)
        )
    )

    root.background = background

    val main = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(30), dp(10), dp(30), dp(10))
    }

    // BARRA SUPERIOR

    val topBar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    topBar.addView(createTopItem("✚", 27f))
    topBar.addView(createTopItem("ⓘ", 25f))

    val spacer = View(this)

    topBar.addView(
        spacer,
        LinearLayout.LayoutParams(0, dp(1), 1f)
    )

    topBar.addView(createTopItem("♟ Jogador", 16f))
    topBar.addView(createTopItem("🏆 2", 17f))
    topBar.addView(createTopItem("19:33", 17f))

    main.addView(
        topBar,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(65)
        )
    )

    // MENU HORIZONTAL

    scrollView = HorizontalScrollView(this).apply {
        isHorizontalScrollBarEnabled = false
        clipToPadding = false
        overScrollMode = View.OVER_SCROLL_NEVER
    }

    gameContainer = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    scrollView.addView(gameContainer)

    createGameTiles()

    main.addView(
        scrollView,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(190)
        )
    )

    // NOME DO JOGO

    gameTitle = TextView(this).apply {
        textSize = 28f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT
        setPadding(dp(8), dp(15), 0, 0)
    }

    main.addView(
        gameTitle,
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(65)
        )
    )

    root.addView(
        main,
        FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
    )

    // CONTROLES ESQUERDOS

    val leftControls = TextView(this).apply {
        text = "L2       L1\n\n\n    ▲\n◀     ▼     ▶"
        textSize = 19f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        alpha = 0.65f
    }

    root.addView(
        leftControls,
        FrameLayout.LayoutParams(
            dp(150),
            dp(180),
            Gravity.BOTTOM or Gravity.START
        )
    )

    // CONTROLES DIREITOS

    val rightControls = TextView(this).apply {
        text = "R2       R1\n\n\n    △\n□     ○     ×"
        textSize = 19f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        alpha = 0.65f
    }

    root.addView(
        rightControls,
        FrameLayout.LayoutParams(
            dp(150),
            dp(180),
            Gravity.BOTTOM or Gravity.END
        )
    )

    setContentView(root)

    updateSelection()
}

private fun createTopItem(
    text: String,
    size: Float
): TextView {

    return TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(Color.WHITE)
        setPadding(dp(12), 0, dp(12), 0)
        gravity = Gravity.CENTER
    }
}

private fun createGameTiles() {

    gameContainer.removeAllViews()

    val icons = listOf(
        "□\n△\n× ○",
        "🎮",
        "▶",
        "▱",
        "▦",
        "🎬",
        "▧"
    )

    games.forEachIndexed { index, name ->

        val tile = TextView(this).apply {

            text = icons[index % icons.size]

            textSize = if (index == selectedIndex) {
                35f
            } else {
                30f
            }

            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            isFocusable = true
            isClickable = true

            setOnClickListener {
                selectedIndex = index
                updateSelection()
            }
        }

        gameContainer.addView(
            tile,
            LinearLayout.LayoutParams(
                dp(115),
                dp(125)
            ).apply {
                setMargins(dp(4), dp(5), dp(4), dp(5))
            }
        )
    }
}

private fun updateSelection() {

    if (games.isEmpty()) return

    gameTitle.text = games[selectedIndex]

    for (i in 0 until gameContainer.childCount) {

        val tile = gameContainer.getChildAt(i)

        if (i == selectedIndex) {

            tile.background = GradientDrawable().apply {
                setColor(Color.rgb(55, 95, 200))
                setStroke(dp(4), Color.WHITE)
            }

            tile.scaleX = 1.12f
            tile.scaleY = 1.12f

        } else {

            tile.background = GradientDrawable().apply {
                setColor(Color.argb(100, 20, 65, 180))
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
        gameContainer.getChildAt(selectedIndex)

    scrollView.post {
        scrollView.smoothScrollTo(
            selectedView.left - dp(100),
            0
        )
    }
}

private fun moveSelection(direction: Int) {

    if (games.isEmpty()) return

    selectedIndex =
        (selectedIndex + direction + games.size) % games.size

    updateSelection()
}

private fun openSelectedGame() {

    val selectedGame = games[selectedIndex]

    Toast.makeText(
        this,
        "Selecionado: $selectedGame",
        Toast.LENGTH_SHORT
    ).show()
}

override fun dispatchKeyEvent(event: KeyEvent): Boolean {

    if (event.action == KeyEvent.ACTION_DOWN) {

        when (event.keyCode) {

            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                moveSelection(1)
                return true
            }

            KeyEvent.KEYCODE_DPAD_LEFT -> {
                moveSelection(-1)
                return true
            }

            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_BUTTON_A -> {
                openSelectedGame()
                return true
            }
        }
    }

    return super.dispatchKeyEvent(event)
}

}
