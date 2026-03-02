package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.TenderPriceDetail
import kotlinx.coroutines.flow.Flow


@Dao
interface TenderPriceDetailsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTenderPriceDetailList(tenderPriceDetailLis: List<TenderPriceDetail>)

    @Query("SELECT * FROM tender_price_details ORDER BY value DESC")
    suspend fun getTenderPriceDetailList(): List<TenderPriceDetail>

    @Query("SELECT * FROM tender_price_details ORDER BY value DESC")
    fun observeTenderPriceDetails(): Flow<List<TenderPriceDetail>>

    @Query("DELETE FROM tender_price_details")
    suspend fun clearTable()
}