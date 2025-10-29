package com.puzzle.demo

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.puzzle.grid.PuzzleCellData
import com.puzzle.grid.PuzzleGridView
import com.puzzle.grid.VariationMode

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupGrid()
    }

    private fun setupGrid() {
        val grid = findViewById<PuzzleGridView>(R.id.puzzleGrid)
        grid.variationMode = VariationMode.STABLE
        grid.variationSeed = 2025L

        val cells = listOf(
            PuzzleCellData(R.drawable.delete, getString(R.string.delete_type), getColor(R.color.vivid_red)),
            PuzzleCellData(R.drawable.move, getString(R.string.move_type), getColor(R.color.vivid_orange)),
            PuzzleCellData(R.drawable.large_image, getString(R.string.large_type), getColor(R.color.vivid_yellow)),
            PuzzleCellData(R.drawable.wall, getString(R.string.wall_type), getColor(R.color.vivid_green)),
            PuzzleCellData(R.drawable.camera, getString(R.string.camera_type), getColor(R.color.vivid_cyan)),
            PuzzleCellData(R.drawable.folder, getString(R.string.folder_type), getColor(R.color.vivid_blue)),
            PuzzleCellData(R.drawable.home_widget, getString(R.string.widget_type), getColor(R.color.vivid_indigo)),
            PuzzleCellData(R.drawable.rename, getString(R.string.rename_type), getColor(R.color.vivid_purple)),
            PuzzleCellData(R.drawable.rename, getString(R.string.rename_type), getColor(R.color.vivid_purple)),
            PuzzleCellData(R.drawable.custom_move, getString(R.string.custom_move_type), getColor(R.color.vivid_pink))
        )

        grid.setItems(cells)
        grid.setOnCellClick { index, cell, view ->
            android.widget.Toast.makeText(this, "点击: ${cell.title}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}