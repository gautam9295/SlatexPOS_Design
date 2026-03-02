package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.FloorList
import kotlinx.coroutines.flow.Flow

@Dao
interface FloorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFloor(floorList: List<FloorList>)

    @Query("SELECT * FROM floor WHERE isActive = '1'")
    fun getFloor(): Flow<List<FloorList>>

    @Query("""
    SELECT * 
    FROM floor 
    WHERE isActive = '1' 
    AND floorLayoutJson IS NOT NULL 
    AND TRIM(floorLayoutJson) != ''
    AND floorLayoutJson != '[]'
""")
    fun getFloorHome(): Flow<List<FloorList>>

    @Query("UPDATE floor SET floorLayoutJson = '[book]' WHERE isActive = '1' AND  branchTableFloorId = :floorId")
    suspend fun updateFloorLayoutJsonById(floorId: Int)

    @Query("UPDATE floor SET floorLayoutJson = '' WHERE isActive = '1' AND  branchTableFloorId = :floorId")
    suspend fun updateFloorLayoutJsonByCleanId(floorId: Int)

    @Query("DELETE FROM floor")
    suspend fun clearTable()
}