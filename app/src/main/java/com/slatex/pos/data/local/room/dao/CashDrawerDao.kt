package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface CashDrawerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCashDrawerEntry(cashDrawerDetails: CashDrawerDetails)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashDrawerList(cashDrawerDetails: List<CashDrawerDetails>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashHistoryList(cashDrawerDetails: List<CashDrawerHistory>)

    @Query("SELECT * FROM cash_drawer_details  WHERE :sessionId = '' OR cashDrawerSessionId = :sessionId")
    fun getCashDrawer(sessionId: String): Flow<List<CashDrawerDetails>>

    @Query("SELECT * FROM cash_drawer_details  WHERE :sessionId = '' OR cashDrawerSessionId = :sessionId")
    suspend fun getCashList(sessionId: String): List<CashDrawerDetails>

    @Query("SELECT localDateTime FROM cash_drawer_details ORDER BY localDateTime DESC LIMIT 1")
    fun getLatestLocalDateTime(): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashInEntry(cashDrawerHistory: CashDrawerHistory) : Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashOutEntry(cashDrawerHistory: CashDrawerHistory)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashDropEntry(cashDrawerHistory: CashDrawerHistory)

    @Query("SELECT * FROM cash_drawer_history WHERE cashDrawerSessionId=:sessionId")
    suspend fun getCashDrawerHistory(sessionId: String): List<CashDrawerHistory>

    /* @Query("""
     SELECT
         cashDrawerSessionId,
         localOrderCashDrawerHistoryId,
         branchCashDrawerId,
         terminalId,
         employeeId,
         isCreditAmount,
         amount,
         tipsAmount,
         typeOfPayment,
         localDateTime,
         invoiceNo,
         ticketNo,
         NULL AS masterPaymentId
     FROM cash_drawer_history
     WHERE cashDrawerSessionId = :sessionId

     UNION ALL

     SELECT
         p.cashDrawerSessionId,
         NULL AS localOrderCashDrawerHistoryId,
         NULL AS branchCashDrawerId,
         p.terminalId,
         p.employeeId,
         NULL AS isCreditAmount,
         p.amount,
         p.tipsAmount,
         CASE
             WHEN p.transactionType = 0 THEN 'Sale'
             WHEN p.transactionType = 1 THEN 'Refund'
             WHEN p.transactionType = 2 THEN 'Delete'
             ELSE 'Other'
         END AS typeOfPayment,
         p.orderDateTime AS localDateTime,
         o.invoiceNo,
         o.ticketNo,
         p.masterPaymentId
     FROM ORDER_PAYMENT_DETAILS p
     INNER JOIN order_details o ON o.sessionId = p.sessionId
     WHERE p.cashDrawerSessionId = :sessionId
 """)*/
    /* @Query("""
     SELECT
      cashDrawerSessionId,
      MAX(localOrderCashDrawerHistoryId) AS localOrderCashDrawerHistoryId,
      MAX(branchCashDrawerId) AS branchCashDrawerId,
      terminalId,
      employeeId,
      MAX(isCreditAmount) AS isCreditAmount,
      SUM(amount) AS amount,
      SUM(tipsAmount) AS totalTipsAmount,
      typeOfPayment,
      MAX(localDateTime) AS localDateTime,
      MAX(invoiceNo) AS invoiceNo,
      MAX(ticketNo) AS ticketNo
  FROM (
      SELECT
          cd.cashDrawerSessionId,
          cd.localOrderCashDrawerHistoryId,
          cd.branchCashDrawerId,
          cd.terminalId,
          cd.employeeId,
          cd.isCreditAmount,
          cd.amount,
          cd.tipsAmount,
          cd.typeOfPayment,
          cd.localDateTime,
          cd.invoiceNo,
          cd.ticketNo
      FROM cash_drawer_history cd
      WHERE cd.cashDrawerSessionId = :sessionId
        AND NOT EXISTS (
            SELECT 1
            FROM ORDER_PAYMENT_DETAILS p
            WHERE p.cashDrawerSessionId = cd.cashDrawerSessionId
              AND p.amount = cd.amount
              AND p.orderDateTime = cd.localDateTime
        )

      UNION ALL

      SELECT
          p.cashDrawerSessionId,
          NULL AS localOrderCashDrawerHistoryId,
          NULL AS branchCashDrawerId,
          p.terminalId,
          p.employeeId,
          NULL AS isCreditAmount,
          p.amount,
          p.tipsAmount,
          CASE
              WHEN p.transactionType = 0 THEN 'Sale'
              WHEN p.transactionType = 1 THEN 'Refund'
              WHEN p.transactionType = 2 THEN 'Delete'
              ELSE 'Other'
          END AS typeOfPayment,
          p.orderDateTime AS localDateTime,
          o.invoiceNo,
          o.ticketNo
      FROM ORDER_PAYMENT_DETAILS p
      INNER JOIN order_details o ON o.sessionId = p.sessionId
      WHERE p.cashDrawerSessionId = :sessionId
  ) AS combined_data
  GROUP BY
      cashDrawerSessionId,
      terminalId,
      employeeId,
      typeOfPayment

  """)*/
    @Query(
        """
   SELECT 
       cashDrawerSessionId, 
       localOrderCashDrawerHistoryId,
       branchCashDrawerId,
       terminalId,
       employeeId,
       isCreditAmount,
       amount,
       tipsAmount,
       typeOfPayment, 
       localDateTime,
       invoiceNo,
       ticketNo,
       NULL AS masterPaymentId
FROM cash_drawer_history 
WHERE cashDrawerSessionId =:sessionId
 
UNION ALL
 
SELECT 
       p.cashDrawerSessionId, 
       NULL AS localOrderCashDrawerHistoryId,
       NULL AS branchCashDrawerId,
       p.terminalId,
       p.employeeId,
       NULL AS isCreditAmount, 
       CASE 
           WHEN p.transactionType = 0 THEN p.amount   -- Sale
           WHEN p.transactionType = 2 THEN -p.amount  -- Refund
           WHEN p.transactionType = 1 THEN -p.amount          -- Delete
           ELSE p.amount
       END AS amount,
       CASE 
           WHEN p.transactionType = 0 THEN p.tipsAmount
           WHEN p.transactionType = 2 THEN -p.tipsAmount
           WHEN p.transactionType = 1 THEN -p.tipsAmount
           ELSE p.tipsAmount
       END AS tipsAmount,
       CASE 
           WHEN p.transactionType = 0 THEN 'Sale' 
           WHEN p.transactionType = 1 THEN 'Refund' 
           WHEN p.transactionType = 2 THEN 'Delete' 
           ELSE 'Other' 
       END AS typeOfPayment, 
       p.orderDateTime AS localDateTime,
       o.invoiceNo,
       o.ticketNo,
       p.masterPaymentId
FROM ORDER_PAYMENT_DETAILS p 
LEFT JOIN order_details o ON o.sessionId = p.sessionId
WHERE p.cashDrawerSessionId =:sessionId
"""
    )
    suspend fun getCashDrawerHistoryWithPayments(sessionId: String): List<CashDrawerHistory>

    @Query("UPDATE cash_drawer_details SET isOpen = 0 WHERE cashDrawerSessionId = :cashDrawerSessionId")
    suspend fun closeCashDrawer(cashDrawerSessionId: String)

    @Query("SELECT * FROM cash_drawer_history WHERE cashDrawerSessionId = :cashDrawerSessionId")
    fun getCashDrawerHistoryListBySessionId(cashDrawerSessionId: String): Flow<List<CashDrawerHistory>>

    @Query("DELETE FROM cash_drawer_details")
    suspend fun clearDrawer()

    @Query("DELETE FROM cash_drawer_history")
    suspend fun clearDrawerHistory()

}