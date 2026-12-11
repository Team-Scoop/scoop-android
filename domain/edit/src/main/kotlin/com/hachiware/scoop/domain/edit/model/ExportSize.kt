package com.hachiware.scoop.domain.edit.model

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

data class ExportSize(
    val width: Int,
    val height: Int,
) {
    fun fitInside(bounds: ExportSize): ExportSize {
        val scale = min(a = bounds.width.toFloat() / width, b = bounds.height.toFloat() / height)
        return ExportSize(
            width = (width * scale).roundToInt().coerceAtLeast(minimumValue = 1),
            height = (height * scale).roundToInt().coerceAtLeast(minimumValue = 1),
        )
    }

    companion object {
        private const val SquareSide = 1080
        private const val StoryWidth = 1080
        private const val StoryHeight = 1920
        private const val OriginalLongSide = 1920

        private const val SquareRatio = 1f
        private const val StoryRatio = StoryWidth.toFloat() / StoryHeight

        private const val RatioTolerance = 0.01f

        val Story = ExportSize(width = StoryWidth, height = StoryHeight)

        fun of(canvasWidth: Int, canvasHeight: Int): ExportSize {
            require(value = canvasWidth > 0 && canvasHeight > 0)
            val ratio = canvasWidth.toFloat() / canvasHeight
            return when {
                ratio.isCloseTo(target = SquareRatio) -> ExportSize(width = SquareSide, height = SquareSide)
                ratio.isCloseTo(target = StoryRatio) -> Story
                ratio >= SquareRatio -> ExportSize(
                    width = OriginalLongSide,
                    height = (OriginalLongSide / ratio).roundToInt().coerceAtLeast(minimumValue = 1),
                )

                else -> ExportSize(
                    width = (OriginalLongSide * ratio).roundToInt().coerceAtLeast(minimumValue = 1),
                    height = OriginalLongSide,
                )
            }
        }

        private fun Float.isCloseTo(target: Float): Boolean = abs(x = this - target) <= target * RatioTolerance
    }
}
