package com.ffassist

import android.graphics.Bitmap
import kotlin.math.hypot

object AimEngine {
    @Volatile var fovPx = 70f
    @Volatile var deadPx = 10f
    @Volatile var gain = 0.55f
    @Volatile var redMin = 150
    @Volatile var channelGap = 60
    @Volatile var minPixels = 6

    fun find(bmp: Bitmap, cx: Int, cy: Int): Pair<Float, Float>? {
        val w = bmp.width
        val h = bmp.height
        val r = fovPx.toInt()
        val x0 = (cx - r).coerceAtLeast(0)
        val x1 = (cx + r).coerceAtMost(w - 1)
        val y0 = (cy - r).coerceAtLeast(0)
        val y1 = (cy + r).coerceAtMost(h - 1)

        var sumX = 0f
        var sumY = 0f
        var count = 0
        var nearest = Float.MAX_VALUE

        var y = y0
        while (y <= y1) {
            var x = x0
            while (x <= x1) {
                val p = bmp.getPixel(x, y)
                val rr = (p shr 16) and 0xFF
                val gg = (p shr 8) and 0xFF
                val bb = p and 0xFF
                if (rr > redMin && rr - gg > channelGap && rr - bb > channelGap) {
                    val d = hypot((x - cx).toFloat(), (y - cy).toFloat())
                    if (d < nearest) nearest = d
                    sumX += x
                    sumY += y
                    count++
                }
                x += 2
            }
            y += 2
        }

        if (count < minPixels || nearest > fovPx) return null

        val tx = sumX / count
        val ty = sumY / count
        val dx = tx - cx
        val dy = ty - cy
        if (hypot(dx, dy) < deadPx) return null
        return dx * gain to dy * gain
    }
}
