package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.print.FailedPrinterModel
import kotlinx.coroutines.flow.Flow

@Dao
interface FailedPrinterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFailedPrinter(failedPrinterModel: FailedPrinterModel)

    @Query("SELECT * FROM failed_printer ")
    fun getFailedPrinterList(): Flow<List<FailedPrinterModel>>

    @Query("DELETE FROM failed_printer WHERE failedPrinterID = :failedPrinterID")
    suspend fun deleteFailedPrinter(failedPrinterID: Int)

    @Query("DELETE FROM failed_printer")
    suspend fun clearTable()
}