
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
        private var nativeLoaded = false

        init {
            try {
                System.loadLibrary("ps4core")
                nativeLoaded = true
            } catch (_: UnsatisfiedLinkError) {
                nativeLoaded = false
            }
        }
    }

    private lateinit var rootLayout: LinearLayout
    private lateinit var statusText: TextView

    external fun nativeCoreStatus(): String

    external fun nativeInspectElfHeader(path: String): String

    external fun nativeMemorySelfTest(): String

    external fun nativeInspectPkg(path: String): String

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
            text = "ANDROID EMULATOR v0.5.0"
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 20)
        }

        rootLayout.addView(title)
        rootLayout.addView(version)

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
            showAbout()
        }

        statusText = TextView(this).apply {
            textSize = 14f
            typeface = Typeface.MONOSPACE
            setPadding(16, 16, 16, 16)
            setTextIsSelectable(true)
        }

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

        if (!nativeLoaded) {
            statusText.text =
                "Biblioteca ps4core indisponivel."
            return
        }

        try {
            statusText.text = nativeCoreStatus()
        } catch (e: Exception) {
            statusText.text =
                "Erro ao carregar status:\n${e.message}"
        } catch (e: UnsatisfiedLinkError) {
            statusText.text =
                "Funcao JNI nao encontrada:\n${e.message}"
        }
    }

    private fun runMemoryTest() {

        if (!nativeLoaded) {
            statusText.text = "Nucleo nativo indisponivel."
            return
        }

        try {
            statusText.text = "Testando memoria virtual..."
            statusText.text = nativeMemorySelfTest()
        } catch (e: Exception) {
            statusText.text =
                "Erro no teste:\n${e.message}"
        } catch (e: UnsatisfiedLinkError) {
            statusText.text =
                "Funcao de memoria nao encontrada."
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
                "Nao foi possivel abrir os arquivos.",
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
            data?.data?.let { uri ->
                inspectFile(uri)
            }
        }
    }

    private fun inspectFile(uri: Uri) {

        statusText.text = "Analisando arquivo..."

        var tempFile: File? = null

        try {
            val file = File.createTempFile(
                "ps4_inspect_",
                ".bin",
                cacheDir
            )

            tempFile = file

            contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: throw Exception("Falha ao abrir arquivo.")

            val result = file.inputStream().use { input ->

                val header = ByteArray(4)
                val count = input.read(header)

                if (count < 4) {
                    "Arquivo muito pequeno."
                } else {

                    val magic = header.joinToString("") {
                        "%02X".format(it.toInt() and 0xFF)
                    }

                    when (magic) {

                        "7F434E54" -> {
                            if (!nativeLoaded) {
                                "Biblioteca nativa indisponivel."
                            } else {
                                nativeInspectPkg(file.absolutePath)
                            }
                        }

                        "7F454C46" -> {
                            if (!nativeLoaded) {
                                "Biblioteca nativa indisponivel."
                            } else {
                                nativeInspectElfHeader(
                                    file.absolutePath
                                )
                            }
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
                "Erro na funcao nativa:\n${e.message}"

        } finally {
            tempFile?.delete()
        }
    }

    private fun showAbout() {

        statusText.text =
            "PS4 REVOLUTION v0.5.0\n\n" +
            "Native C++ Core: ENABLED\n" +
            "ELF64 Inspector: ENABLED\n" +
            "PKG Inspector: ENABLED\n" +
            "Virtual Memory Engine: ENABLED\n\n" +
            "CPU x86-64: Em desenvolvimento\n" +
            "Instalacao de PKG: Nao implementada\n" +
            "Execucao de jogos: Nao implementada"
    }
}
