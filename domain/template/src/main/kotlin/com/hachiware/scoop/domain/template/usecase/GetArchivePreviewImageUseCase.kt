package com.hachiware.scoop.domain.template.usecase

import com.hachiware.scoop.data.template.repository.TemplateRepository
import javax.inject.Inject

/** 보관함 탭에서 사용할 프리뷰 이미지 리소스를 조회하는 유스케이스. */
class GetArchivePreviewImageUseCase @Inject constructor(
    private val repository: TemplateRepository,
) {
    suspend operator fun invoke(): Int =
        repository.getArchivePreviewImage()
}
