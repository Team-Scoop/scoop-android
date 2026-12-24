package com.hachiware.scoop.domain.edit.model

/** 편집 캔버스와 저장·공유하는 결과물의 크기다. 사진 비율과 상관없이 스토리 비율로 고정한다. */
data class ExportSize(
    val width: Int,
    val height: Int,
) {
    val aspectRatio: Float get() = width.toFloat() / height

    companion object {
        val Story = ExportSize(width = 1080, height = 1920)
    }
}
