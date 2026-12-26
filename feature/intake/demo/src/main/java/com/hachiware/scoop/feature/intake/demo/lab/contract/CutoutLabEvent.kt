package com.hachiware.scoop.feature.intake.demo.lab.contract

import android.graphics.Bitmap
import com.hachiware.scoop.feature.intake.demo.lab.CutoutOptions
import com.hachiware.scoop.feature.intake.demo.lab.CutoutResult
import com.hachiware.scoop.feature.intake.demo.lab.DragPath
import com.hachiware.scoop.feature.intake.demo.lab.Preparation
import com.hachiware.scoop.feature.intake.demo.lab.Prompt
import com.hachiware.scoop.feature.intake.demo.lab.PromptPoint

internal sealed interface CutoutLabEvent {
    data class ImagesPicked(val imageUris: List<String>) : CutoutLabEvent
    data class IndexChanged(val index: Int) : CutoutLabEvent
    data class Tapped(val point: PromptPoint) : CutoutLabEvent
    data class Dragged(val path: DragPath) : CutoutLabEvent
    data class OptionsChanged(val options: CutoutOptions) : CutoutLabEvent
    data class ViewChanged(val view: LabView) : CutoutLabEvent

    /** 작업의 결과. [photoId]가 지금 사진과 다르면 무시한다. */
    sealed interface WorkEvent : CutoutLabEvent {
        val photoId: Int
    }

    data class ImageLoaded(override val photoId: Int, val image: Bitmap) : WorkEvent
    data class PreparationFinished(
        override val photoId: Int,
        val preparation: Preparation,
    ) : WorkEvent

    data class PreparationFailed(override val photoId: Int) : WorkEvent

    /** [prompt]는 객체를 찾는 데 쓴 입력이다. */
    data class ObjectExtracted(
        override val photoId: Int,
        val prompt: Prompt,
        val result: CutoutResult,
    ) : WorkEvent

    data class ObjectNotFound(override val photoId: Int) : WorkEvent
    data class ExtractionFailed(override val photoId: Int) : WorkEvent
}
