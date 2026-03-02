package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.BranchStepItem

@Dao
interface BranchStepItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranchStepItem(branchStepItem: List<BranchStepItem>)

    @Query("SELECT * FROM branch_step_item WHERE  branchExtraIngredientCategoryStepsId = :catID AND isActive = '1'ORDER BY sequence ASC")
    suspend fun getBranchStepItem(catID:Int): List<BranchStepItem>


    @Query("SELECT * FROM branch_step_item WHERE isActive = '1'ORDER BY sequence ASC")
    suspend fun getBranchStepItemAll(): List<BranchStepItem>

    @Query("DELETE FROM branch_step_item") // Change the table name accordingly
    suspend fun clearBranchStepItem()
}