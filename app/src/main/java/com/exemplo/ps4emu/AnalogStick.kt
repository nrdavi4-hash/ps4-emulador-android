
package com.exemplo.ps4emu

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

class AnalogStick(
    context: Context,
    private val onMove: (Float, Float) -> Unit
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var x = 0f
    private var y = 0f
    private var active = false

    private fun dp(v: Float) =
        v * resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.43f

        paint.color = Color.argb(65, 255, 255, 255)
        canvas.drawCircle(cx, cy, radius, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2f)
        paint.color = Color.argb(180, 255, 255, 255)
        canvas.drawCircle(cx, cy, radius, paint)

        paint.style = Paint.Style.FILL
        paint.color = Color.argb(35, 255, 255, 255)
        canvas.drawCircle(cx, cy, radius * 0.55f, paint)

        val knobX = cx + x * radius * 0.65f
        val knobY = cy + y * radius * 0.65f

        paint.color = Color.argb(220, 255, 255, 255)
        canvas.drawCircle(knobX, knobY, radius * 0.36f, paint)

        paint.color = Color.argb(80, 120, 100, 255)
        canvas.drawCircle(knobX, knobY, radius * 0.25f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.43f

        when (event.action) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_MOVE -> {
                active = true

                val dx = event.x - cx
                val dy = event.y - cy
                val distance = hypot(dx, dy)

                val scale = if (distance > radius)
                    radius / distance else 1f

                x = (dx * scale / radius).coerceIn(-1f, 1f)
                y = (dy * scale / radius).coerceIn(-1f, 1f)

                onMove(x, y)
                invalidate()
                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                x = 0f
                y = 0f
                active = false
                onMove(0f, 0f)
                invalidate()
                return true
            }
        }

        return true
    }
}
