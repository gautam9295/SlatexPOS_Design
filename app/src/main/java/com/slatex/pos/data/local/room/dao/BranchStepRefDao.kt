package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.BranchStepRef

@Dao
interface BranchStepRefDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranchStepRef(branchStepRef: List<BranchStepRef>)

    @Query("SELECT * FROM branch_step_ref WHERE menuItemId = :menuItemID  ORDER BY sequence ASC")
    suspend fun getBranchStepRef(menuItemID:Int): List<BranchStepRef>

    @Query("DELETE FROM branch_step_ref") // Change the table name accordingly
    suspend fun clearBranchStepRef()
}