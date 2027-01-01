package com.hachiware.scoop.feature.archive.impl

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.core.ui.network.retryOnNetworkError
import com.hachiware.scoop.domain.archive.model.ArchiveSortOrder
import com.hachiware.scoop.domain.archive.usecase.GetArchiveSortOrdersUseCase
import com.hachiware.scoop.domain.archive.usecase.SaveStickerSortOrderUseCase
import com.hachiware.scoop.domain.archive.usecase.SaveTemplateSortOrderUseCase
import com.hachiware.scoop.domain.sticker.model.Usage
import com.hachiware.scoop.domain.sticker.usecase.DeleteMyStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.GetSavedStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.ObserveMyStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.ObserveUsageCountsUseCase
import com.hachiware.scoop.domain.sticker.usecase.RecordUsageUseCase
import com.hachiware.scoop.domain.sticker.usecase.RemoveSavedStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplateStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplatesUseCase
import com.hachiware.scoop.domain.template.usecase.RemoveArchivedTemplatesUseCase
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveDeletion
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveEvent
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveList
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveListQuery
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveReducer
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSideEffect
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

private const val DeleteUndoMillis = 2_000L
private const val StickerFailureMillis = 2_000L
private const val StickerCopiedMillis = 2_000L
private const val MyStickersRetryMillis = 3_000L
private const val RemovalMaxRetries = 2

