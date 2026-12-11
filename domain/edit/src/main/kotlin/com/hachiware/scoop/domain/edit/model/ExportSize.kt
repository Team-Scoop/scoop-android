package com.hachiware.scoop.domain.edit.model

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** 출력 이미지의 픽셀 크기다. */
data class ExportSize(
    val width: Int,
    val height: Int,
) {
    /** 비율을 유지해 [bounds] 안에 꽉 차게 맞춘 크기다. */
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

        /** 이 비율 오차 안이면 정해진 규격의 비율로 본다. */
        private const val RatioTolerance = 0.01f

        /** 인스타그램 스토리의 9:16 크기다. */
        val Story = ExportSize(width = StoryWidth, height = StoryHeight)

        /**
         * 캔버스 크기의 비율로 출력 크기를 정한다. 1:1은 1080×1080, 9:16은 1080×1920이고,
         * 그 밖의 비율은 긴 변을 1920px로 맞춰 비율을 유지한다. 캔버스가 작아도 같은 크기로 키운다.
         */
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
