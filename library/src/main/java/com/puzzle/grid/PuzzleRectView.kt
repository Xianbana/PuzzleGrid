package com.puzzle.grid

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import androidx.core.content.ContextCompat
import android.graphics.drawable.Drawable
import android.graphics.drawable.BitmapDrawable
import android.view.View
import androidx.core.graphics.toColorInt

class PuzzleRectView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ========== 全局可调参数 ==========
    /** 圆的半径比例（相对于矩形大小）*/
    var circleRadiusRatio: Float = 0.15f // rectSize / 4f
        set(value) {
            field = value
            invalidate()
            requestLayout()
        }

    /** 凸出/凹陷的偏移比例（相对于圆的半径）*/
    var bulgeOffsetRatio: Float = 0.556f  // 1 / 1.8f，可以调整这个值来控制偏移量
        set(value) {
            field = value
            invalidate()
            requestLayout()
        }
    // ========== 全局可调参数结束 ==========

    // 基础矩形颜色
    private val rectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = "#4ECDC4".toColorInt()
    }

    // 凹陷（用于可视化，如果你想显示为不同颜色）
    private val concavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = "#FF0000".toColorInt()
    }

    // 控制4个边的凹凸状态：0=平直, 1=凸出, -1=凹陷
    var topState: Int = 0
        set(value) {
            field = value
            invalidate()
            requestLayout()
        }

    var rightState: Int = 1
        set(value) {
            field = value
            invalidate()
            requestLayout()
        }

    var bottomState: Int = 0
        set(value) {
            field = value
            invalidate()
            requestLayout()
        }

    var leftState: Int = -1
        set(value) {
            field = value
            invalidate()
            requestLayout()
        }

    /** 半圆偏移比例（相对于 radius）——用于控制圆心是否往外偏移 */
    var circleOffsetRatio: Float = 0f
        set(value) {
            field = value
            invalidate()
            requestLayout()
        }

    // 四个角的圆角半径（单位：dp）
    private var topLeftCornerRadius: Float = 20f
    private var topRightCornerRadius: Float = 20f
    private var bottomLeftCornerRadius: Float = 20f
    private var bottomRightCornerRadius: Float = 20f

    fun setPuzzleColor(color: Int) {
        rectPaint.color = color
        invalidate()
    }

    // ========== 图片绘制支持 ==========
    private var imageBitmap: Bitmap? = null

    fun setImageResource(resId: Int) {
        val bm = BitmapFactory.decodeResource(resources, resId)
        imageBitmap = bm
        invalidate()
    }

    // ========== 覆盖层：正圆 + 图标 + 文本 ==========
    private var overlayIconBitmap: Bitmap? = null
    private var overlayIconResId: Int? = null
    private var overlayText: String? = null

    // 尺寸（单位：dp / sp）
    var overlayCircleDiameterDp: Float = 50f
        set(value) {
            field = value
            invalidate()
        }
    var overlayIconSizeDp: Float = 30f
        set(value) {
            field = value
            regenerateOverlayIconBitmap()
            invalidate()
        }
    var overlayTextSizeSp: Float = 12f
        set(value) {
            field = value
            overlayTextPaint.textSize = sp(value)
            invalidate()
        }
    var overlayTextSpacingDp: Float = 8f
        set(value) {
            field = value
            invalidate()
        }

    /** 覆盖层圆形徽章的填充画笔 */
    private val overlayCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    /** 文本画笔，负责控制颜色、字号、对齐方式等属性 */
    private val overlayTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = sp(12f)
        textAlign = Paint.Align.CENTER
    }

    /** 是否加粗显示覆盖层文本 */
    private var overlayTextBoldInternal: Boolean = false
        set(value) {
            field = value
            overlayTextPaint.isFakeBoldText = value
            invalidate()
        }

    /** 自定义字体（Typeface），可用于设置不同字形 */
    private var overlayTextTypefaceInternal: Typeface? = null
        set(value) {
            field = value
            overlayTextPaint.typeface = value
            invalidate()
        }

    /** 设置覆盖层图标资源，并根据图标尺寸重建位图 */
    fun setOverlayIconResource(resId: Int) {
        overlayIconResId = resId
        regenerateOverlayIconBitmap()
        invalidate()
    }

    /** 设置覆盖层文本内容 */
    fun setOverlayText(text: String?) {
        overlayText = text
        invalidate()
    }

    /** 设置覆盖层文本颜色 */
    fun setOverlayTextColor(color: Int) {
        overlayTextPaint.color = color
        invalidate()
    }

    /** 设置覆盖层文本字号（单位：sp） */
    fun setOverlayTextSize(sizeSp: Float) {
        overlayTextSizeSp = sizeSp
    }

    /** 设置覆盖层文本是否加粗 */
    fun setOverlayTextBold(isBold: Boolean) {
        overlayTextBoldInternal = isBold
    }

    /** 设置覆盖层文本使用的字体 */
    fun setOverlayTextTypeface(typeface: Typeface?) {
        overlayTextTypefaceInternal = typeface
    }

    /** 设置覆盖层圆形徽章的填充颜色 */
    fun setOverlayCircleColor(color: Int) {
        overlayCirclePaint.color = color
        invalidate()
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
    private fun sp(value: Float): Float = value * resources.displayMetrics.scaledDensity

    private fun regenerateOverlayIconBitmap() {
        val resId = overlayIconResId ?: return
        val d = ContextCompat.getDrawable(context, resId) ?: return
        val size = dp(overlayIconSizeDp).toInt().coerceAtLeast(1)
        overlayIconBitmap = drawableToBitmap(d, size, size)
    }

    private fun drawableToBitmap(drawable: Drawable, width: Int, height: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val bm = drawable.bitmap
            if (bm.width == width && bm.height == height) return bm
            return Bitmap.createScaledBitmap(bm, width, height, true)
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, width, height)
        drawable.draw(canvas)
        return bitmap
    }

    /**
     * 设置指定角的圆角半径
     * @param corner 角的位置 (0=左上, 1=右上, 2=左下, 3=右下)
     * @param radiusDp 圆角半径，单位dp
     */
    fun setCornerRadius(corner: Int, radiusDp: Float) {
        when (corner) {
            0 -> topLeftCornerRadius = radiusDp
            1 -> topRightCornerRadius = radiusDp
            2 -> bottomLeftCornerRadius = radiusDp
            3 -> bottomRightCornerRadius = radiusDp
        }
        invalidate()
    }

    /**
     * 获取指定角的圆角半径
     * @param corner 角的位置 (0=左上, 1=右上, 2=左下, 3=右下)
     * @return 圆角半径，单位dp
     */
    fun getCornerRadius(corner: Int): Float {
        return when (corner) {
            0 -> topLeftCornerRadius
            1 -> topRightCornerRadius
            2 -> bottomLeftCornerRadius
            3 -> bottomRightCornerRadius
            else -> 0f
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // 尊重父容器尺寸，避免与布局约束产生缝隙
        val finalWidth = MeasureSpec.getSize(widthMeasureSpec)
        val finalHeight = MeasureSpec.getSize(heightMeasureSpec)
        setMeasuredDimension(finalWidth, finalHeight)
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val rectWidth = width.toFloat()
        val rectHeight = height.toFloat()
        val baseSize = minOf(rectWidth, rectHeight)
        val radius = baseSize * circleRadiusRatio
        val offset = radius * circleOffsetRatio
        val bulgeOffset = radius * bulgeOffsetRatio

        // 计算左上 margin：如果左/上是凸出，需要留出 radius + bulgeOffset 空间，避免被裁切
        val leftMargin = 0f
        val topMargin = 0f

        // 矩形边界
        val rectLeft = leftMargin
        val rectTop = topMargin
        val rectRight = rectLeft + rectWidth
        val rectBottom = rectTop + rectHeight

        // 基础矩形 path - 使用圆角矩形
        val rectPath = Path()
        val rectF = RectF(rectLeft, rectTop, rectRight, rectBottom)
        
        // 将dp转换为px
        val density = resources.displayMetrics.density
        val topLeftRadiusPx = topLeftCornerRadius * density
        val topRightRadiusPx = topRightCornerRadius * density
        val bottomLeftRadiusPx = bottomLeftCornerRadius * density
        val bottomRightRadiusPx = bottomRightCornerRadius * density
        
        val radii = floatArrayOf(
            topLeftRadiusPx, topLeftRadiusPx,     // 左上角
            topRightRadiusPx, topRightRadiusPx,   // 右上角
            bottomRightRadiusPx, bottomRightRadiusPx, // 右下角
            bottomLeftRadiusPx, bottomLeftRadiusPx     // 左下角
        )
        
        rectPath.addRoundRect(rectF, radii, Path.Direction.CW)

        // 临时 path 用于 union / difference
        val temp = Path()

        // ----------------
        // 凸出（UNION）
        // 根据位置添加偏移量：右边凸出向右偏移，左边凸出向左偏移，上边凸出向上偏移，下边凸出向下偏移
        // ----------------

        // top bulge（圆心向外偏移，凸出插入到上一块）
        if (topState == 1) {
            temp.reset()
            val cx = rectLeft + rectWidth / 2f
            val cy = rectTop - bulgeOffset
            temp.addCircle(cx, cy, radius, Path.Direction.CW)
            rectPath.op(temp, Path.Op.UNION)
        }

        // bottom bulge
        if (bottomState == 1) {
            temp.reset()
            val cx = rectLeft + rectWidth / 2f
            val cy = rectBottom + bulgeOffset
            temp.addCircle(cx, cy, radius, Path.Direction.CW)
            rectPath.op(temp, Path.Op.UNION)
        }

        // left bulge
        if (leftState == 1) {
            temp.reset()
            val cx = rectLeft - bulgeOffset
            val cy = rectTop + rectHeight / 2f
            temp.addCircle(cx, cy, radius, Path.Direction.CW)
            rectPath.op(temp, Path.Op.UNION)
        }

        // right bulge
        if (rightState == 1) {
            temp.reset()
            val cx = rectRight + bulgeOffset
            val cy = rectTop + rectHeight / 2f
            temp.addCircle(cx, cy, radius, Path.Direction.CW)
            rectPath.op(temp, Path.Op.UNION)
        }

        // ----------------
        // 凹陷（DIFFERENCE）——在矩形上挖掉半圆
        // 根据位置添加偏移量：右边凹陷向左偏移，左边凹陷向右偏移，上边凹陷向下偏移，下边凹陷向上偏移
        // ----------------

        // top concave
        if (topState == -1) {
            temp.reset()
            val cx = rectLeft + rectWidth / 2f
            val cy = rectTop + bulgeOffset
            temp.addCircle(cx, cy, radius, Path.Direction.CW)
            rectPath.op(temp, Path.Op.DIFFERENCE)
        }

        // bottom concave
        if (bottomState == -1) {
            temp.reset()
            val cx = rectLeft + rectWidth / 2f
            val cy = rectBottom - bulgeOffset
            temp.addCircle(cx, cy, radius, Path.Direction.CW)
            rectPath.op(temp, Path.Op.DIFFERENCE)
        }

        // left concave
        if (leftState == -1) {
            temp.reset()
            val cx = rectLeft + bulgeOffset
            val cy = rectTop + rectHeight / 2f
            temp.addCircle(cx, cy, radius, Path.Direction.CW)
            rectPath.op(temp, Path.Op.DIFFERENCE)
        }

        // right concave
        if (rightState == -1) {
            temp.reset()
            val cx = rectRight - bulgeOffset
            val cy = rectTop + rectHeight / 2f
            temp.addCircle(cx, cy, radius, Path.Direction.CW)
            rectPath.op(temp, Path.Op.DIFFERENCE)
        }

        // 预留凸出边界避免被自身裁剪：如果边为凸出，向内平移基础方块，使凸出部分露出
        val drawPath = Path(rectPath)
        // 绘制底色
        canvas.drawPath(drawPath, rectPaint)

        // 在形状内部绘制图片
        imageBitmap?.let { bm ->
            val save = canvas.save()
            canvas.clipPath(rectPath)

            val destRect = RectF(rectLeft, rectTop, rectRight, rectBottom)
            // 居中裁剪，按短边等比填充
            val scale = maxOf(destRect.width() / bm.width, destRect.height() / bm.height)
            val drawW = bm.width * scale
            val drawH = bm.height * scale
            val left = destRect.centerX() - drawW / 2f
            val top = destRect.centerY() - drawH / 2f
            val dst = RectF(left, top, left + drawW, top + drawH)
            val src = Rect(0, 0, bm.width, bm.height)
            canvas.drawBitmap(bm, src, dst, null)

            canvas.restoreToCount(save)
        }

        // ========== 覆盖层绘制：正圆 + 图标 + 文本 ==========
        val circleDiameterPx = dp(overlayCircleDiameterDp)
        val circleRadiusPx = circleDiameterPx / 2f
        val iconSizePx = dp(overlayIconSizeDp)
        val spacingPx = dp(overlayTextSpacingDp)

        val cx = rectLeft + rectWidth / 2f
        // 顶部位置在高度的 0.3 处开始绘制
        val circleTop = rectTop + rectHeight * 0.3f
        val cy = circleTop + circleRadiusPx

        // 圆和图标限制在拼图形状内部
        run {
            val save = canvas.save()
            canvas.clipPath(rectPath)
            canvas.drawCircle(cx, cy, circleRadiusPx, overlayCirclePaint)
            overlayIconBitmap?.let { ib ->
                val dst = RectF(
                    cx - iconSizePx / 2f,
                    cy - iconSizePx / 2f,
                    cx + iconSizePx / 2f,
                    cy + iconSizePx / 2f
                )
                val src = Rect(0, 0, ib.width, ib.height)
                canvas.drawBitmap(ib, src, dst, null)
            }
            canvas.restoreToCount(save)
        }

        // 文本在最前层绘制（不再受拼图形状 clip 限制，避免被自身凹槽裁切）
        overlayText?.takeIf { it.isNotEmpty() }?.let { text ->
            val topY = cy + circleRadiusPx + spacingPx
            val fm = overlayTextPaint.fontMetrics
            val baseline = topY - fm.ascent
            canvas.drawText(text, cx, baseline, overlayTextPaint)
        }


    }
}
