
package com.exemplo.ps4emu

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class MainActivity : Activity() {

    private data class Item(
        val icone: String,
        val nome: String,
        val desc: String,
        val cor: String
    )

    private val itens = listOf(
        Item("✨", "Início", "Novidades e atividades recentes", "#FF6B5E"),
        Item("🎮", "Jogos", "Seus jogos instalados", "#8B5CF6"),
        Item("📚", "Biblioteca", "Toda sua coleção", "#0EA5A4"),
        Item("🛒", "Loja", "Descubra novos títulos", "#F59E0B"),
        Item("📸", "Capturas", "Fotos das suas partidas", "#EC4899"),
        Item("🎬", "Vídeos", "Clipes e gravações", "#22C55E"),
        Item("⚙️", "Ajustes", "Controles, tela e sistema", "#64748B")
    )

    private var atual = 0
    private var cameraX = 0f
    private var cameraY = 0f
    private var ultimaDirecao = 0

    private lateinit var auth: FirebaseAuth
    private lateinit var fila: LinearLayout
    private lateinit var rolagem: HorizontalScrollView
    private lateinit var titulo: TextView
    private lateinit var descricao: TextView
    private lateinit var perfil: TextView

    private fun dp(v: Int) =
        (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation =
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        actionBar?.hide()

        auth = FirebaseAuth.getInstance()

        montarTela()
        atualizarPerfil()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }
    }

    private fun montarTela() {

        val raiz = FrameLayout(this)

        raiz.addView(Fundo(this))

        // BARRA SUPERIOR

        val barra = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(25), 0, dp(25), 0)
        }

        barra.addView(
            texto("◉  PS4 REVOLUTION", 20f, true)
        )

        barra.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        perfil = texto("🌐  Entrar com Google", 13f, true).apply {
            setPadding(dp(14), dp(9), dp(14), dp(9))
            background = forma(
                Color.argb(45, 255, 255, 255),
                dp(22),
                Color.argb(100, 255, 255, 255)
            )

            setOnClickListener {
                if (auth.currentUser == null) {
                    iniciarLoginGoogle()
                } else {
                    mostrarPerfil()
                }
            }
        }

        barra.addView(perfil)

        barra.addView(
            TextClock(this).apply {
                format12Hour = "HH:mm"
                format24Hour = "HH:mm"
                textSize = 16f
                setTextColor(Color.WHITE)
                setPadding(dp(18), 0, 0, 0)
            }
        )

        raiz.addView(
            barra,
            pos(-1, 52, Gravity.TOP)
        )

        // CARROSSEL DE CATEGORIAS

        fila = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            clipChildren = false
        }

        rolagem = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            clipChildren = false
            addView(
                fila,
                FrameLayout.LayoutParams(-2, -1)
            )
        }

        itens.forEachIndexed { i, item ->
            fila.addView(
                cartao(i, item),
                LinearLayout.LayoutParams(
                    dp(112),
                    dp(112)
                ).apply {
                    setMargins(dp(8), 0, dp(8), 0)
                }
            )
        }

        raiz.addView(
            rolagem,
            pos(-1, 140, Gravity.TOP, y = 55)
        )

        // INFORMAÇÕES DA CATEGORIA

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        titulo = texto("Início", 29f, true)

        descricao = texto(
            "Novidades e atividades recentes",
            14f
        ).apply {
            alpha = 0.75f
        }

        info.addView(titulo)
        info.addView(descricao)

        raiz.addView(
            info,
            pos(
                -2,
                -2,
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
                y = 65
            )
        )

        // ANALÓGICO ESQUERDO

        val esquerdo = AnalogStick(this) { x, y ->

            val direcao = when {
                x > 0.65f -> 1
                x < -0.65f -> -1
                else -> 0
            }

            if (direcao != 0 && direcao != ultimaDirecao) {
                selecionar(atual + direcao)
            }

            ultimaDirecao = direcao
        }

        raiz.addView(
            esquerdo,
            pos(
                116,
                116,
                Gravity.BOTTOM or Gravity.START,
                28,
                18
            )
        )

        // ANALÓGICO DIREITO

        val direito = AnalogStick(this) { x, y ->
            cameraX = x
            cameraY = y
        }

        raiz.addView(
            direito,
            pos(
                116,
                116,
                Gravity.BOTTOM or Gravity.END,
                28,
                18
            )
        )

        // IDENTIFICAÇÃO DOS ANALÓGICOS

        raiz.addView(
            texto("L  MOVIMENTO", 10f, true),
            pos(
                -2,
                18,
                Gravity.BOTTOM or Gravity.START,
                35,
                135
            )
        )

        raiz.addView(
            texto("R  CÂMERA", 10f, true),
            pos(
                -2,
                18,
                Gravity.BOTTOM or Gravity.END,
                43,
                135
            )
        )

        // BOTÕES DE AÇÃO

        val botoes = FrameLayout(this)

        criarBotao(botoes, "△", 40, 0) {}
        criarBotao(botoes, "□", 0, 40) {}
        criarBotao(botoes, "○", 80, 40) {
            selecionar(0)
        }
        criarBotao(botoes, "✕", 40, 80) {
            abrir()
        }

        raiz.addView(
            botoes,
            pos(
                120,
                125,
                Gravity.CENTER_VERTICAL or Gravity.END,
                155,
                0
            )
        )

        // BOTÃO DE CONFIGURAÇÕES

        val ajustes = texto("⚙", 20f, true).apply {
            gravity = Gravity.CENTER
            background = forma(
                Color.argb(45, 255, 255, 255),
                dp(20)
            )

            setOnClickListener {
                selecionar(6)
                abrir()
            }
        }

        raiz.addView(
            ajustes,
            pos(
                42,
                42,
                Gravity.TOP or Gravity.END,
                25,
                65
            )
        )

        setContentView(raiz)

        rolagem.post {
            val lado = rolagem.width / 2 - dp(64)

            fila.setPadding(lado, 0, lado, 0)

            fila.post {
                selecionar(atual)
            }
        }
    }

    // LOGIN GOOGLE

    private fun iniciarLoginGoogle() {

        lifecycleScope.launch {

            try {

                val googleOption =
                    GetGoogleIdOption.Builder()
                        .setServerClientId(
                            getString(
                                R.string.default_web_client_id
                            )
                        )
                        .setFilterByAuthorizedAccounts(false)
                        .build()

                val request =
                    GetCredentialRequest.Builder()
                        .addCredentialOption(googleOption)
                        .build()

                val manager =
                    CredentialManager.create(this@MainActivity)

                val result = manager.getCredential(
                    context = this@MainActivity,
                    request = request
                )

                val credential = result.credential

                if (
                    credential is CustomCredential &&
                    credential.type ==
                    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {

                    val googleCredential =
                        GoogleIdTokenCredential.createFrom(
                            credential.data
                        )

                    val firebaseCredential =
                        GoogleAuthProvider.getCredential(
                            googleCredential.idToken,
                            null
                        )

                    auth.signInWithCredential(firebaseCredential)
                        .addOnCompleteListener(this@MainActivity) { task ->

                            if (task.isSuccessful) {

                                atualizarPerfil()

                                Toast.makeText(
                                    this@MainActivity,
                                    "Login realizado com sucesso!",
                                    Toast.LENGTH_LONG
                                ).show()

                            } else {

                                Toast.makeText(
                                    this@MainActivity,
                                    "Erro ao autenticar Google",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                }

            } catch (e: GetCredentialException) {

                Toast.makeText(
                    this@MainActivity,
                    "Login cancelado ou indisponível",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {

                Toast.makeText(
                    this@MainActivity,
                    e.message ?: "Erro no login",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // PERFIL

    private fun atualizarPerfil() {

        val user = auth.currentUser

        perfil.text = if (user != null) {
            "👤  ${user.displayName ?: "Jogador"}"
        } else {
            "🌐  Entrar com Google"
        }
    }

    private fun mostrarPerfil() {

        val user = auth.currentUser ?: return

        val opcoes = arrayOf(
            "Ver e-mail",
            "Sair da conta"
        )

        android.app.AlertDialog.Builder(this)
            .setTitle(user.displayName ?: "Jogador")
            .setMessage(user.email ?: "")
            .setItems(opcoes) { _, escolha ->

                when (escolha) {

                    0 -> {
                        Toast.makeText(
                            this,
                            user.email,
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    1 -> {
                        auth.signOut()
                        atualizarPerfil()

                        Toast.makeText(
                            this,
                            "Você saiu da conta",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }

    // CARTÕES

    private fun cartao(i: Int, item: Item) =
        LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            addView(
                texto(item.icone, 36f).apply {
                    gravity = Gravity.CENTER
                }
            )

            addView(
                texto(item.nome, 12f, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            setOnClickListener {

                if (i == atual) {
                    abrir()
                } else {
                    selecionar(i)
                }
            }
        }

    // BOTÕES

    private fun criarBotao(
        pai: FrameLayout,
        rotulo: String,
        x: Int,
        y: Int,
        acao: () -> Unit
    ) {

        val b = texto(rotulo, 21f, true).apply {

            gravity = Gravity.CENTER

            background = forma(
                Color.argb(55, 255, 255, 255),
                dp(30),
                Color.argb(130, 255, 255, 255)
            )

            setOnClickListener {

                animate()
                    .scaleX(0.85f)
                    .scaleY(0.85f)
                    .setDuration(70)
                    .withEndAction {
                        animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(90)
                    }

                acao()
            }
        }

        pai.addView(
            b,
            FrameLayout.LayoutParams(
                dp(40),
                dp(40)
            ).apply {
                leftMargin = dp(x)
                topMargin = dp(y)
            }
        )
    }

    // SELEÇÃO

    private fun selecionar(novo: Int) {

        atual = novo.coerceIn(0, itens.lastIndex)

        for (i in itens.indices) {

            val c = fila.getChildAt(i)
            val ativo = i == atual
            val cor = Color.parseColor(itens[i].cor)

            val escura = Color.rgb(
                Color.red(cor) / 3,
                Color.green(cor) / 3,
                Color.blue(cor) / 3
            )

            c.background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(cor, escura)
            ).apply {

                cornerRadius = dp(22).toFloat()

                if (ativo) {
                    setStroke(dp(3), Color.WHITE)
                }
            }

            val escala = if (ativo) 1.12f else 0.9f

            c.animate()
                .scaleX(escala)
                .scaleY(escala)
                .alpha(if (ativo) 1f else 0.65f)
                .setDuration(180)
        }

        titulo.text = itens[atual].nome
        descricao.text = itens[atual].desc

        val c = fila.getChildAt(atual)

        rolagem.smoothScrollTo(
            c.left + c.width / 2 - rolagem.width / 2,
            0
        )
    }

    private fun abrir() {

        Toast.makeText(
            this,
            "Abrindo ${itens[atual].nome}...",
            Toast.LENGTH_SHORT
        ).show()
    }

    // CONTROLE BLUETOOTH / USB

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {

        if (event.action == KeyEvent.ACTION_DOWN) {

            when (event.keyCode) {

                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_BUTTON_L1 -> {
                    selecionar(atual - 1)
                    return true
                }

                KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_BUTTON_R1 -> {
                    selecionar(atual + 1)
                    return true
                }

                KeyEvent.KEYCODE_BUTTON_B -> {
                    selecionar(0)
                    return true
                }

                KeyEvent.KEYCODE_BUTTON_A,
                KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_DPAD_CENTER -> {
                    abrir()
                    return true
                }
            }
        }

        return super.dispatchKeyEvent(event)
    }

    // UTILITÁRIOS

    private fun pos(
        w: Int,
        h: Int,
        g: Int,
        x: Int = 0,
        y: Int = 0
    ) =
        FrameLayout.LayoutParams(
            if (w < 0) w else dp(w),
            if (h < 0) h else dp(h),
            g
        ).apply {
            setMargins(dp(x), dp(y), dp(x), dp(y))
        }

    private fun texto(
        t: String,
        tam: Float,
        negrito: Boolean = false
    ) =
        TextView(this).apply {

            text = t
            textSize = tam
            setTextColor(Color.WHITE)

            if (negrito) {
                typeface = Typeface.DEFAULT_BOLD
            }
        }

    private fun forma(
        cor: Int,
        raio: Int,
        borda: Int = 0
    ) =
        GradientDrawable().apply {

            setColor(cor)
            cornerRadius = raio.toFloat()

            if (borda != 0) {
                setStroke(dp(1), borda)
            }
        }
}

// FUNDO GRADIENTE

private class Fundo(context: Context) : View(context) {

    private val tinta = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        tinta.shader = LinearGradient(
            0f,
            0f,
            w,
            h,
            Color.rgb(19, 18, 48),
            Color.rgb(5, 35, 48),
            Shader.TileMode.CLAMP
        )

        canvas.drawRect(0f, 0f, w, h, tinta)

        luz(
            canvas,
            w * 0.15f,
            h * 0.1f,
            w * 0.45f,
            Color.argb(110, 120, 75, 255)
        )

        luz(
            canvas,
            w * 0.85f,
            h * 0.9f,
            w * 0.5f,
            Color.argb(90, 45, 212, 191)
        )
    }

    private fun luz(
        canvas: Canvas,
        x: Float,
        y: Float,
        raio: Float,
        cor: Int
    ) {

        tinta.shader = RadialGradient(
            x,
            y,
            raio,
            cor,
            cor and 0x00FFFFFF,
            Shader.TileMode.CLAMP
        )

        canvas.drawCircle(x, y, raio, tinta)
    }
}
