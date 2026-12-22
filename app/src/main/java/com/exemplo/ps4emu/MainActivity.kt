
package com.exemplo.ps4emu

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Typeface
import java.io.File

class MainActivity : Activity() {

    private lateinit var statusText: TextView

    companion object {
        private const val PICK_FILE = 1001

        init {
            System.loadLibrary("ps4core")
        }
    }

    external fun nativeCoreStatus(): String

    external fun nativeInspectElfHeader(path: String): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }

        val title = TextView(this).apply {
            text = "PS4 Emulator Android"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = nativeCoreStatus()
            textSize = 14f
            setPadding(0, 24, 0, 24)
        }

        val selectButton = Button(this).apply {
            text = "Selecionar PKG ou ELF"
            setOnClickListener {
                openFilePicker()
            }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(selectButton)

        setContentView(layout)
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        startActivityForResult(intent, PICK_FILE)
    }

    @Deprecated("Deprecated Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_FILE && resultCode == RESULT_OK) {
            data?.data?.let { inspectFile(it) }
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
            } ?: throw Exception("Nao foi possivel abrir o arquivo.")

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
                            "PKG reconhecido.\n" +
                            "Inspecao basica.\n" +
                            "Instalacao nao implementada."
                        }

                        "7F454C46" -> {
                            nativeInspectElfHeader(
                                temp.absolutePath
                            )
                        }

                        else -> {
                            "Formato desconhecido.\nMagic: $magic"
                        }
                    }
                }
            }

            statusText.text = result

        } catch (e: Exception) {

            statusText.text =
                "Erro: ${e.message ?: "falha desconhecida"}"

        } finally {
            temp?.delete()
        }
    }
}
