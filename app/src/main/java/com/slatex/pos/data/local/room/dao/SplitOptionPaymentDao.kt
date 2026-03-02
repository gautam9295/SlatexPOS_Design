package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.order.SplitOptionPayments

@Dao
interface SplitOptionPaymentDao {

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplitOptionPaymentList(splitOptionList: List<SplitOptionPayments>)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSplitOptionPayment(item: SplitOptionPayments)

    @Transaction
    @Query("DELETE FROM split_option_payment")
    suspend fun clearSplitOptionPayment()

    @Transaction
    @Query("SELECT * FROM split_option_payment WHERE sessionId = :sessionId")
    suspend fun getSplitOptionPayments(sessionId: String): List<SplitOptionPayments>

    @Transaction
    @Query("DELETE FROM split_option_payment WHERE sessionId = :sessionId")
    fun deleteSplitOptionPayment(sessionId: String)
}