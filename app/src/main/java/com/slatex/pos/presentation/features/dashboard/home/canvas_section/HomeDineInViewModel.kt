package com.slatex.pos.presentation.features.dashboard.home.canvas_section

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slatex.pos.data.repositories.FloorManagementRepo
import com.slatex.pos.domain.dto.response.sync.FloorList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeDineInViewModel @Inject constructor(
    private val floorManagementRepo: FloorManagementRepo,
) : ViewModel() {


    private val _floorList = MutableStateFlow<List<FloorList>>(emptyList())
    val floorList = _floorList.asStateFlow()

    private val _selectedFloor = MutableStateFlow<FloorList?>(null)
    val selectedFloor = _selectedFloor.asStateFlow()


    private val _canvasUiList = MutableStateFlow<List<CanvasUiItem>>(emptyList())
    val canvasUiList = _canvasUiList.asStateFlow()

    private val allFloors = floorManagementRepo.getAllFloorHomeFlowList()
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

    private val allCanvas = floorManagementRepo.getAllCanvasFlowList()
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )


    init {
        observeFloors()
        observeCanvasForSelectedFloor()
    }

    /**
     * 1️⃣ Collect floors
     * 2️⃣ Auto-select first floor if none selected
     */
    private fun observeFloors() {
        viewModelScope.launch {
            combine(allFloors, allCanvas) { floors, canvas ->

                val bookedCounts = canvas
                    .groupBy { it.floorNo }
                    .mapValues { entry ->
                        entry.value.count { it.isBooked == true }
                    }

                floors.map { floor ->
                    floor.copy(
                        currentOrderNo = (bookedCounts[floor.branchTableFloorId] ?: 0).toString()
                    )
                }
            }.collectLatest { updatedFloors ->

                _floorList.value = updatedFloors

                val selectedId = _selectedFloor.value?.branchTableFloorId

                _selectedFloor.value =
                    when {
                        selectedId == null ->
                            updatedFloors.firstOrNull()

                        else ->
                            updatedFloors.firstOrNull {
                                it.branchTableFloorId == selectedId
                            } ?: updatedFloors.firstOrNull()
                    }
            }
        }
    }


    /**
     * Filter canvas list whenever:
     * - selected floor changes
     * - canvas data changes
     */
    private fun observeCanvasForSelectedFloor() {
        viewModelScope.launch {
            combine(allCanvas, selectedFloor) { canvas, floor ->
                if (floor == null) emptyList()
                else canvas.filter { it.floorNo == floor.branchTableFloorId }
            }.collectLatest { filteredCanvas ->
                _canvasUiList.value = filteredCanvas.map { it.toUiModel() }
            }
        }
    }

    /**
     * Called when user clicks on a floor
     */
    fun onFloorClicked(floor: FloorList) {
        if (_selectedFloor.value?.branchTableFloorId != floor.branchTableFloorId) {
            _selectedFloor.value = floor
        }
    }

}
