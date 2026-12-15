package com.pyztech.aimlab

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.widget.*
import android.graphics.Typeface
import kotlin.math.*
import kotlin.random.Random

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 8, 12)
    private val red = Color.rgb(255, 45, 55)
    private lateinit var arena: AimArena
    private var running = false
    private var hits = 0
    private var misses = 0
    private var sensitivity = 50
    private var fov = 70
    private var smooth = 55
    private lateinit var stats: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showSplash()
    }

    private fun showSplash() {
        val splash = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setBackgroundColor(bg)
            setPadding(28, 24, 28, 24)
        }
        val mark = TextView(this).apply {
            text = "✦"
            textSize = 72f
            setTextColor(red)
            gravity = android.view.Gravity.CENTER
        }
        val title = TextView(this).apply {
            text = "PYZTECH"
            textSize = 34f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            letterSpacing = .16f
            setTextColor(Color.WHITE)
            gravity = android.view.Gravity.CENTER
        }
        val sub = TextView(this).apply {
            text = "A I M   L A B   •   AUTOTYPE"
            textSize = 12f
            letterSpacing = .12f
            setTextColor(red)
            gravity = android.view.Gravity.CENTER
        }
        splash.addView(mark); splash.addView(title); splash.addView(sub)
        setContentView(splash)
        splash.postDelayed({ showLab() }, 1100)
    }

    private fun showLab() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 12)
            setBackgroundColor(bg)
        }
        val brand = TextView(this).apply {
            text = "PYZTECH  /  AIM LAB"
            textSize = 21f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
        }
        val caption = TextView(this).apply {
            text = "PRECISION TRAINING  •  OFFLINE"
            textSize = 10f
            letterSpacing = .16f
            setTextColor(red)
        }
        root.addView(brand); root.addView(caption)
        stats = TextView(this).apply {
            text = "HITS  0      MISS  0      ACC  0%"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 14, 0, 10)
        }
        root.addView(stats)
        arena = AimArena()
        root.addView(arena, LinearLayout.LayoutParams(-1, 0, 1f))
        addSetting(root, "SENSITIVITY", 1, 100, sensitivity) { sensitivity = it }
        addSetting(root, "FOV", 30, 140, fov) { fov = it; arena.invalidate() }
        addSetting(root, "SMOOTHING", 1, 100, smooth) { smooth = it }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val start = Button(this).apply {
            text = "START TRAINING"
            setTextColor(Color.WHITE); setBackgroundColor(red)
            setOnClickListener { running = !running; text = if (running) "PAUSE" else "RESUME"; arena.invalidate() }
        }
        val reset = Button(this).apply {
            text = "RESET"
            setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(55, 35, 40))
            setOnClickListener { hits = 0; misses = 0; running = false; start.text = "START TRAINING"; updateStats(); arena.reset() }
        }
        row.addView(start, LinearLayout.LayoutParams(0, 52, 1f))
        row.addView(reset, LinearLayout.LayoutParams(0, 52, 1f))
        root.addView(row)
        val foot = TextView(this).apply {
            text = "Practice simulator only • No connection to Free Fire"
            textSize = 10f; gravity = android.view.Gravity.CENTER
            setTextColor(Color.GRAY); setPadding(0, 10, 0, 0)
        }
        root.addView(foot)
        setContentView(root)
    }

    private fun addSetting(root: LinearLayout, label: String, min: Int, max: Int, initial: Int, changed: (Int) -> Unit) {
        val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
        val name = TextView(this).apply { text = label; textSize = 10f; setTextColor(Color.LTGRAY); width = 94 }
        val bar = SeekBar(this).apply {
            this.max = max - min
            progress = initial - min
            progressTintList = android.content.res.ColorStateList.valueOf(red)
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) { changed(p + min) }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        line.addView(name); line.addView(bar, LinearLayout.LayoutParams(0, 38, 1f))
        root.addView(line)
    }

    private fun updateStats() {
        val total = hits + misses
        val acc = if (total == 0) 0 else hits * 100 / total
        stats.text = "HITS  $hits      MISS  $misses      ACC  $acc%"
    }

    inner class AimArena : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private var tx = .5f
        private var ty = .5f
        private var radius = 34f
        private var last = System.currentTimeMillis()
        private var pulse = 0f
        private val ring = RectF()
        init { setBackgroundColor(Color.rgb(18, 14, 19)); spawn() }
        fun reset() { hits = 0; misses = 0; updateStats(); spawn(); invalidate() }
        private fun spawn() {
            tx = Random.nextFloat() * .66f + .17f
            ty = Random.nextFloat() * .66f + .17f
            radius = (width.coerceAtLeast(300) * .055f).coerceIn(22f, 42f)
        }
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val w = width.toFloat(); val h = height.toFloat()
            p.style = Paint.Style.STROKE; p.strokeWidth = 2f; p.color = Color.rgb(75, 36, 43)
            val r = min(w, h) * (fov / 280f)
            c.drawCircle(w/2, h/2, r, p)
            p.color = red; p.strokeWidth = 2.5f
            c.drawLine(w/2-17, h/2, w/2+17, h/2, p)
            c.drawLine(w/2, h/2-17, w/2, h/2+17, p)
            if (running) {
                val now = System.currentTimeMillis()
                if (now - last > (1900 - smooth * 11).coerceAtLeast(450)) { spawn(); last = now }
                pulse += .12f
                val x = tx*w; val y = ty*h
                p.style = Paint.Style.STROKE; p.strokeWidth = 3f; p.color = red
                c.drawCircle(x, y, radius + sin(pulse.toDouble()).toFloat()*4f, p)
                p.style = Paint.Style.FILL; p.color = Color.argb(45, 255, 45, 55)
                c.drawCircle(x, y, radius, p)
                p.color = Color.WHITE
                c.drawCircle(x, y, 4f, p)
                postInvalidateDelayed(32)
            } else {
                p.style = Paint.Style.FILL; p.color = Color.LTGRAY; p.textSize = 13f
                p.textAlign = Paint.Align.CENTER
                c.drawText("TAP START TRAINING", w/2, h/2 + r + 34f, p)
            }
        }
        override fun onTouchEvent(e: MotionEvent): Boolean {
            if (e.action == MotionEvent.ACTION_DOWN && running) {
                val dx = e.x - tx*width; val dy = e.y - ty*height
                if (hypot(dx, dy) <= radius * 1.5f) hits++ else misses++
                updateStats(); spawn(); invalidate(); return true
            }
            return true
        }
    }
}
