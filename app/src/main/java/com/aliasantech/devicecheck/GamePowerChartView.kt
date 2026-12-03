package com.aliasantech.devicecheck

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.max
import kotlin.math.min

data class PowerMetric(
    val label: String,
    val score: Int?
)

class GamePowerChartView(
    context: Context,
    private val metrics: List<PowerMetric>
) : View(context) {

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF263449.toInt()
        textSize = dp(11f)
        textAlign = Paint.Align.CENTER
    }

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE8EDF4.toInt()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (metrics.isEmpty()) return

        val count = metrics.size
        val slotWidth = width.toFloat() / count
        val barWidth = min(dp(25f), slotWidth * 0.42f)
        val top = dp(24f)
        val bottom = height - dp(37f)
        val barHeight = max(dp(10f), bottom - top)

        metrics.forEachIndexed { index, metric ->
            val centerX = slotWidth * (index + 0.5f)
            val rect = RectF(
                centerX - barWidth / 2f,
                top,
                centerX + barWidth / 2f,
                bottom
            )

            canvas.drawRoundRect(rect, dp(7f), dp(7f), trackPaint)

            if (metric.score != null) {
                val score = metric.score.coerceIn(0, 100)
                val filledHeight = barHeight * score / 100f
                val fill = RectF(
                    rect.left,
                    bottom - filledHeight,
                    rect.right,
                    bottom
                )
                barPaint.color = when {
                    score >= 75 -> 0xFF25A56A.toInt()
                    score >= 45 -> 0xFFE0A126.toInt()
                    else -> 0xFFD65A52.toInt()
                }
                canvas.drawRoundRect(fill, dp(7f), dp(7f), barPaint)
                canvas.drawText("$score٪", centerX, top - dp(7f), textPaint)
            } else {
                textPaint.color = 0xFF8A929E.toInt()
                canvas.drawText("—", centerX, top - dp(7f), textPaint)
                textPaint.color = 0xFF263449.toInt()
            }

            canvas.drawText(metric.label, centerX, height - dp(12f), textPaint)
        }
    }

    private fun dp(value: Float): Float =
        value * resources.displayMetrics.density
}
