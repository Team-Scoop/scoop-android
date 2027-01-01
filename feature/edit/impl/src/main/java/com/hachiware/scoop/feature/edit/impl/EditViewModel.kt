package com.hachiware.scoop.feature.edit.impl

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.core.ui.mvi.StateInMode
import com.hachiware.scoop.core.ui.network.retryOnNetworkError
import com.hachiware.scoop.domain.edit.model.EditDocument
import com.hachiware.scoop.domain.edit.model.EditHistory
import com.hachiware.scoop.domain.edit.model.StickerTransform
import com.hachiware.scoop.domain.edit.usecase.CreateShareImageUseCase
import com.hachiware.scoop.domain.edit.usecase.GetEditUseCase
import com.hachiware.scoop.domain.edit.usecase.SaveEditImageUseCase
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.domain.sticker.usecase.GetSavedStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.GetStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.ObserveMyStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.RecordUsageUseCase
import com.hachiware.scoop.domain.template.model.TemplateMood
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplatesUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateDetailStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplateStickerPlacementsUseCase
import com.hachiware.scoop.domain.template.usecase.GetTemplatesByMoodsUseCase
import com.hachiware.scoop.feature.edit.api.EditKey
import com.hachiware.scoop.feature.edit.impl.contract.EditEvent
import com.hachiware.scoop.feature.edit.impl.contract.EditReducer
import com.hachiware.scoop.feature.edit.impl.contract.EditSideEffect
import com.hachiware.scoop.feature.edit.impl.contract.EditUiState
import com.hachiware.scoop.feature.edit.impl.contract.RemoteStickerRequest
import com.hachiware.scoop.feature.edit.impl.contract.StickerTab
import com.hachiware.scoop.feature.edit.impl.export.EditExport
import com.hachiware.scoop.feature.edit.impl.export.EditImageRenderer
import com.hachiware.scoop.feature.edit.impl.sticker.fileStickerKey
import com.hachiware.scoop.feature.edit.impl.sticker.requireRemoteSticker
import com.hachiware.scoop.feature.edit.impl.sticker.resourceStickerKey
import com.hachiware.scoop.feature.edit.impl.sticker.stickerUrl
import com.hachiware.scoop.feature.edit.impl.sticker.toStickerPlacements
import com.hachiware.scoop.feature.edit.impl.sticker.urlStickerKey
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/** 사용자가 기다리는 동작이라 목록 조회와 달리 몇 번만 다시 시도한다. */
private const val UserActionMaxRetries = 2

