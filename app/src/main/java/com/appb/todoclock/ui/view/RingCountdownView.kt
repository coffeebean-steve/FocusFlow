package com.appb.todoclock.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.appb.todoclock.R
import kotlin.math.min

class RingCountdownView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // 画笔：背景圆环
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    // 画笔：进度圆环
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND // 圆头，更美观
    }

    // 默认配置
    private var strokeWidth = 20f
    private var rectF = RectF()

    // 数据
    private var maxProgress: Long = 100
    private var currentProgress: Long = 0

    init {
        // 读取 xml 属性
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.RingCountdownView)

        val bgColor = typedArray.getColor(
            R.styleable.RingCountdownView_ringBackgroundColor,
            Color.parseColor("#E0E0E0") // 默认浅灰色
        )
        val progColor = typedArray.getColor(
            R.styleable.RingCountdownView_ringProgressColor,
            Color.parseColor("#6200EE") // 默认紫色
        )
        strokeWidth = typedArray.getDimension(
            R.styleable.RingCountdownView_ringStrokeWidth,
            20f
        )

        typedArray.recycle()

        // 应用配置到画笔
        backgroundPaint.color = bgColor
        backgroundPaint.strokeWidth = strokeWidth

        progressPaint.color = progColor
        progressPaint.strokeWidth = strokeWidth
    }

    // 当 View 大小确定后调用
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        // 计算绘制区域。需要减去半个画笔宽度，防止边缘被切掉
        val padding = strokeWidth / 2
        val size = min(w, h)

        // 让圆环居中
        val left = (w - size) / 2f + padding
        val top = (h - size) / 2f + padding
        val right = left + size - padding * 2
        val bottom = top + size - padding * 2

        rectF.set(left, top, right, bottom)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 1. 绘制完整的背景圆环
        canvas.drawOval(rectF, backgroundPaint)

        // 2. 绘制进度圆弧
        if (maxProgress > 0) {
            val sweepAngle = 360f * (currentProgress.toFloat() / maxProgress.toFloat())
            // startAngle = -90 (从顶部开始)
            // sweepAngle = 扫过的角度
            // useCenter = false (我们要画弧线，不是扇形)
            canvas.drawArc(rectF, -90f, sweepAngle, false, progressPaint)
        }
    }

    /**
     * 供外部调用的更新方法
     * @param max 总时长 (毫秒)
     * @param current 当前剩余时长 (毫秒)
     */
    fun updateData(max: Long, current: Long) {
        this.maxProgress = max
        this.currentProgress = current

        // 强制重绘，触发 onDraw
        invalidate()
    }
}