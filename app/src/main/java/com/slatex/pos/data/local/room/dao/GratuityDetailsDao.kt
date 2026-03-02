package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.GratuityDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface GratuityDetailsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGratuityDetails(gratuityDetails: List<GratuityDetails>)

    @Query("SELECT * FROM gratuity_detail WHERE  isActive = '1'")
    fun getGratuityDetailsFlow(): Flow<List<GratuityDetails>>

    /*  @Query("SELECT * FROM gratuity_detail WHERE((taxType = :orderType AND (isAllTableApplicable = '0' AND tableIds LIKE '%' || :tableId || '%')) OR (taxType = :orderType AND(isAllMenuApplicable = '0' AND menuIds IN (:menuId))) OR (taxType = :orderType AND(isAllMenuApplicable = '1' AND isAllTableApplicable = '1' ))) ORDER BY sequence ASC")
      suspend fun getGratuityDetailsList(orderType:String,tableId: String, menuId: List<String>): List<TaxDetails>
  */
    @Query("DELETE FROM gratuity_detail") // Change the table name accordingly
    suspend fun clearTable()
}