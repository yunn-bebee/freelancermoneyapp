package com.example.freelancermoneyapp.ui.main

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

/**
 * Simple donut chart.
 * Draws slices with a hole in the middle and percentage labels on larger slices.
 */
class PieChartView(
    context: Context,
    private val values: List<Double>,
    private val colors: List<Int>
) : View(context) {

    private val slicePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }
    private val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        textSize = 36f
        isFakeBoldText = true
    }
    private val centerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
        textAlign = Paint.Align.CENTER
        textSize = 32f
    }

    private val arcRect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.isEmpty()) return

        val total = values.sum().takeIf { it > 0 } ?: return
        val size = minOf(width, height).toFloat()
        val strokeWidth = size * 0.22f
        val radius = (size - strokeWidth) / 2f
        val cx = width / 2f
        val cy = height / 2f

        arcRect.set(
            cx - radius,
            cy - radius,
            cx + radius,
            cy + radius
        )

        slicePaint.strokeWidth = strokeWidth

        var startAngle = -90f
        values.forEachIndexed { i, value ->
            val sweep = (value / total * 360).toFloat()
            slicePaint.color = colors[i % colors.size]
            canvas.drawArc(arcRect, startAngle, sweep, false, slicePaint)

            // Percentage label on larger slices
            if (sweep > 25f) {
                val midAngle = Math.toRadians((startAngle + sweep / 2).toDouble())
                val labelRadius = radius
                val x = cx + (labelRadius * Math.cos(midAngle)).toFloat()
                val y = cy + (labelRadius * Math.sin(midAngle)).toFloat() + textPaint.textSize / 3
                val pct = (value / total * 100).toInt()
                canvas.drawText("$pct%", x, y, textPaint)
            }
            startAngle += sweep
        }

        // Center hole + total text
        canvas.drawCircle(cx, cy, radius - strokeWidth / 2, holePaint)
        canvas.drawText("Total", cx, cy - 8, centerTextPaint)
        canvas.drawText(
            String.format("%.0f", total),
            cx,
            cy + centerTextPaint.textSize,
            centerTextPaint
        )
    }
}