package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.TaxDetails
import kotlinx.coroutines.flow.Flow


@Dao
interface TaxDetailsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaxDetails(taxDetailsList: List<TaxDetails>)

    /* @Query("SELECT * FROM tax_detail WHERE taxType = :orderType ")
     suspend fun getTaxDetailsList(orderType:String): List<TaxDetails>*/

    @Query("SELECT * FROM tax_detail WHERE(( (taxType LIKE '%' || :orderType || '%') AND (isAllTableApplicable = '0' AND tableIds LIKE '%' || :tableId || '%')) OR ( (taxType LIKE '%' || :orderType || '%') AND(isAllMenuApplicable = '0' AND menuIds IN (:menuId))) OR ( (taxType LIKE '%' || :orderType || '%') AND(isAllMenuApplicable = '1' AND isAllTableApplicable = '1' ))) ORDER BY sequence ASC")
    suspend fun getTaxDetailsList(orderType:String,tableId: String, menuId: List<String>): List<TaxDetails>

    @Query("SELECT * FROM tax_detail ORDER BY sequence ASC")
    fun getAllTaxesFlow(): Flow<List<TaxDetails>>

    @Query("DELETE FROM tax_detail") // Change the table name accordingly
    suspend fun clearTable()


}