@HiltViewModel(assistedFactory = EditViewModel.Factory::class)
internal class EditViewModel @AssistedInject constructor(
    @Assisted key: EditKey,
    private val getEditUseCase: GetEditUseCase,
    private val saveEditImageUseCase: SaveEditImageUseCase,
    private val createShareImageUseCase: CreateShareImageUseCase,
    private val imageRenderer: EditImageRenderer,
    private val observeMyStickersUseCase: ObserveMyStickersUseCase,
    private val getSavedStickersUseCase: GetSavedStickersUseCase,
    private val getStickersUseCase: GetStickersUseCase,
    private val getArchivedTemplatesUseCase: GetArchivedTemplatesUseCase,
    private val getTemplatesByMoodsUseCase: GetTemplatesByMoodsUseCase,
    private val getTemplateStickerPlacementsUseCase: GetTemplateStickerPlacementsUseCase,
    private val getTemplateDetailStickersUseCase: GetTemplateDetailStickersUseCase,
    private val recordUsageUseCase: RecordUsageUseCase,
) : BaseViewModel<EditUiState, EditEvent, EditSideEffect>(
    // 진입할 때 받은 스티커는 시작 상태이므로 실행 취소 대상이 아니다.
    initialState = EditUiState(
        imageUri = key.imageUri,
        history = EditHistory(present = key.toInitialDocument()),
    ),
    reducer = EditReducer(),
    // 가져오기 화면이 위에 있는 동안 저장한 스티커도, 돌아오는 첫 화면부터 목록에 있어야 전환이 이어진다.
    stateInMode = StateInMode.LAZILY,
) {
    private var hasRequestedEdit = false
    private var templateJob: Job? = null
    private val remoteStickerJobs = SupervisorJob(parent = viewModelScope.coroutineContext.job)
    private val isVisible = MutableStateFlow(value = false)

    init {
        viewModelScope.launch {
            combine(flow = isVisible, flow2 = uiState) { isVisible, state ->
                isVisible && state.isSavedStickersVisible
            }
                .distinctUntilChanged()
                .collectLatest { shouldLoad -> if (shouldLoad) loadSavedStickers() }
        }
        viewModelScope.launch {
            combine(flow = isVisible, flow2 = uiState) { isVisible, state ->
                isVisible && state.isCatalogStickersVisible
            }
                .distinctUntilChanged()
                .collectLatest { shouldLoad -> if (shouldLoad) loadCatalogStickers() }
        }
        viewModelScope.launch {
            combine(flow = isVisible, flow2 = uiState) { isVisible, state ->
                isVisible && state.isSavedTemplatesVisible
            }
                .distinctUntilChanged()
                .collectLatest { shouldLoad -> if (shouldLoad) loadSavedTemplates() }
        }
        viewModelScope.launch {
            combine(flow = isVisible, flow2 = uiState) { isVisible, state ->
                isVisible && state.isMoodTemplatesVisible
            }
                .distinctUntilChanged()
                .collectLatest { shouldLoad -> if (shouldLoad) loadMoodTemplates() }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(key: EditKey): EditViewModel
    }

    override fun initialize() {
        if (hasRequestedEdit) return

        hasRequestedEdit = true
        sendEvent(event = EditEvent.RequestEdit)
    }

    fun loadEdit() {
        viewModelScope.launch {
            val edit = getEditUseCase()
            sendEvent(event = EditEvent.EditLoaded(title = edit.title))
        }
    }

    fun observeMyStickers() {
        viewModelScope.launch {
            observeMyStickersUseCase()
                .catch { exception -> Log.w("EditViewModel", "내 스티커를 읽지 못했다.", exception) }
                .collect { stickers -> sendEvent(event = EditEvent.MyStickersLoaded(stickers = stickers)) }
        }
    }

    /** 화면을 벗어나면 조회와 재시도를 멈추고, 돌아오면 다시 불러온다. */
    fun onVisibilityChange(isVisible: Boolean) {
        this.isVisible.value = isVisible
    }

    private suspend fun loadSavedStickers() = loadUntilConnected(name = "보관한 스티커") {
        EditEvent.SavedStickersLoaded(stickers = getSavedStickersUseCase(oldestFirst = false))
    }

    /** 모든 카테고리를 한 번에 받으므로 카테고리를 옮겨 다녀도 다시 조회하지 않는다. */
    private suspend fun loadCatalogStickers() = loadUntilConnected(name = "카탈로그 스티커") {
        EditEvent.CatalogStickersLoaded(stickers = getStickersUseCase())
    }

    private suspend fun loadSavedTemplates() = loadUntilConnected(name = "보관한 템플릿") {
        EditEvent.SavedTemplatesLoaded(templates = getArchivedTemplatesUseCase(oldestFirst = false))
    }

    /** 모든 무드를 한 번에 받으므로 무드를 옮겨 다녀도 다시 조회하지 않는다. */
    // TODO: 추후 페이지네이션 추가 시 무드별 조회로 변경
    private suspend fun loadMoodTemplates() = loadUntilConnected(name = "무드별 템플릿") {
        EditEvent.MoodTemplatesLoaded(groups = getTemplatesByMoodsUseCase(moods = TemplateMood.entries))
    }

    /** 연결이 안 되면 될 때까지 재시도한다. 다시 시도해도 소용없는 오류면 이전 목록을 유지한다. */
    // TODO: 불러오는 중, 빈 목록, 실패 화면 추후 추가
    private suspend fun loadUntilConnected(name: String, load: suspend () -> EditEvent) {
        try {
            val event = retryOnNetworkError(
                onRetry = { cause, retryCount ->
                    if (retryCount == 1) Log.w("EditViewModel", "$name 목록을 불러오지 못해 다시 시도한다.", cause)
                },
                block = load,
            )
            sendEvent(event = event)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.w("EditViewModel", "$name 목록을 불러오지 못했다.", exception)
        }
    }

    /** 다른 템플릿을 이어서 누르면 마지막에 누른 것만 적용한다. */
    // TODO: 적용하는 중과 실패 안내 추후 추가
    fun loadTemplateStickers(templateId: Long) {
        templateJob?.cancel()
        templateJob = viewModelScope.launch {
            try {
                val placements = retryOnNetworkError(maxRetries = UserActionMaxRetries) {
                    getTemplateStickerPlacementsUseCase(templateId = templateId)
                }
                // 빈 템플릿으로 바꾸면 놓여 있던 스티커만 사라진다.
                check(value = placements.isNotEmpty()) { "템플릿에 스티커가 없다: $templateId" }
                val stickers = retryOnNetworkError(maxRetries = UserActionMaxRetries) {
                    placements.toStickerPlacements()
                }
                sendEvent(
                    event = EditEvent.TemplateStickersReady(templateId = templateId, stickers = stickers),
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("EditViewModel", "템플릿을 적용하지 못했다.", exception)
                sendEvent(event = EditEvent.TemplateApplyFailed(templateId = templateId))
            }
        }
    }

    fun cancelTemplateStickers() {
        templateJob?.cancel()
    }

    // TODO: 받는 중과 실패 안내 추후 추가
    fun loadRemoteSticker(request: RemoteStickerRequest) {
        val url = requireNotNull(value = stickerUrl(stickerKey = request.stickerKey))
        viewModelScope.launch(context = remoteStickerJobs) {
            try {
                retryOnNetworkError(maxRetries = UserActionMaxRetries) { requireRemoteSticker(url = url) }
                sendEvent(event = EditEvent.RemoteStickerReady(request = request))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("EditViewModel", "스티커 이미지를 받지 못해 놓지 않는다.", exception)
                sendEvent(event = EditEvent.RemoteStickerFailed(request = request))
            }
        }
    }

    fun cancelRemoteStickers() {
        remoteStickerJobs.cancelChildren()
    }

    fun recordStickerUsage(usage: Usage) {
        viewModelScope.launch { recordUsageUseCase(usage = usage) }
    }

    /** 배치 응답에는 스티커 ID가 없어 따로 조회한다. 조회하지 못하면 템플릿만 센다. */
    fun recordTemplateUsage(templateId: Long) {
        viewModelScope.launch {
            recordUsageUseCase(usage = Usage.Template(templateId = templateId, stickerIds = emptySet()))
            val stickerIds = try {
                retryOnNetworkError(maxRetries = UserActionMaxRetries) {
                    getTemplateDetailStickersUseCase(templateId = templateId)
                }.map { sticker -> sticker.id }.toSet()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("EditViewModel", "템플릿에 포함된 스티커를 몰라 템플릿만 센다.", exception)
                emptySet()
            }
            stickerIds.forEach { stickerId ->
                recordUsageUseCase(usage = Usage.CatalogSticker(stickerId = stickerId))
            }
        }
    }

    fun loadPhotoColors(imageUri: String) {
        viewModelScope.launch {
            try {
                val colors = imageRenderer.loadPhotoColors(imageUri = imageUri)
                sendEvent(event = EditEvent.PhotoColorsLoaded(colors = colors))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w("EditViewModel", "사진의 색을 읽지 못했다.", exception)
            }
        }
    }

    fun saveImage(export: EditExport) {
        viewModelScope.launch {
            try {
                val image = imageRenderer.render(export = export)
                val savedUri = saveEditImageUseCase(image = image)
                sendEvent(event = EditEvent.SaveSucceeded(imageUri = savedUri))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("EditViewModel", "사진 저장에 실패했다.", exception)
                sendEvent(event = EditEvent.SaveFailed)
            }
        }
    }

    fun createStoryImage(export: EditExport) {
        createShareImage(export = export) { shareUri ->
            EditEvent.ShareImageReady(imageUri = shareUri)
        }
    }

    fun createShareSheetImage(export: EditExport) {
        createShareImage(export = export) { shareUri ->
            EditEvent.ShareSheetImageReady(imageUri = shareUri)
        }
    }

    /** 저장되는 사진과 같은 결과물을 다른 앱으로 보내기 위해 캐시에 만든다. */
    private fun createShareImage(
        export: EditExport,
        readyEvent: (shareUri: String) -> EditEvent,
    ) {
        viewModelScope.launch {
            try {
                val image = imageRenderer.render(export = export)
                val shareUri = createShareImageUseCase(image = image)
                sendEvent(event = readyEvent(shareUri))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("EditViewModel", "공유할 이미지를 만들지 못했다.", exception)
                sendEvent(event = EditEvent.ShareFailed)
            }
        }
    }

    fun onShareClick() {
        sendEvent(event = EditEvent.ShareSheetClicked)
    }

    fun onInstagramShareClick(isInstagramInstalled: Boolean) {
        sendEvent(event = EditEvent.InstagramShareClicked(isInstagramInstalled = isInstagramInstalled))
    }

    fun onShareFail() {
        sendEvent(event = EditEvent.ShareFailed)
    }

    fun onInstagramPopupDismiss() {
        sendEvent(event = EditEvent.InstagramPopupDismissed)
    }

    fun onPlayStoreClick() {
        sendEvent(event = EditEvent.PlayStoreClicked)
    }

    fun onSavePhotoClick() {
        sendEvent(event = EditEvent.SaveClicked)
    }

    fun onSaveResultDismiss() {
        sendEvent(event = EditEvent.SaveResultDismissed)
    }

    fun onOpenSavedImageClick() {
        sendEvent(event = EditEvent.OpenSavedImageClicked)
    }

    fun onNextClick() {
        sendEvent(event = EditEvent.NextClicked)
    }

    fun onBackClick() {
        sendEvent(event = EditEvent.BackClicked)
    }

    fun onExitPopupDismiss() {
        sendEvent(event = EditEvent.ExitPopupDismissed)
    }

    fun onExitConfirm() {
        sendEvent(event = EditEvent.ExitConfirmed)
    }

    fun onStickerToolClick() {
        sendEvent(event = EditEvent.StickerToolClicked)
    }

    fun onTemplateToolClick() {
        sendEvent(event = EditEvent.TemplateToolClicked)
    }

    fun onTemplateMoodClick(mood: TemplateMood?) {
        sendEvent(event = EditEvent.TemplateMoodClicked(mood = mood))
    }

    fun onTemplateSelect(templateId: Long) {
        sendEvent(event = EditEvent.TemplateClicked(templateId = templateId))
    }

    fun onStickerTabClick(tab: StickerTab) {
        sendEvent(event = EditEvent.StickerTabClicked(tab = tab))
    }

    fun onStickerAdd(stickerKey: String, stickerId: Long?) {
        sendEvent(
            event = if (stickerId != null) {
                EditEvent.RemoteStickerClicked(
                    request = RemoteStickerRequest(stickerKey = stickerKey, stickerId = stickerId),
                )
            } else {
                EditEvent.StickerAdded(stickerKey = stickerKey)
            },
        )
    }

    fun onStickerGestureStart(id: Long) {
        sendEvent(event = EditEvent.StickerGestureStarted(id = id))
    }

    fun onStickerTransformCommit(id: Long, transform: StickerTransform, bringToFront: Boolean) {
        sendEvent(
            event = EditEvent.StickerTransformCommitted(
                id = id,
                transform = transform,
                bringToFront = bringToFront,
            ),
        )
    }

    fun onPhotoTransformCommit(transform: StickerTransform) {
        sendEvent(event = EditEvent.PhotoTransformCommitted(transform = transform))
    }

    fun onStickerOverflow() {
        sendEvent(event = EditEvent.StickerOverflowed)
    }

    fun onOverflowWarningDismiss() {
        sendEvent(event = EditEvent.OverflowWarningDismissed)
    }

    fun onStickerDuplicateClick(id: Long) {
        sendEvent(event = EditEvent.StickerDuplicateClicked(id = id))
    }

    fun onStickerDelete(id: Long) {
        sendEvent(event = EditEvent.StickerDeleted(id = id))
    }

    fun onCanvasTap() {
        sendEvent(event = EditEvent.CanvasTapped)
    }

    fun onUndoClick() {
        sendEvent(event = EditEvent.UndoClicked)
    }

    fun onRedoClick() {
        sendEvent(event = EditEvent.RedoClicked)
    }

    fun onTitleChanged(title: String) {
        sendEvent(event = EditEvent.TitleChanged(title = title))
    }
}

private fun EditKey.toInitialDocument(): EditDocument =
    stickers.fold(initial = EditDocument()) { document, sticker ->
        val stickerKey = sticker.imagePath?.let { path -> fileStickerKey(path = path) }
            ?: sticker.imageUrl?.let { url -> urlStickerKey(url = url) }
            ?: resourceStickerKey(imageResId = requireNotNull(value = sticker.imageResId))
        val position = sticker.position
        if (position == null) {
            document.addSticker(stickerKey = stickerKey)
        } else {
            document.addStickerAt(
                stickerKey = stickerKey,
                centerX = position.x,
                centerY = position.y
            )
        }
    }
