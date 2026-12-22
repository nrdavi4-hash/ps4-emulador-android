package com.exemplo.ps4emu

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

private lateinit var gameManager: GameManager

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    gameManager = GameManager()

    val root = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(24, 40, 24, 24)
        setBackgroundColor(Color.rgb(0, 35, 100))
    }

    val title = TextView(this).apply {
        text = "PLAYSTATION 4"
        textSize = 30f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
    }

    val subtitle = TextView(this).apply {
        text = "Biblioteca de jogos"
        textSize = 20f
        setTextColor(Color.WHITE)
        setPadding(0, 40, 0, 20)
    }

    root.addView(title)
    root.addView(subtitle)

    gameManager.getGames().forEach { game ->

        val button = Button(this).apply {
            text = "▶  ${game.name}"
            textSize = 18f

            setOnClickListener {
                val result = EmulatorManager().launchGame(game)

                Toast.makeText(
                    this@MainActivity,
                    result,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        root.addView(button)
    }

    setContentView(root)
}

}
