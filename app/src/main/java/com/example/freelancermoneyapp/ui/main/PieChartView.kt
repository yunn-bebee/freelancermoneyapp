package com.example.freelancermoneyapp.ui.main

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

/** Draws one slice per value, using the colour at the same position. */
class PieChartView(
    context: Context,
    private val values: List<Double>,
    private val colors: List<Int>
) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        val total = values.sum()
        val size = minOf(width, height).toFloat()
        val left = (width - size) / 2
        var start = -90f
        values.forEachIndexed { i, value ->
            val sweep = (value / total * 360).toFloat()
            paint.color = colors[i % colors.size]
            canvas.drawArc(left, 0f, left + size, size, start, sweep, true, paint)
            start += sweep
        }
    }
}
