package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.DriverSetting

@Dao
interface DriverSettingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriverSetting(driverSettingList: List<DriverSetting>)

    @Query("SELECT * FROM driver_setting ")
    suspend fun getDriverSettingList(): List<DriverSetting>

    @Query("DELETE FROM driver_setting") // Change the table name accordingly
    suspend fun clearTable()
}