package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import kotlinx.coroutines.flow.Flow
@Dao
interface BranchDetailDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranchDetail(branchDetail: BranchDetail)

    @Query("SELECT * FROM branch_detail")
    suspend fun getBranchDetail(): BranchDetail

    @Query("SELECT * FROM branch_detail")
    fun getBranchDetailFlow(): Flow<BranchDetail>

    @Query("DELETE FROM branch_detail") // Change the table name accordingly
    suspend fun clearTable()

}