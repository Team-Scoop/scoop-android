package com.hachiware.scoop.feature.archive.impl

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.hachiware.scoop.core.ui.mvi.BaseViewModel
import com.hachiware.scoop.domain.archive.usecase.GetArchiveSortOrdersUseCase
import com.hachiware.scoop.domain.archive.usecase.SaveStickerSortOrderUseCase
import com.hachiware.scoop.domain.archive.usecase.SaveTemplateSortOrderUseCase
import com.hachiware.scoop.domain.sticker.usecase.DeleteMyStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.GetSavedStickersUseCase
import com.hachiware.scoop.domain.sticker.usecase.ObserveMyStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplateStickersUseCase
import com.hachiware.scoop.domain.template.usecase.GetArchivedTemplatesUseCase
import com.hachiware.scoop.feature.archive.impl.component.ArchiveStickerItem
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveEvent
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveList
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveReducer
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveSideEffect
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveStickerFilter
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveTab
import com.hachiware.scoop.feature.archive.impl.contract.ArchiveUiState
import com.hachiware.scoop.feature.archive.impl.contract.next
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

private const val DeleteUndoMillis = 2_000L
private const val StickerFailureMillis = 2_000L
private const val StickerCopiedMillis = 2_000L
private const val MyStickersRetryMillis = 3_000L

/** 보관함 화면의 상태를 관리한다. */
@HiltViewModel
internal class ArchiveViewModel @Inject constructor(
    getSortOrders: GetArchiveSortOrdersUseCase,
    private val saveStickerSortOrder: SaveStickerSortOrderUseCase,
    private val saveTemplateSortOrder: SaveTemplateSortOrderUseCase,
    getSavedStickers: GetSavedStickersUseCase,
    observeMyStickers: ObserveMyStickersUseCase,
    private val deleteMyStickers: DeleteMyStickersUseCase,
    getArchivedTemplates: GetArchivedTemplatesUseCase,
    private val getArchivedTemplateStickers: GetArchivedTemplateStickersUseCase,
) : BaseViewModel<ArchiveUiState, ArchiveEvent, ArchiveSideEffect>(
    initialState = ArchiveUiState(),
    reducer = ArchiveReducer(),
) {
    private var lastDeletionId = 0
    private var deletionExpiryJob: Job? = null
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
            val stickers = getSavedStickers()
            sortOrdersJob.join()
            sendEvent(event = ArchiveEvent.SavedStickersLoaded(stickers = stickers))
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
            val templates = getArchivedTemplates()
            sortOrdersJob.join()
            sendEvent(event = ArchiveEvent.TemplatesLoaded(templates = templates))
        }
    }

    fun onTabClick(tab: ArchiveTab) {
        sendEvent(event = ArchiveEvent.TabClicked(tab = tab))
    }

    fun onStickerFilterClick(filter: ArchiveStickerFilter) {
        sendEvent(event = ArchiveEvent.StickerFilterClicked(filter = filter))
    }

    // 지금은 정렬 시트 없이 누를 때마다 기준만 순환한다.
    fun onSortClick() {
        val state = uiState.value
        val tab = state.selectedTab
        val sortOrder = state.sortOrder.next()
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
        val opensTemplate = list == ArchiveList.Template && !uiState.value.isSelectionMode
        sendEvent(event = ArchiveEvent.ItemClicked(list = list, key = key))
        if (opensTemplate) loadTemplateStickers(templateKey = key)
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

    fun onStickerUseClick(stickers: List<ArchiveStickerItem>) {
        sendEvent(event = ArchiveEvent.StickerUseClicked(stickers = stickers))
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

        deletionExpiryJob?.cancel()
        deletionExpiryJob = viewModelScope.launch {
            delay(timeMillis = DeleteUndoMillis)
            // TODO: 보관 해제 API가 확정되면 확정된 삭제를 유스케이스로 반영한다.
            //  다음 삭제에 밀려 확정되는 삭제와, 시간이 끝나기 전에 ViewModel이 사라지는 경우도 함께 처리한다.
            sendEvent(event = ArchiveEvent.DeletionExpired(deletionId = deletionId))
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
                sendEvent(event = ArchiveEvent.MyStickerDeletionFailed(keys = failedKeys))
            }
        }
    }

    fun onDeleteUndo() {
        deletionExpiryJob?.cancel()
        sendEvent(event = ArchiveEvent.DeleteUndone)
    }

    private fun loadTemplateStickers(templateKey: String) {
        viewModelScope.launch {
            sendEvent(
                event = ArchiveEvent.TemplateStickersLoaded(
                    templateKey = templateKey,
                    stickers = getArchivedTemplateStickers(templateId = templateKey.toLong()),
                ),
            )
        }
    }
}
