package com.exemplo.ps4emu

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.io.DataInputStream

class MainActivity : Activity() {
    private lateinit var info: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        info = TextView(this).apply { textSize = 18f }
        val botao = Button(this).apply {
            text = "Abrir PKG"
            setOnClickListener {
                val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("*/*")
                startActivityForResult(i, 1)
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 160, 48, 48)
            addView(botao)
            addView(info)
        })
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        val uri = data?.data ?: return
        info.text = try {
            val h = ByteArray(100)
            contentResolver.openInputStream(uri)!!.use { DataInputStream(it).readFully(h) }
            val magic = byteArrayOf(0x7F, 0x43, 0x4E, 0x54)
            if (h.copyOfRange(0, 4).contentEquals(magic))
                "ID: " + String(h, 0x40, 36, Charsets.US_ASCII)
            else "Este arquivo não é um PKG de PS4."
        } catch (e: Exception) {
            "Erro ao ler o arquivo."
        }
    }
}
