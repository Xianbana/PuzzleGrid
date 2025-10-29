package com.puzzle.grid

import java.util.Random

data class EdgeStates(var top: Int = 0, var right: Int = 0, var bottom: Int = 0, var left: Int = 0)

enum class VariationMode { STABLE, RANDOM }

object PuzzleEdgeManager {
    var mode: VariationMode = VariationMode.STABLE
    var seed: Long = 2025L

    fun generateEdges(size: Int, cols: Int): Array<Array<EdgeStates>> {
        return generateEdges(size, cols, mode, seed)
    }

    fun generateEdges(size: Int, cols: Int, mode: VariationMode, seed: Long): Array<Array<EdgeStates>> {
        require(size > 0) { "size must be > 0" }
        require(cols > 0) { "cols must be > 0" }

        val rows = (size + cols - 1) / cols
        val edges = Array(rows) { Array(cols) { EdgeStates() } }

        val rng = when (mode) {
            VariationMode.STABLE -> Random(seed xor (size.toLong() shl 21) xor (cols.toLong() shl 7))
            VariationMode.RANDOM -> Random(System.nanoTime() xor (size.toLong() shl 19) xor (cols.toLong() shl 3))
        }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val lastRowItemCount = size - (rows - 1) * cols
                val exists = (r < rows - 1) || (c < lastRowItemCount)
                if (!exists) continue

                val e = edges[r][c]

                // 外边界平直
                if (r == 0) e.top = 0
                if (c == cols - 1) e.right = 0
                if (r == rows - 1) e.bottom = 0
                if (c == 0) e.left = 0

                // 内部边与邻居相反
                if (r > 0) {
                    e.top = -edges[r - 1][c].bottom
                }
                if (c > 0) {
                    e.left = -edges[r][c - 1].right
                }

                // 右/下边在未确定时按随机选择凹凸
                if (c < cols - 1 && e.right == 0) {
                    e.right = if (rng.nextBoolean()) 1 else -1
                }
                if (r < rows - 1 && e.bottom == 0) {
                    e.bottom = if (rng.nextBoolean()) 1 else -1
                }

                // 同步到相邻格
                if (c < cols - 1) {
                    val rightCellExists = (r < rows - 1) || ((c + 1) < lastRowItemCount)
                    if (rightCellExists) edges[r][c + 1].left = -e.right
                }
                if (r < rows - 1) {
                    edges[r + 1][c].top = -e.bottom
                }
            }
        }

        return edges
    }
}


