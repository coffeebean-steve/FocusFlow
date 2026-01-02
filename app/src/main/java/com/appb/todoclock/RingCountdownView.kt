package com.appb.todoclock

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

class RingCountdownView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0E0E0")
        style = Paint.Style.STROKE
        strokeWidth = 20f
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6200EE") // 主题色
        style = Paint.Style.STROKE
        strokeWidth = 20f
        strokeCap = Paint.Cap.ROUND
    }

    private var maxTime: Long = 100
    private var currentTime: Long = 0
    private val rectF = RectF()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val padding = 30f
        rectF.set(padding, padding, w - padding, h - padding)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // 1. 绘制背景圆环
        canvas.drawOval(rectF, backgroundPaint)

        // 2. 绘制进度圆弧
        val sweepAngle = 360f * (currentTime / maxTime.toFloat())
        // -90度开始（顶部），绘制 sweepAngle 角度
        canvas.drawArc(rectF, -90f, sweepAngle, false, progressPaint)
    }

    fun updateProgress(max: Long, current: Long) {
        this.maxTime = max
        this.currentTime = current
        invalidate() // 触发重绘
    }
}