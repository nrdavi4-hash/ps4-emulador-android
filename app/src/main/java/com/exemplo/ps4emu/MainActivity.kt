package com.exemplo.ps4emu

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.*
import android.widget.*

class MainActivity : Activity() {

    private data class Item(val icone: String, val nome: String, val desc: String, val cor: String)

    private val itens = listOf(
        Item("✨", "Início", "Novidades e atividades recentes", "#FF6B5E"),
        Item("🎮", "Jogos", "Seus jogos instalados", "#8B5CF6"),
        Item("📚", "Biblioteca", "Toda a sua coleção", "#0EA5A4"),
        Item("🛒", "Loja", "Descubra novos títulos", "#F59E0B"),
        Item("📸", "Capturas", "Fotos das suas partidas", "#EC4899"),
        Item("🎬", "Vídeos", "Clipes e gravações", "#22C55E"),
        Item("⚙️", "Ajustes", "Controles, tela e sistema", "#64748B")
    )

    private var atual = 0
    private lateinit var rolagem: HorizontalScrollView
    private lateinit var fila: LinearLayout
    private lateinit var titulo: TextView
    private lateinit var descricao: TextView

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        actionBar?.hide()
        montarTela()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }

    private fun montarTela() {
        val raiz = FrameLayout(this)
        raiz.addView(Fundo(this))

        // Barra superior
        val barra = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), 0, dp(24), 0)
        }
        barra.addView(texto("◉  Órbita", 19f, true))
        barra.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        barra.addView(texto("🙂  Jogador", 14f).apply {
            setPadding(dp(14), dp(6), dp(14), dp(6))
            background = forma(Color.argb(35, 255, 255, 255), dp(20))
        })
        barra.addView(TextClock(this).apply {
            format12Hour = "HH:mm"
            format24Hour = "HH:mm"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(dp(18), 0, 0, 0)
        })
        raiz.addView(barra, pos(-1, 48, Gravity.TOP))

        // Carrossel
        fila = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            clipChildren = false
        }
        rolagem = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(fila, FrameLayout.LayoutParams(-2, -1))
        }
        itens.forEachIndexed { i, item ->
            fila.addView(cartao(i, item), LinearLayout.LayoutParams(dp(112), dp(112)).apply {
                setMargins(dp(8), 0, dp(8), 0)
            })
        }
        raiz.addView(rolagem, pos(-1, 140, Gravity.TOP, y = 48))

        // Nome e descrição do item
        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        titulo = texto("", 28f, true)
        descricao = texto("", 13f).apply { alpha = 0.7f }
        info.addView(titulo)
        info.addView(descricao)
        raiz.addView(info, pos(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, y = 48))

        // Controles esquerdos
        val esq = FrameLayout(this)
        botao(esq, "L2", 0, 0, 56, 28) { selecionar(0) }
        botao(esq, "L1", 64, 0, 56, 28) { selecionar(atual - 1) }
        botao(esq, "▲", 40, 32) {}
        botao(esq, "◀\uFE0E", 0, 72) { selecionar(atual - 1) }
        botao(esq, "▶\uFE0E", 80, 72) { selecionar(atual + 1) }
        botao(esq, "▼", 40, 112) {}
        raiz.addView(esq, pos(120, 152, Gravity.BOTTOM or Gravity.START, 24, 10))

        // Controles direitos
        val dir = FrameLayout(this)
        botao(dir, "R1", 0, 0, 56, 28) { selecionar(atual + 1) }
        botao(dir, "R2", 64, 0, 56, 28) { selecionar(itens.lastIndex) }
        botao(dir, "Y", 40, 32) {}
        botao(dir, "X", 0, 72) {}
        botao(dir, "B", 80, 72) { selecionar(0) }
        botao(dir, "A", 40, 112) { abrir() }
        raiz.addView(dir, pos(120, 152, Gravity.BOTTOM or Gravity.END, 24, 10))

        setContentView(raiz)

        rolagem.post {
            val lado = rolagem.width / 2 - dp(64)
            fila.setPadding(lado, 0, lado, 0)
            fila.post { selecionar(atual) }
        }
    }

    private fun pos(w: Int, h: Int, g: Int, x: Int = 0, y: Int = 0) =
        FrameLayout.LayoutParams(if (w < 0) w else dp(w), if (h < 0) h else dp(h), g).apply {
            setMargins(dp(x), dp(y), dp(x), dp(y))
        }

    private fun texto(t: String, tam: Float, negrito: Boolean = false) = TextView(this).apply {
        text = t
        textSize = tam
        setTextColor(Color.WHITE)
        if (negrito) typeface = Typeface.DEFAULT_BOLD
    }

    private fun forma(cor: Int, raio: Int, borda: Int = 0) = GradientDrawable().apply {
        setColor(cor)
        cornerRadius = raio.toFloat()
        if (borda != 0) setStroke(dp(1), borda)
    }

    private fun cartao(i: Int, item: Item) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        addView(texto(item.icone, 36f).apply { gravity = Gravity.CENTER })
        addView(texto(item.nome, 12f, true).apply { gravity = Gravity.CENTER })
        setOnClickListener { if (i == atual) abrir() else selecionar(i) }
    }

    private fun botao(
        pai: FrameLayout, rotulo: String, x: Int, y: Int,
        w: Int = 40, h: Int = 40, acao: () -> Unit
    ) {
        val b = texto(rotulo, 14f, true).apply {
            gravity = Gravity.CENTER
            background = forma(Color.argb(35, 255, 255, 255), dp(20), Color.argb(90, 255, 255, 255))
            setOnClickListener { v ->
                v.animate().scaleX(0.82f).scaleY(0.82f).setDuration(60).withEndAction {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(90)
                }
                acao()
            }
        }
        pai.addView(b, FrameLayout.LayoutParams(dp(w), dp(h)).apply {
            leftMargin = dp(x)
            topMargin = dp(y)
        })
    }

    private fun selecionar(novo: Int) {
        atual = novo.coerceIn(0, itens.lastIndex)
        for (i in itens.indices) {
            val c = fila.getChildAt(i)
            val ativo = i == atual
            val cor = Color.parseColor(itens[i].cor)
            val escura = Color.rgb(Color.red(cor) / 3, Color.green(cor) / 3, Color.blue(cor) / 3)
            c.background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR, intArrayOf(cor, escura)
            ).apply {
                cornerRadius = dp(22).toFloat()
                if (ativo) setStroke(dp(3), Color.WHITE)
            }
            val escala = if (ativo) 1.15f else 0.9f
            c.animate().scaleX(escala).scaleY(escala)
                .alpha(if (ativo) 1f else 0.6f).setDuration(180)
        }
        titulo.text = itens[atual].nome
        descricao.text = itens[atual].desc
        val c = fila.getChildAt(atual)
        rolagem.smoothScrollTo(c.left + c.width / 2 - rolagem.width / 2, 0)
    }

    private fun abrir() {
        Toast.makeText(this, "Abrindo ${itens[atual].nome}…", Toast.LENGTH_SHORT).show()
    }

    // Controle físico (Bluetooth ou USB)
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_BUTTON_L1 -> {
                    selecionar(atual - 1); return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_BUTTON_R1 -> {
                    selecionar(atual + 1); return true
                }
                KeyEvent.KEYCODE_BUTTON_B -> {
                    selecionar(0); return true
                }
                KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_DPAD_CENTER -> {
                    abrir(); return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}

// Fundo com degradê e dois pontos de luz
private class Fundo(context: Context) : View(context) {
    private val tinta = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        tinta.shader = LinearGradient(
            0f, 0f, w, h,
            Color.rgb(34, 18, 56), Color.rgb(8, 38, 48), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, tinta)
        luz(canvas, w * 0.15f, h * 0.1f, w * 0.45f, Color.argb(110, 255, 107, 94))
        luz(canvas, w * 0.85f, h * 0.9f, w * 0.5f, Color.argb(90, 45, 212, 191))
    }

    private fun luz(canvas: Canvas, x: Float, y: Float, raio: Float, cor: Int) {
        tinta.shader = RadialGradient(x, y, raio, cor, cor and 0x00FFFFFF, Shader.TileMode.CLAMP)
        canvas.drawCircle(x, y, raio, tinta)
    }
}
