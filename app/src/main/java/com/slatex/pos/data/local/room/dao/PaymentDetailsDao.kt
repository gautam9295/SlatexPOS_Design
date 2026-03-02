package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.PaymentDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDetailsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentDetails(paymentDetails: List<PaymentDetails>)

    @Query("SELECT * FROM payment_details WHERE isActive = '1'")
    fun getPaymentDetails(): List<PaymentDetails>

    @Query("SELECT * FROM payment_details WHERE isActive = '1' AND masterPaymentId IS NOT 5")
    fun getPaymentDetailFlow(): Flow<List<PaymentDetails>>

    @Query(" UPDATE payment_details SET paymentTerminalIp = :ipAddress ,paymentTerminalPort = :port WHERE branchPaymentDeviceModelId = :deviceModelId")
    fun updatePaymentIpPort(deviceModelId: Int, ipAddress: String, port: String): Int

    @Query("DELETE FROM payment_details") // Change the table name accordingly
    suspend fun clearPaymentDetails()

    @Query("SELECT referenceName,masterPaymentId FROM payment_details WHERE isActive = '1'")
    suspend fun getPaymentDetailsRefName(): List<PaymentDetails>
}