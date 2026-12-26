package com.hachiware.scoop.feature.intake.demo.lab.contract

import android.graphics.Bitmap
import com.hachiware.scoop.feature.intake.demo.lab.CutoutMethod
import com.hachiware.scoop.feature.intake.demo.lab.CutoutOptions
import com.hachiware.scoop.feature.intake.demo.lab.DragJudgement
import com.hachiware.scoop.feature.intake.demo.lab.Prompt

internal sealed interface CutoutLabSideEffect {
    data class PrepareImage(
        val photoId: Int,
        val imageUri: String,
        val method: CutoutMethod,
    ) : CutoutLabSideEffect

    data class ExtractObject(
        val photoId: Int,
        val image: Bitmap,
        val prompt: Prompt,
        val options: CutoutOptions,
    ) : CutoutLabSideEffect

    data class LogDragJudgement(val judgement: DragJudgement) : CutoutLabSideEffect
}
