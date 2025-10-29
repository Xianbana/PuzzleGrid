## PuzzleGrid

一个轻量的 Android 自定义拼图网格组件库，帮助你快速构建“拼图式”网格 UI：

- 提供容器 `PuzzleGridView`，自动根据项数计算列数，渲染正方形格子
- 提供单元格 `PuzzleRectView`，支持凹/凸边缘、圆角、图片填充、圆形徽章、图标与文本
- 内置边缘生成器，支持稳定/随机两种变体模式
- 纯 Kotlin、零外部依赖（仅依赖 AndroidX/Material），`minSdk 24`

[JitPack 版本](https://jitpack.io/#Xianbana/PuzzleGrid) · [示例 App 在 `app/` 模块]


### 预览

你可以运行仓库中的 `app` 模块查看示例效果。欢迎在 PR 中补充 GIF 截图到本节。


## 安装

推荐通过 JitPack 引入（Kotlin DSL 示例）：

1) 在你的根 `settings.gradle.kts` 中添加仓库：

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

2) 在需要使用的模块 `build.gradle.kts` 中添加依赖：

```kotlin
dependencies {
    implementation("com.github.Xianbana:PuzzleGrid:1.0.0") // 建议使用 JitPack 页面上的最新版本
}
```

如果你 fork 了项目并自行发布，也可通过在 `library/build.gradle.kts` 设置 `groupId/artifactId/version` 来自定义坐标（项目已配置 `maven-publish`）。


## 快速开始

布局中添加 `PuzzleGridView`：

```xml
<com.puzzle.grid.PuzzleGridView
    android:id="@+id/puzzleGrid"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:clipChildren="false"
    android:clipToPadding="false"/>
```

在 Activity/Fragment 中设置数据：

```kotlin
val grid = findViewById<com.puzzle.grid.PuzzleGridView>(R.id.puzzleGrid)
grid.variationMode = com.puzzle.grid.VariationMode.STABLE  // 或 RANDOM
grid.variationSeed = 2025L                                  // STABLE 模式下可复现

val cells = listOf(
    com.puzzle.grid.PuzzleCellData(R.drawable.ic_delete, "删除", android.graphics.Color.parseColor("#F44336")),
    com.puzzle.grid.PuzzleCellData(R.drawable.ic_move,   "移动", android.graphics.Color.parseColor("#FF9800")),
    com.puzzle.grid.PuzzleCellData(R.drawable.ic_photo,  "图片", android.graphics.Color.parseColor("#FFC107"))
)

grid.setItems(cells)
grid.setOnCellClick { index, cell, view ->
    android.widget.Toast.makeText(this, "点击: ${cell.title}", android.widget.Toast.LENGTH_SHORT).show()
}
```

使用独立的 `PuzzleRectView`：

```xml
<com.puzzle.grid.PuzzleRectView
    android:id="@+id/puzzleRect"
    android:layout_width="120dp"
    android:layout_height="120dp"/>
```

```kotlin
val puzzleRectView = findViewById<com.puzzle.grid.PuzzleRectView>(R.id.puzzleRect)
puzzleRectView.apply {
    setPuzzleColor(android.graphics.Color.parseColor("#4ECDC4"))
    setOverlayIconResource(R.drawable.ic_star)
    setOverlayText("Demo")

    // 文本/样式
    setOverlayTextColor(android.graphics.Color.BLACK)
    setOverlayTextSize(14f)      // sp
    setOverlayTextBold(true)
    setOverlayCircleColor(android.graphics.Color.WHITE)

    // 尺寸/形状
    overlayIconSizeDp = 30f
    overlayTextSpacingDp = 8f
    circleRadiusRatio = 0.15f
    bulgeOffsetRatio = 0.556f
    setCornerRadius(0, 20f) // 左上圆角 20dp
}
```


## API 速览

### PuzzleGridView（容器）

- `autoSpan: Boolean`：是否根据项数自动计算列数，默认开启
- `maxAutoSpanCount: Int`：自动模式的列数上限，默认 3
- `spanCount: Int`：手动列数（当 `autoSpan=false` 时生效）
- `variationMode: VariationMode`：边缘生成模式，`STABLE`/`RANDOM`
- `variationSeed: Long`：稳定模式下的种子，用于复现
- `setItems(items: List<PuzzleCellData>)`：设置数据并渲染
- `setOnCellClick((index, cell, view) -> Unit)`：点击回调

说明：容器会将每个 `PuzzleCellData` 渲染为一个 `PuzzleRectView`，并根据栅格计算为正方形自适应尺寸。

### PuzzleRectView（单元格）

- 颜色/图片：`setPuzzleColor(int)`、`setImageResource(resId)`
- 徽章图标/文本：`setOverlayIconResource(resId)`、`setOverlayText(String?)`
- 文本样式：`setOverlayTextColor(int)`、`setOverlayTextSize(sp)`、`setOverlayTextBold(Boolean)`、`setOverlayTextTypeface(Typeface?)`、`overlayTextSpacingDp`
- 徽章样式：`setOverlayCircleColor(int)`、`overlayIconSizeDp`
- 形状参数：`circleRadiusRatio`、`bulgeOffsetRatio`、`circleOffsetRatio`
- 圆角：`setCornerRadius(corner: Int, radiusDp: Float)`、`getCornerRadius(corner)`
- 边缘状态：`topState/rightState/bottomState/leftState`（-1 凹、0 平、1 凸）

### 边缘生成（PuzzleEdgeManager）

- `VariationMode.STABLE`：在同一 `seed/size/cols` 下生成可复现的凹凸组合
- `VariationMode.RANDOM`：每次随机生成


## 兼容性与依赖

- Android `minSdk 24`
- 编译/目标：本仓库示例使用 `compileSdk 36`
- 语言：Kotlin（JVM 11），无额外第三方依赖


## ProGuard / R8

无需额外配置。库已提供 `consumer-rules.pro`。


## 贡献指南

欢迎提交 Issue 与 PR：

1. Fork 并创建特性分支
2. 运行 `app` 示例验证改动
3. 提交前尽量补充注释/示例

风格：遵循项目现有的 Kotlin 与资源命名风格，优先可读性。


## 许可证

本项目采用 MIT 许可证发布，详见 [LICENSE](LICENSE)。


## 致谢

感谢所有贡献者与使用者。如果本库对你有帮助，欢迎在 GitHub 上点亮 Star 支持一下！

