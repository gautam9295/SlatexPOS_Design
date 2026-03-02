package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.TipsList

@Dao
interface TipsListDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTipsList(tipsList: List<TipsList>)

    @Query("SELECT * FROM tips_list")
    suspend fun getTipsList(): List<TipsList>


    @Query("DELETE FROM tips_list") // Change the table name accordingly
    suspend fun clearTable()
}