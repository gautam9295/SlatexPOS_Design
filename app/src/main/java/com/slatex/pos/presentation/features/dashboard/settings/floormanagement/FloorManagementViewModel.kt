package com.slatex.pos.presentation.features.dashboard.settings.floormanagement

import android.content.Context
import android.graphics.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.core.utils.extensions.toBitmap
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.FloorManagementRepo
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.FloorList
import com.slatex.pos.presentation.component.snackbar.SnackbarType
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas.RectDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class FloorManagementViewModel @Inject constructor(
    private val repo: FloorManagementRepo,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FloorManagementUiState())
    val uiState: StateFlow<FloorManagementUiState> = _uiState

    private val _events = MutableSharedFlow<FloorManagementEvent>()
    val events = _events.asSharedFlow()
    private val allFloors = repo.getAllFloorFlowList()
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val allCanvas = repo.getAllCanvasFlowList()
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val tableList = repo.getAllTableFlowList()
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    val canvasBasedOnFloor: StateFlow<List<CanvasItem>> =
        uiState
            .map { state ->
                effectiveCanvasForFloor(state)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )



    // Emits the list of tables that:
    // 1. Belong to the currently selected floor
    // 2. Are NOT already placed on the canvas for that floor
    val tableFilterList = combine(
        tableList,
        uiState
    ) { tables, state ->

        val floorId = state.selectedFloor?.branchTableFloorId

        val canvasForFloor = effectiveCanvasForFloor(state)

        val canvasTableIds = canvasForFloor
            .map { it.tableNO }
            .toSet()

        tables
            .filter { it.branchTableFloorId == floorId }
            .filterNot { it.tableId in canvasTableIds }
    }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )



    init {
        combine(allFloors, allCanvas) { floors, canvas ->
            floors to canvas
        }.onEach { (floorList, canvasList) ->

            val bookedFloorIds = canvasList
                .filter { it.isBooked == true }
                .map { it.floorNo }
                .toSet()

            val updatedFloors = floorList.map { floor ->
                floor.copy(
                    isBook = bookedFloorIds.contains(floor.branchTableFloorId)
                )
            }

            _uiState.update { state ->

                val selectedFloor = updatedFloors
                    .firstOrNull {
                        it.branchTableFloorId ==
                                state.selectedFloor?.branchTableFloorId && !it.isBook
                    }
                    ?: updatedFloors.firstOrNull { !it.isBook }

                val floorId = selectedFloor?.branchTableFloorId

                val canvasForFloor =
                    canvasList.filter { it.floorNo == floorId }

                // ✅ SNAPSHOT FIX
                val updatedSnapshot =
                    if (floorId != null && !state.dirtyFloors.contains(floorId)) {
                        state.floorCanvasSnapshot +
                                (floorId to canvasForFloor)
                    } else {
                        state.floorCanvasSnapshot
                    }

                state.copy(
                    floorList = updatedFloors,
                    canvasList = canvasList,
                    selectedFloor = selectedFloor,
                    floorCanvasSnapshot = updatedSnapshot
                )
            }

        }.launchIn(viewModelScope)
    }


    private val imageCache = mutableMapOf<Int, ImageBitmap>()

    fun imageFor(item: CanvasItem): ImageBitmap? {
        return imageCache.getOrPut(item.tableNO) {
            item.bitmap
                ?.toBitmap()
                ?.asImageBitmap()
                ?: return null
        }
    }

    fun hasOverlap(
        proposed: RectDto,
        floorNo: Int,
        ignoreTableNo: Int? = null
    ): Boolean {
        return allCanvas.value.any { item ->

            // ✅ SAME FLOOR ONLY
            if (item.floorNo != floorNo) return@any false

            // ✅ IGNORE SELF (for drag reuse)
            if (ignoreTableNo != null && item.tableNO == ignoreTableNo) {
                return@any false
            }

            Rect.intersects(
                item.rect.toRect(),
                proposed.toRect()
            )
        }
    }

    fun updateCanvasLocal(item: CanvasItem) {
        markFloorDirty(item.floorNo)

        _uiState.update { state ->
            val updatedCanvas =
                state.canvasList.map {
                    if (it.tableNO == item.tableNO) item else it
                }

            val snapshot = state.floorCanvasSnapshot[item.floorNo].orEmpty()

            val isStillDirty =
                !areCanvasesEqual(
                    updatedCanvas.filter { it.floorNo == item.floorNo },
                    snapshot
                )

            state.copy(
                canvasList = updatedCanvas,
                dirtyFloors =
                    if (isStillDirty)
                        state.dirtyFloors + item.floorNo
                    else
                        state.dirtyFloors - item.floorNo
            )
        }
    }

    fun markFloorDirty(floorId: Int) {
        _uiState.update {
            it.copy(dirtyFloors = it.dirtyFloors + floorId)
        }
    }

    fun clearCanvasItem(floorId: Int, tableId: Int) {
        markFloorDirty(floorId)

        viewModelScope.launch {
            repo.clearItem(floorId, tableId)

            _uiState.update { state ->
                val currentCanvas =
                    state.canvasList.filter { it.floorNo == floorId && it.tableNO != tableId }

                val snapshot = state.floorCanvasSnapshot[floorId].orEmpty()

                val isStillDirty =
                    !areCanvasesEqual(currentCanvas, snapshot)

                state.copy(
                    clickedCanvasItem = null,
                    showLongPressDialog = false,
                    dirtyFloors = if (isStillDirty)
                        state.dirtyFloors + floorId
                    else
                        state.dirtyFloors - floorId
                )
            }
        }
    }



    fun areCanvasesEqual(
        a: List<CanvasItem>,
        b: List<CanvasItem>
    ): Boolean {
        if (a.size != b.size) return false

        return a.sortedBy { it.tableNO }
            .zip(b.sortedBy { it.tableNO })
            .all { (x, y) ->
                x.tableNO == y.tableNO &&
                        x.rect == y.rect &&
                        x.tableOption == y.tableOption
            }
    }

    fun hasUnsavedChangesForCurrentFloor(): Boolean {
        val floorId =
            _uiState.value.selectedFloor?.branchTableFloorId
                ?: return false
        return _uiState.value.dirtyFloors.contains(floorId)
    }

    fun onFloorClicked(floor: FloorList) {

        val currentFloorId = _uiState.value.selectedFloor?.branchTableFloorId

        if (
            currentFloorId != null &&
            floor.branchTableFloorId != currentFloorId &&
            hasUnsavedChangesForCurrentFloor()
        ) {
            _uiState.update {
                it.copy(
                    pendingFloorChange = floor,
                    showDiscardChangesDialog = true
                )
            }
            return
        }

        // existing logic untouched
        if (floor.isBook) {
            _uiState.update {
                it.copy(showRunningOrdersDialog = true)
            }
        } else {
            _uiState.update {
                it.copy(selectedFloor = floor)
            }
        }
    }

    fun onFloorScreenDispose(currentFloorId: Int?){
        if (
            currentFloorId != null &&
            hasUnsavedChangesForCurrentFloor()
        ) {
            _uiState.update {
                it.copy(
                    pendingFloorChange = _uiState.value.selectedFloor,
                )
            }
            discardChanges()
        }
    }

    fun onBackPressed(currentFloorId: Int?) {
        if (
            currentFloorId != null &&
            hasUnsavedChangesForCurrentFloor()
        ) {
            _uiState.update {
                it.copy(
                    pendingFloorChange = _uiState.value.selectedFloor,
                    showDiscardChangesDialog = true
                )
            }
            return
        }
        else{
            sendEvent(FloorManagementEvent.NavigateBack)
        }

    }



    fun keepChanges() {
        _uiState.update {
            it.copy(
                showDiscardChangesDialog = false,
                pendingFloorChange = null
            )
        }
    }

    fun discardChanges() {

        val state = _uiState.value
        val currentFloorId = state.selectedFloor?.branchTableFloorId ?: return
        val targetFloor = state.pendingFloorChange ?: return
        val snapshot = state.floorCanvasSnapshot[currentFloorId].orEmpty()

        viewModelScope.launch {

            try {

                _uiState.update {
                    it.copy(
                        isDiscarding = true,
                        showDiscardChangesDialog = false,
                        dirtyFloors = it.dirtyFloors - currentFloorId
                    )
                }

                repo.replaceCanvasForFloor(
                    floorId = currentFloorId,
                    items = snapshot
                )

                // ✅ Ensure snapshot now reflects clean DB state
                _uiState.update {
                    it.copy(
                        floorCanvasSnapshot =
                            it.floorCanvasSnapshot + (currentFloorId to snapshot),
                        isDiscarding = false,
                        pendingFloorChange = null,
                        selectedFloor = targetFloor
                    )
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isDiscarding = false) }
            }
        }
    }



    private fun effectiveCanvasForFloor(
        state: FloorManagementUiState
    ): List<CanvasItem> {
        val floorId = state.selectedFloor?.branchTableFloorId
        return if (state.isDiscarding) {
            state.floorCanvasSnapshot[floorId].orEmpty()
        } else {
            state.canvasList.filter { it.floorNo == floorId }
        }
    }


    fun displayOrderRunningDialog(value: Boolean) {
        _uiState.update { it.copy(showRunningOrdersDialog = value) }
    }

    fun insertCanvasList(canvasList: List<CanvasItem>) {
        repo.insertCanvasItem(canvasList)
    }


    fun updateCanvasItem(item: CanvasItem) {
        repo.updateCanvasItem(item)
    }


    fun displaySaveFloorDialog(value: Boolean) {
        _uiState.update { it.copy(showSaveFloorDialog = value) }
    }


    fun displayClearFloorDialog(value: Boolean) {
        _uiState.update { it.copy(showClearFloorDialog = value) }
    }

    fun disMissLongPressDialog(value: Boolean) {
        _uiState.update { it.copy(showLongPressDialog = value) }
    }

    fun updateSelectedCanvasItem(value: CanvasItem) {
        _uiState.update { it.copy(clickedCanvasItem = value, showLongPressDialog = true) }
    }

    fun updateTableSetting(context: Context, floorId: Int, floorLayoutJson: String) {
        viewModelScope.launch {
            if (isOnline(context)) {
                _uiState.update { it.copy(isLoading = true) }
                when (val result = repo.updateTableSetting(
                    RequestParameters.updateTableSettingsRequest(
                        floorId = floorId,
                        floorLayoutJson = floorLayoutJson
                    )
                )) {
                    is NetworkResponse.Success -> {
                        _uiState.update { it.copy(isLoading = false) }
                        val floorId = uiState.value.selectedFloor?.branchTableFloorId ?:0

                        _uiState.update {
                            it.copy(
                                dirtyFloors = it.dirtyFloors - floorId,
                                floorCanvasSnapshot = it.floorCanvasSnapshot +
                                        (floorId to canvasBasedOnFloor.value)
                            )
                        }


                        if (floorLayoutJson == "[]") {
                            repo.clearAllCanvasItem(floorId)
                            _uiState.update { it.copy(showClearFloorDialog = false) }
                        } else {
                            _uiState.update { it.copy(showSaveFloorDialog = false) }
                        }
                        sendSuccess(result.data.message)
                    }

                    is NetworkResponse.Error -> {
                        _uiState.update { it.copy(isLoading = false) }
                        sendError(result.error.message.toString())
                    }

                    else -> {}
                }
            } else {
                sendError("No Internet Connection")
            }

        }
    }
    fun sendSuccess(msg: String) {
        sendEvent(
            FloorManagementEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg, type = SnackbarType.SUCCESS)
            )
        )
    }

    fun sendError(msg: String) {
        sendEvent(
            FloorManagementEvent.ShowSnackbar(
                SnackbarVisualsCustom(message = msg)
            )
        )
    }

    private fun sendEvent(event: FloorManagementEvent) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

}
