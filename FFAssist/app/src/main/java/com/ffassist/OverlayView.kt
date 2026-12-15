package com.ffassist

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

class OverlayView(context: Context) : View(context) {

    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = 0x8800FF88.toInt()
    }

    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xCCFFFFFF.toInt()
    }

    override fun onDraw(canvas: Canvas) {
        if (!enabled) return
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawCircle(cx, cy, AimEngine.fovPx * 3f, ring)
        canvas.drawCircle(cx, cy, 4f, dot)
    }

    companion object { @Volatile var enabled = false }
}
