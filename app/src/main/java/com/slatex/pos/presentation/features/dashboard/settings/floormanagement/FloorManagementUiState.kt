package com.slatex.pos.presentation.features.dashboard.settings.floormanagement


import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.FloorList
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom

data class FloorManagementUiState(

    /* ---------------- Existing state (UNCHANGED) ---------------- */

    val floorList: List<FloorList> = emptyList(),
    val selectedFloor: FloorList? = null,

    // Room-backed canvas list (SOURCE OF TRUTH)
    val canvasList: List<CanvasItem> = emptyList(),

    val clickedCanvasItem: CanvasItem? = null,
    val isLoading: Boolean = false,

    val showRunningOrdersDialog: Boolean = false,
    val showClearFloorDialog: Boolean = false,
    val showSaveFloorDialog: Boolean = false,
    val showLongPressDialog: Boolean = false,

    /* ---------------- NEW state (FOR UNSAVED CHANGES) ---------------- */

    /**
     * Snapshot of canvas per floor.
     * Key = floorId
     * Value = canvas list when floor was FIRST visited
     */
    val floorCanvasSnapshot: Map<Int, List<CanvasItem>> = emptyMap(),

    /**
     * Floors which have been MODIFIED by the user.
     * A floor is added here ONLY on real user actions
     * (add / drag / delete).
     */
    val dirtyFloors: Set<Int> = emptySet(),

    /**
     * Floor user is trying to navigate to while current
     * floor has unsaved changes.
     */
    val pendingFloorChange: FloorList? = null,

    /**
     * Controls the Keep / Discard dialog visibility
     */
    val showDiscardChangesDialog: Boolean = false,

    val isDiscarding: Boolean = false
)




sealed class FloorManagementEvent {
    data class ShowSnackbar(val snackbarData: SnackbarVisualsCustom) : FloorManagementEvent()
    data object NavigateBack : FloorManagementEvent()
}