/** 보관함 화면의 상태를 관리한다. */
@HiltViewModel
internal class ArchiveViewModel @Inject constructor(
    getSortOrders: GetArchiveSortOrdersUseCase,
    private val saveStickerSortOrder: SaveStickerSortOrderUseCase,
    private val saveTemplateSortOrder: SaveTemplateSortOrderUseCase,
    private val getSavedStickers: GetSavedStickersUseCase,
    private val removeSavedStickers: RemoveSavedStickersUseCase,
    observeMyStickers: ObserveMyStickersUseCase,
    private val deleteMyStickers: DeleteMyStickersUseCase,
    private val getArchivedTemplates: GetArchivedTemplatesUseCase,
    private val removeArchivedTemplates: RemoveArchivedTemplatesUseCase,
    private val getArchivedTemplateStickers: GetArchivedTemplateStickersUseCase,
    observeUsageCounts: ObserveUsageCountsUseCase,
    private val recordUsage: RecordUsageUseCase,
) : BaseViewModel<ArchiveUiState, ArchiveEvent, ArchiveSideEffect>(
    initialState = ArchiveUiState(),
    reducer = ArchiveReducer(),
) {
    private var lastDeletionId = 0
    private val isVisible = MutableStateFlow(value = false)
    private val undoneDeletionIds = mutableSetOf<Int>()
    private var stickerFailureExpiryJob: Job? = null
    private var stickerCopiedExpiryJob: Job? = null

    init {
        // 저장한 기준으로 정렬한 목록이 처음부터 보이도록 목록은 정렬 기준을 읽은 다음에 보여 준다.
        val sortOrdersJob = viewModelScope.launch {
            try {
                sendEvent(event = ArchiveEvent.SortOrdersLoaded(sortOrders = getSortOrders()))
            } catch (exception: IOException) {
                Log.w("ArchiveViewModel", "정렬 기준을 읽지 못해 최근 순으로 보여 준다.", exception)
            }
        }
        viewModelScope.launch {
            observeUsageCounts()
                .catch { exception ->
                    Log.w("ArchiveViewModel", "사용 횟수를 읽지 못해 자주 쓴 순도 최근 순으로 보여 준다.", exception)
                }
                .collect { usageCounts -> sendEvent(event = ArchiveEvent.UsageCountsChanged(usageCounts = usageCounts)) }
        }
        viewModelScope.launch {
            sortOrdersJob.join()
            // 정렬 방향이 바뀌거나 삭제가 성공하면 앞선 요청을 취소하고 다시 불러온다.
            collectWhileVisible(
                select = ArchiveUiState::savedStickersQuery,
                action = ::loadSavedStickers,
            )
        }
        viewModelScope.launch {
            sortOrdersJob.join()
            // 기기 저장소를 읽지 못해도 저장한 스티커와 템플릿은 쓸 수 있게 한다.
            observeMyStickers()
                // 저장소가 회복되면 새로 만든 스티커가 보이도록 읽기 오류는 간격을 두고 다시 시도한다.
                .retryWhen { cause, attempt ->
                    if (cause !is IOException) return@retryWhen false
                    if (attempt == 0L) Log.w("ArchiveViewModel", "내 스티커를 읽지 못해 다시 시도한다.", cause)
                    delay(timeMillis = MyStickersRetryMillis)
                    true
                }
                .catch { exception -> Log.w("ArchiveViewModel", "내 스티커를 읽지 못했다.", exception) }
                .collect { stickers -> sendEvent(event = ArchiveEvent.MyStickersChanged(stickers = stickers)) }
        }
        viewModelScope.launch {
            sortOrdersJob.join()
            collectWhileVisible(
                select = ArchiveUiState::templatesQuery,
                action = ::loadTemplates,
            )
        }
        viewModelScope.launch {
            collectWhileVisible(
                select = { state -> state.openTemplateKey },
                action = { templateKey -> loadTemplateStickers(templateKey = templateKey) },
            )
        }
    }

    /** 화면을 벗어나면 조회와 재시도를 멈추고, 돌아오면 다시 불러온다. */
    fun onVisibilityChange(isVisible: Boolean) {
        this.isVisible.value = isVisible
    }

    fun onTabClick(tab: ArchiveTab) {
        sendEvent(event = ArchiveEvent.TabClicked(tab = tab))
    }

    fun onStickerFilterClick(filter: ArchiveStickerFilter) {
        sendEvent(event = ArchiveEvent.StickerFilterClicked(filter = filter))
    }

    fun onSortClick() {
        sendEvent(event = ArchiveEvent.SortClicked)
    }

    fun onSortDismiss() {
        sendEvent(event = ArchiveEvent.SortDismissed)
    }

    fun onSortOrderSelect(sortOrder: ArchiveSortOrder) {
        val tab = uiState.value.selectedTab
        sendEvent(event = ArchiveEvent.SortOrderChanged(tab = tab, sortOrder = sortOrder))

        viewModelScope.launch {
            try {
                when (tab) {
                    ArchiveTab.Sticker -> saveStickerSortOrder(sortOrder = sortOrder)
                    ArchiveTab.Template -> saveTemplateSortOrder(sortOrder = sortOrder)
                }
            } catch (exception: IOException) {
                Log.w("ArchiveViewModel", "정렬 기준을 저장하지 못했다.", exception)
            }
        }
    }

    fun onItemClick(list: ArchiveList, key: String) {
        sendEvent(event = ArchiveEvent.ItemClicked(list = list, key = key))
    }

    fun onItemLongClick(list: ArchiveList, key: String) {
        sendEvent(event = ArchiveEvent.ItemLongClicked(list = list, key = key))
    }

    fun onPreviewDismiss() {
        sendEvent(event = ArchiveEvent.PreviewDismissed)
    }

    fun onTemplateDetailClose() {
        sendEvent(event = ArchiveEvent.TemplateDetailClosed)
    }

    fun onStickerCopied() {
        sendEvent(event = ArchiveEvent.StickerCopied)

        stickerCopiedExpiryJob?.cancel()
        stickerCopiedExpiryJob = viewModelScope.launch {
            delay(timeMillis = StickerCopiedMillis)
            sendEvent(event = ArchiveEvent.StickerCopiedToastExpired)
        }
    }

    fun onStickerUseClick(stickers: List<ArchiveStickerItem>, usage: Usage) {
        sendEvent(event = ArchiveEvent.StickerUseClicked(stickers = stickers, usage = usage))
    }

    /** 클립보드에 복사하거나 꾸밀 사진을 고르면 사용한 것으로 센다. */
    fun onUsed(usage: Usage) {
        viewModelScope.launch { recordUsage(usage = usage) }
    }

    fun onCreateStickerClick() {
        sendEvent(event = ArchiveEvent.CreateStickerClicked)
    }

    fun onStickersPrepared() {
        sendEvent(event = ArchiveEvent.StickersPrepared)
    }

    fun onStickerPreparationFail() {
        sendEvent(event = ArchiveEvent.StickerPreparationFailed)

        stickerFailureExpiryJob?.cancel()
        stickerFailureExpiryJob = viewModelScope.launch {
            delay(timeMillis = StickerFailureMillis)
            sendEvent(event = ArchiveEvent.StickerFailureExpired)
        }
    }

    fun onPhotoPickerClose() {
        sendEvent(event = ArchiveEvent.PhotoPickerClosed)
    }

    fun onSelectAllClick() {
        sendEvent(event = ArchiveEvent.SelectAllClicked)
    }

    fun onSelectionCancel() {
        sendEvent(event = ArchiveEvent.SelectionCancelled)
    }

    fun onDeleteClick() {
        val state = uiState.value
        if (state.selectedKeys.isEmpty()) return
        val deletionId = ++lastDeletionId
        sendEvent(event = ArchiveEvent.DeleteClicked(deletionId = deletionId))
        // 영구 삭제는 확인 시트에서 이어진다. 앞서 뺀 항목의 실행 취소 시간은 그대로 둔다.
        if (state.needsDeleteConfirm) return

        val deletion = ArchiveDeletion(id = deletionId, list = state.visibleList, keys = state.selectedKeys)
        // 다음 삭제가 시작돼도 멈추지 않아, 앞선 삭제도 제시간에 서버에 반영된다.
        viewModelScope.launch {
            try {
                delay(timeMillis = DeleteUndoMillis)
                sendEvent(event = ArchiveEvent.DeletionExpired(deletionId = deletionId))
            } finally {
                // 시간이 끝나기 전에 ViewModel이 사라져도 실행 취소하지 않은 삭제는 반영한다.
                if (deletionId !in undoneDeletionIds) {
                    withContext(context = NonCancellable) { removeFromArchive(deletion = deletion) }
                }
            }
        }
    }

    fun onDeleteDismiss() {
        sendEvent(event = ArchiveEvent.DeleteDismissed)
    }

    fun onDeleteConfirm() {
        val state = uiState.value
        if (!state.isDeleteConfirmVisible) return
        val keys = state.selectedKeys
        sendEvent(event = ArchiveEvent.DeleteConfirmed(keys = keys))

        viewModelScope.launch {
            val failedKeys = try {
                deleteMyStickers(ids = keys)
            } catch (exception: IOException) {
                Log.w("ArchiveViewModel", "내 스티커를 지우지 못했다.", exception)
                keys
            }
            if (failedKeys.isNotEmpty()) {
                sendEvent(event = ArchiveEvent.DeletionFailed(list = ArchiveList.MySticker, keys = failedKeys))
            }
        }
    }

    fun onDeleteUndo() {
        val deletion = uiState.value.pendingDeletion ?: return
        undoneDeletionIds += deletion.id
        sendEvent(event = ArchiveEvent.DeleteUndone)
    }

    /** 화면이 보이는 동안 [select]한 값이 바뀔 때마다 앞선 [action]을 취소하고 새로 실행한다. `null`이면 취소만 한다. */
    private suspend fun <T : Any> collectWhileVisible(
        select: (ArchiveUiState) -> T?,
        action: suspend (T) -> Unit,
    ) {
        combine(flow = isVisible, flow2 = uiState.map { state -> select(state) }) { isVisible, value ->
            value.takeIf { isVisible }
        }
            .distinctUntilChanged()
            .collectLatest { value -> if (value != null) action(value) }
    }

    private suspend fun loadSavedStickers(query: ArchiveListQuery) {
        val stickers = loadOrNull(target = "보관한 스티커") {
            getSavedStickers(oldestFirst = query.oldestFirst)
        } ?: return
        sendEvent(event = ArchiveEvent.SavedStickersLoaded(stickers = stickers, query = query))
    }

    private suspend fun loadTemplates(query: ArchiveListQuery) {
        val templates = loadOrNull(target = "보관한 템플릿") {
            getArchivedTemplates(oldestFirst = query.oldestFirst)
        } ?: return
        sendEvent(event = ArchiveEvent.TemplatesLoaded(templates = templates, query = query))
    }

    private suspend fun loadTemplateStickers(templateKey: String) {
        val stickers = loadOrNull(target = "템플릿에 적용된 스티커") {
            getArchivedTemplateStickers(templateId = templateKey.toLong())
        } ?: return
        sendEvent(event = ArchiveEvent.TemplateStickersLoaded(templateKey = templateKey, stickers = stickers))
    }

    private suspend fun removeFromArchive(deletion: ArchiveDeletion) {
        val ids = deletion.keys.map { key -> key.toLong() }.toSet()
        try {
            retryOnNetworkError(maxRetries = RemovalMaxRetries) {
                when (deletion.list) {
                    ArchiveList.SavedSticker -> removeSavedStickers(ids = ids)
                    ArchiveList.Template -> removeArchivedTemplates(ids = ids)
                    // 나만의 스티커는 실행 취소 없이 onDeleteConfirm에서 지운다.
                    ArchiveList.MySticker -> Unit
                }
            }
            sendEvent(event = ArchiveEvent.DeletionSynced(list = deletion.list, keys = deletion.keys))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            // TODO: 실패 안내가 정해지면 보여 준다. 지금은 목록에 되돌리기만 한다.
            Log.w("ArchiveViewModel", "보관함에서 빼지 못했다.", exception)
            sendEvent(event = ArchiveEvent.DeletionFailed(list = deletion.list, keys = deletion.keys))
        }
    }

    /** 연결이 안 되면 될 때까지 재시도한다. 다시 시도해도 소용없는 오류면 이전 목록을 유지하도록 `null`을 반환한다. */
    // TODO: 불러오는 중과 실패 화면이 정해지면 보여 준다. 5xx와 429도 재시도할지 함께 정한다.
    private suspend fun <T : Any> loadOrNull(target: String, load: suspend () -> T): T? =
        try {
            retryOnNetworkError(
                onRetry = { cause, retryCount ->
                    if (retryCount == 1) Log.w("ArchiveViewModel", "$target 목록을 불러오지 못해 다시 시도한다.", cause)
                },
                block = load,
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.w("ArchiveViewModel", "$target 목록을 불러오지 못했다.", exception)
            null
        }
}
