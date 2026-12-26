package com.hachiware.scoop.feature.home.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.hachiware.scoop.core.designsystem.color.ScoopColors
import com.hachiware.scoop.core.designsystem.component.ScoopCategoryLabelAccentPalette
import com.hachiware.scoop.core.designsystem.component.ScoopFoldedCategoryLabel

internal typealias TemplateLabelAccentPalette = ScoopCategoryLabelAccentPalette

private val TemplateLabelAccentPalettes: List<TemplateLabelAccentPalette> = listOf(
    TemplateLabelAccentPalette(
        containerColor = ScoopColors.accentBlue,
        foldColor = ScoopColors.accentBlueFold,
    ),
    TemplateLabelAccentPalette(
        containerColor = ScoopColors.accentPurple,
        foldColor = ScoopColors.accentPurpleFold,
    ),
    TemplateLabelAccentPalette(
        containerColor = ScoopColors.accentPink,
        foldColor = ScoopColors.accentPinkFold,
    ),
    TemplateLabelAccentPalette(
        containerColor = ScoopColors.accentOrange,
        foldColor = ScoopColors.accentOrangeFold,
    ),
)

/** 섹션 인덱스에 대응하는 순환 악센트 팔레트를 반환한다. */
internal fun templateLabelAccentPaletteFor(sectionIndex: Int): TemplateLabelAccentPalette {
    val safeIndex = sectionIndex.coerceAtLeast(minimumValue = 0)
    return TemplateLabelAccentPalettes[safeIndex % TemplateLabelAccentPalettes.size]
}

/**
 * 홈 상단에 고정되는 '현재 템플릿 표출 영역' 라벨.
 * 공용 [ScoopFoldedCategoryLabel]을 사용한다.
 */
@Composable
internal fun CurrentTemplateLabel(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = ScoopColors.accentBlue,
    foldColor: Color = ScoopColors.accentBlueFold,
    textColor: Color = ScoopColors.textOnBrand,
) {
    ScoopFoldedCategoryLabel(
        text = text,
        modifier = modifier,
        containerColor = containerColor,
        foldColor = foldColor,
        textColor = textColor,
    )
}
