package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Stable
@Entity(tableName = "employee")
data class EmpList(

    @SerializedName("emp_pin")
    var empPin: String? = null,

    @SerializedName("employee_id")
    @PrimaryKey(autoGenerate = false)
    var employeeId: Int,

    @SerializedName("emp_name")
    var empName: String? = null,

    @SerializedName("finger_print_1")
    var fingerPrint1: String? = null,

    @SerializedName("employee_code")
    var employeeCode: String? = null,

    @SerializedName("m_access_role_id")
    var mAccessRoleId: String? = null,

    @SerializedName("finger_print_2")
    var fingerPrint2: String? = null,

    @SerializedName("last_timecard_details")
    var lastTimecardDetails: CheckInCheckOut? = null
) : Parcelable