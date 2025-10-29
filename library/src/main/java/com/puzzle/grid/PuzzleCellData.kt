package com.puzzle.grid

import androidx.annotation.ColorInt

data class PuzzleCellData(
    val iconResId: Int,
    val title: CharSequence,
    @ColorInt val baseColor: Int? = null
)


