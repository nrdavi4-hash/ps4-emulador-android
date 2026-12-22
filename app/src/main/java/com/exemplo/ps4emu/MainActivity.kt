
package com.exemplo.ps4emu

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {

    companion object {
        private const val PICK_FILE = 1001

        init {
            System.loadLibrary("ps4core")
        }
    }

    private lateinit var statusText: TextView
    private lateinit var rootLayout: LinearLayout

    external fun nativeCoreStatus(): String

    external fun nativeInspectElfHeader(path: String): String

    external fun nativeMemorySelfTest(): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()
        updateCoreStatus()
    }

    private fun createInterface() {

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply {
            text = "PS4 REVOLUTION"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val version = TextView(this).apply {
            text = "ANDROID EMULATOR v0.4.0"
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }

        statusText = TextView(this).apply {
            textSize = 15f
            typeface = Typeface.MONOSPACE
            setPadding(16, 16, 16, 16)
            setTextIsSelectable(true)
        }

        addButton("ATUALIZAR STATUS") {
            updateCoreStatus()
        }

        addButton("TESTAR MEMORIA VIRTUAL") {
            runMemoryTest()
        }

        addButton("SELECIONAR PKG OU ELF") {
            openFilePicker()
        }

        addButton("SOBRE O EMULADOR") {
            statusText.text =
                "PS4 Revolution v0.4.0\n\n" +
                "Native C++ Core\n" +
                "ELF64 Inspector\n" +
                "Virtual Memory Engine\n\n" +
                "CPU x86-64: Em desenvolvimento\n" +
                "Execucao de jogos: Nao implementada"
        }

        rootLayout.addView(title)
        rootLayout.addView(version)

        val scroll = ScrollView(this).apply {
            addView(statusText)
        }

        rootLayout.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(rootLayout)
    }

    private fun addButton(
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener {
                action()
            }
        }

        rootLayout.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun updateCoreStatus() {
        try {
            statusText.text = nativeCoreStatus()
        } catch (e: Exception) {
            statusText.text =
                "Erro ao carregar o núcleo:\n${e.message}"
        } catch (e: UnsatisfiedLinkError) {
            statusText.text =
                "Biblioteca nativa indisponível:\n${e.message}"
        }
    }

    private fun runMemoryTest() {
        try {
            statusText.text = "Executando Virtual Memory Engine..."
            statusText.text = nativeMemorySelfTest()
        } catch (e: Exception) {
            statusText.text =
                "Erro no teste de memória:\n${e.message}"
        } catch (e: UnsatisfiedLinkError) {
            statusText.text =
                "Função JNI não encontrada:\n${e.message}"
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        try {
            startActivityForResult(intent, PICK_FILE)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Não foi possível abrir os arquivos.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Deprecated("Deprecated Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_FILE &&
            resultCode == RESULT_OK
        ) {
            data?.data?.let {
                inspectFile(it)
            }
        }
    }

    private fun inspectFile(uri: Uri) {

        statusText.text = "Analisando arquivo..."

        var temp: File? = null

        try {
            temp = File.createTempFile(
                "ps4_inspect_",
                ".bin",
                cacheDir
            )

            contentResolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: throw Exception("Falha ao abrir arquivo.")

            val result = temp.inputStream().use { input ->

                val header = ByteArray(4)
                val count = input.read(header)

                if (count < 4) {
                    "Arquivo muito pequeno."
                } else {

                    val magic = header.joinToString("") {
                        "%02X".format(it)
                    }

                    when (magic) {

                        "7F434E54" -> {
                            "PKG reconhecido.\n\n" +
                            "Inspeção básica concluída.\n" +
                            "Instalação ainda não implementada."
                        }

                        "7F454C46" -> {
                            nativeInspectElfHeader(
                                temp.absolutePath
                            )
                        }

                        else -> {
                            "Formato desconhecido.\n\n" +
                            "Magic: $magic"
                        }
                    }
                }
            }

            statusText.text = result

        } catch (e: Exception) {

            statusText.text =
                "Erro ao analisar arquivo:\n${e.message}"

        } catch (e: UnsatisfiedLinkError) {

            statusText.text =
                "Erro na função nativa:\n${e.message}"

        } finally {
            temp?.delete()
        }
    }
}
