package com.exemplo.ps4emu

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    private external fun coreStatus(): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = coreStatus()
            textSize = 20f
            gravity = android.view.Gravity.CENTER
        })
    }

    companion object {
        init { System.loadLibrary("ps4core") }
    }
}
