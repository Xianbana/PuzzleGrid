package com.puzzle.grid

import android.content.Context
import android.util.AttributeSet
import android.widget.GridLayout
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class PuzzleGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : GridLayout(context, attrs, defStyleAttr) {

	var autoSpan: Boolean = true
	var maxAutoSpanCount: Int = 3
	var spanCount: Int = 3
		set(value) {
			field = value
			columnCount = value
			requestLayout()
		}

	var variationMode: VariationMode
		get() = PuzzleEdgeManager.mode
		set(value) { PuzzleEdgeManager.mode = value }

	var variationSeed: Long
		get() = PuzzleEdgeManager.seed
		set(value) { PuzzleEdgeManager.seed = value }

	private var items: List<PuzzleCellData> = emptyList()
	private var onCellClick: ((index: Int, cell: PuzzleCellData, view: PuzzleRectView) -> Unit)? = null

	fun setItems(items: List<PuzzleCellData>) {
		this.items = items
		render()
	}

	fun setOnCellClick(listener: ((index: Int, cell: PuzzleCellData, view: PuzzleRectView) -> Unit)?) {
		this.onCellClick = listener
	}

	private fun computeAutoColumns(size: Int): Int {
		if (size <= 0) return 1
		val ideal = ceil(sqrt(size.toDouble())).toInt().coerceAtLeast(1)
		return min(maxAutoSpanCount, max(1, ideal))
	}

	private fun render() {
		removeAllViews()
		if (items.isEmpty()) return

		val size = items.size
		val cols = if (autoSpan) computeAutoColumns(size) else spanCount
		columnCount = cols
		val rows = (size + cols - 1) / cols
		val edges = PuzzleEdgeManager.generateEdges(size, cols)

		for (i in 0 until size) {
			val r = i / cols
			val c = i % cols
			val cell = items[i]
			val view = PuzzleRectView(context)

			cell.baseColor?.let { view.setPuzzleColor(it) }
			view.setOverlayIconResource(cell.iconResId)
			view.setOverlayText(cell.title.toString())

			val e = edges[r][c]
			view.topState = e.top
			view.rightState = e.right
			view.bottomState = e.bottom
			view.leftState = e.left

			val lastRowItemCount = size - (rows - 1) * cols
			val isLastRow = r == rows - 1
			val isLastCol = c == cols - 1
			view.setCornerRadius(0, if (r == 0 && c == 0) 20f else 0f)
			view.setCornerRadius(1, if (r == 0 && isLastCol) 20f else 0f)
			view.setCornerRadius(2, if (isLastRow && c == 0) 20f else 0f)
			val isExistingLastRowCol = if (isLastRow) (c < lastRowItemCount) else true
			view.setCornerRadius(3, if (isLastRow && isLastCol && isExistingLastRowCol) 20f else 0f)

			val lp = LayoutParams().apply {
				width = LayoutParams.WRAP_CONTENT
				height = LayoutParams.WRAP_CONTENT
				rowSpec = spec(r, 1f)
				columnSpec = spec(c, 1f)
				setMargins(0, 0, 0, 0)
			}
			view.setPadding(0, 0, 0, 0)
			view.translationZ = (rows - r).toFloat()
			view.setOnClickListener { onCellClick?.invoke(i, cell, view) }
			addView(view, lp)
		}

		post { updateChildSizes() }
	}

	private fun updateChildSizes() {
		if (childCount == 0) return
		val cols = columnCount.takeIf { it > 0 } ?: return
		val totalWidth = width - paddingLeft - paddingRight
		if (totalWidth <= 0) return
		val cell = totalWidth / cols
		for (i in 0 until childCount) {
			val v = getChildAt(i)
			val lp = v.layoutParams as LayoutParams
			lp.width = cell
			lp.height = cell
			v.layoutParams = lp
		}
		requestLayout()
	}

	override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
		super.onSizeChanged(w, h, oldw, oldh)
		updateChildSizes()
	}
}
