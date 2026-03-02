package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.TableList
import kotlinx.coroutines.flow.Flow


@Dao
interface TableDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTable(tableList: List<TableList>)

    @Query("SELECT * FROM table_details WHERE branchTableFloorId = :floorId")
    suspend fun getTable(floorId: Int): List<TableList>

    @Query("SELECT * FROM table_details")
     fun getTableFlow(): Flow<List<TableList>>

    @Query("SELECT * FROM table_details")
     fun getAllTable(): Flow<List<TableList>>

    @Query("SELECT tableName FROM table_details WHERE tableId = :tableId LIMIT 1")
    suspend fun getTableName(tableId: Int): String?

    @Query("SELECT * FROM table_details WHERE tableId = :tableId LIMIT 1")
    suspend fun getTableByTableId(tableId: Int): TableList?

    @Query("DELETE FROM table_details")
    suspend fun clearTable()

}