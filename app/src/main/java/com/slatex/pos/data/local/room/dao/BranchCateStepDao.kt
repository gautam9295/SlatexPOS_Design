package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.BranchCateStep


@Dao
interface BranchCateStepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranchCateStep(branchCateStep: List<BranchCateStep>)

    @Query("SELECT * FROM branch_cate_step WHERE  branchExtraIngredientCategoryStepsId IN (:branchExtraIngredientCategoryStepsIds) AND isActive = '1'")
    suspend fun getBranchCateStep(branchExtraIngredientCategoryStepsIds: List<Int>): List<BranchCateStep>

    @Query("DELETE FROM branch_cate_step") // Change the table name accordingly
    suspend fun clearBranchCateStep()
}