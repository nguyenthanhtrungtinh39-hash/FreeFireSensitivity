package com.ffassist

import android.graphics.Bitmap

// Optional gate: only aim while the fire button area lights up.
// Coordinates are fractions of the downscaled frame, so resolution independent.
object GateEngine {
    @Volatile var enabled = false
    @Volatile var boxLeft = 0.72f
    @Volatile var boxTop = 0.70f
    @Volatile var boxRight = 0.98f
    @Volatile var boxBottom = 0.96f
    @Volatile var brightMin = 200
    @Volatile var minPixels = 40

    fun isFiring(bmp: Bitmap): Boolean {
        if (!enabled) return true
        val x0 = (bmp.width * boxLeft).toInt()
        val x1 = (bmp.width * boxRight).toInt()
        val y0 = (bmp.height * boxTop).toInt()
        val y1 = (bmp.height * boxBottom).toInt()

        var count = 0
        var y = y0
        while (y <= y1) {
            var x = x0
            while (x <= x1) {
                val p = bmp.getPixel(x, y)
                val rr = (p shr 16) and 0xFF
                val gg = (p shr 8) and 0xFF
                val bb = p and 0xFF
                if (rr > brightMin && gg > brightMin && bb > brightMin) {
                    count++
                    if (count >= minPixels) return true
                }
                x += 3
            }
            y += 3
        }
        return false
    }
}
