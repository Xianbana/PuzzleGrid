# PuzzleGrid Library

`PuzzleRectView` 是一个自定义的拼图块 `View`，可以绘制基础矩形、凹凸连接口、图片覆盖以及居中的圆形图标与文本。

## 快速开始

```kotlin
val puzzleRectView = findViewById<PuzzleRectView>(R.id.puzzleRect)

puzzleRectView.apply {
    setPuzzleColor(Color.parseColor("#4ECDC4"))
    setOverlayIconResource(R.drawable.ic_star)
    setOverlayText("Demo")

    // 文本属性（类似 TextView）
    setOverlayTextColor(Color.BLACK)
    setOverlayTextSize(14f)      // 单位：sp
    setOverlayTextBold(true)
}
```

布局中直接引用：

```xml
<com.puzzle.grid.PuzzleRectView
    android:id="@+id/puzzleRect"
    android:layout_width="120dp"
    android:layout_height="120dp" />
```

## 文本相关 API

- `setOverlayText(text: String?)`：设置覆盖层文本内容。
- `setOverlayTextColor(color: Int)`：设置文本颜色。
- `setOverlayTextSize(sizeSp: Float)`：设置文本字号（sp）。
- `setOverlayTextBold(isBold: Boolean)`：设置是否加粗，内部使用 `Paint.isFakeBoldText`。
- `setOverlayTextTypeface(typeface: Typeface?)`：自定义字体。
- `overlayTextSpacingDp`：调整文本距离圆形徽章的间距（dp）。

如果需要更深入的自定义，可以直接访问 `overlayTextPaint` 的对应 setter 或扩展更多方法。

## 其它常用设置

- `setPuzzleColor(color: Int)`：设置拼图块底色。
- `setOverlayCircleColor(color: Int)`：调整覆盖层圆的颜色。
- `setOverlayIconResource(resId: Int)`、`overlayIconSizeDp`：设置覆盖层图标及大小。
- `setImageResource(resId: Int)`：在拼图形状内部填充位图。
- `circleRadiusRatio`、`bulgeOffsetRatio`：控制凹凸接口的形状比例。
- `setCornerRadius(corner: Int, radiusDp: Float)`：单独调节四个圆角。

更多细节请参考 `library/src/main/java/com/puzzle/grid/PuzzleRectView.kt`。


