package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "table_details")
data class TableList (

    @SerializedName("table_id")
    @PrimaryKey(autoGenerate = true) val tableId: Int? = null,

    @SerializedName("branch_table_floor_id")
    val branchTableFloorId: Int = 0,

    @SerializedName("table_name")
    val tableName: String? = null,

    @SerializedName("is_table_occupied")
    val isTableOccupied: Boolean? = false,

    @SerializedName("is_table_occupied_by_manager")
    val isTableOccupiedByManager: Boolean? = false,

    @SerializedName("is_merged")
    val isMerged: Boolean = false,

    @SerializedName("merged_table_name")
    val mergedTableName: Boolean = false,

    @SerializedName("merged_table_id")
    val mergedTableId: Int = 0,

    @SerializedName("table_sequence_no")
    val tableSequenceNo: Int = 0,

    @SerializedName("seating_capacity")
    val seatingCapacity: Int = 0,

    @SerializedName("is_all_menu_access")
    val isAllMenuAccess: Int = 0,

    @SerializedName("table_icon")
    val tableIcon: String = "",


    @SerializedName("table_local_path")
    var tableLocalPath: String = "",


    ): Parcelable