package com.hachiware.scoop.feature.intake.demo.lab.contract

import android.graphics.Bitmap
import com.hachiware.scoop.feature.intake.demo.lab.CutoutOptions
import com.hachiware.scoop.feature.intake.demo.lab.CutoutResult
import com.hachiware.scoop.feature.intake.demo.lab.DragJudgement
import com.hachiware.scoop.feature.intake.demo.lab.Preparation
import com.hachiware.scoop.feature.intake.demo.lab.Prompt

internal enum class LabView(val label: String) {
    Coarse(label = "1차 마스크"),
    Final(label = "최종 마스크"),
    Cutout(label = "결과"),
}

internal data class CutoutLabUiState(
    val imageUris: List<String> = emptyList(),
    val index: Int = 0,
    /** 사진을 열 때마다 커진다. 이전 사진에서 시작한 작업의 늦은 결과를 가려내는 데 쓴다. */
    val photoId: Int = 0,
    val image: Bitmap? = null,
    val isPreparing: Boolean = false,
    val isExtracting: Boolean = false,
    val preparation: Preparation? = null,
    /** 사용자가 그린 그대로의 입력. 옵션을 바꾸면 이 입력으로 다시 찾는다. */
    val prompt: Prompt? = null,
    /** [result]를 찾은 입력. 올가미로 찾지 못해 칠하기로 찾았으면 [prompt]와 다르다. */
    val foundPrompt: Prompt? = null,
    val result: CutoutResult? = null,
    val options: CutoutOptions = CutoutOptions(),
    /** 마지막으로 끈 선의 판정. 탭했으면 null */
    val dragJudgement: DragJudgement? = null,
    val view: LabView = LabView.Final,
    val message: String? = null,
) {
    val isBusy: Boolean get() = isPreparing || isExtracting
}
