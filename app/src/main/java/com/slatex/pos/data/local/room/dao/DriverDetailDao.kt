package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.DriverDetail


@Dao
interface DriverDetailDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriverDetail(categoryListItem: List<DriverDetail>)

    @Query("SELECT * FROM driver_detail WHERE isActive = 1 ")
    suspend fun getDriverDetailList(): List<DriverDetail>

    @Query("DELETE FROM driver_detail") // Change the table name accordingly
    suspend fun clearTable()
}