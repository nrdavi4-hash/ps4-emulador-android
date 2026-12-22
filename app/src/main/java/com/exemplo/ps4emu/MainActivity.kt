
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

class MainActivity : Activity() {

    private lateinit var statusText: TextView

    companion object {
        init {
            System.loadLibrary("ps4core")
        }

        private const val PICK_FILE = 1001
    }

    external fun nativeCoreStatus(): String
    external fun nativeInspectElfHeader(path: String): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "PS4 Emulator Android"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = nativeCoreStatus()
            textSize = 15f
            setPadding(0, 32, 0, 32)
        }

        val selectButton = Button(this).apply {
            text = "Selecionar PKG ou ELF"
            setOnClickListener { openFilePicker() }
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

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_FILE && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            inspectFile(uri)
        }
    }

    private fun inspectFile(uri: Uri) {
        val name = uri.lastPathSegment ?: "Arquivo selecionado"

        val result = contentResolver.openInputStream(uri)?.use { input ->
            val header = ByteArray(4)
            val count = input.read(header)

            if (count < 4) {
                "Arquivo muito pequeno."
            } else {
                val magic = header.joinToString("") {
                    "%02X".format(it)
                }

                when (magic) {
                    "7F434E54" ->
                        "PKG reconhecido.\nNome: $name\nInspeção básica apenas."

                    "7F454C46" ->
                        "ELF reconhecido.\nNome: $name\nUse a inspeção ELF nativa para análise adicional."

                    else ->
                        "Formato não reconhecido.\nMagic: $magic"
                }
            }
        } ?: "Não foi possível ler o arquivo."

        statusText.text = result
    }
}
