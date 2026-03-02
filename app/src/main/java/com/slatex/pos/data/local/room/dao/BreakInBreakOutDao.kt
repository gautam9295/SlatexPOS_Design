package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import kotlinx.coroutines.flow.Flow

@Dao
interface BreakInBreakOutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreakOut(breakInBreakOut: BreakInBreakOut)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreakInOut(breakInBreakOut: List<BreakInBreakOut>)

    @Delete
    suspend fun delete(breakInBreakOut: BreakInBreakOut)

    @Query("DELETE FROM break_in_break_out WHERE breakInOutSessionId =:breakInOutSessionId")
    suspend fun deleteBreakBySessionId(breakInOutSessionId: String)

    @Query("DELETE FROM break_in_break_out WHERE clockInOutSessionId =:clockInOutSessionId")
    suspend fun deleteBreakByCheckInOutSessionId(clockInOutSessionId: String)

    @Query("SELECT * FROM break_in_break_out WHERE employeeId = :employeeId")
    suspend fun getBreakByEmpID(employeeId: Int): List<BreakInBreakOut>

    @Query("SELECT * FROM break_in_break_out WHERE employeeId = :employeeId AND clockInOutSessionId = :clockInOutSessionId")
    suspend fun getBreakInOutList(
        employeeId: Int,
        clockInOutSessionId: String
    ): List<BreakInBreakOut>


    @Query("SELECT * FROM break_in_break_out WHERE employeeId = :employeeId AND clockInOutSessionId = :clockInOutSessionId")
    fun getBreakInOutFlowList(
        employeeId: Int,
        clockInOutSessionId: String
    ): Flow<List<BreakInBreakOut>>

    @Query("SELECT * FROM break_in_break_out WHERE employeeId = :employeeId AND clockInOutSessionId = :clockInOutSessionId AND isEmployeeBreakIn = 1")
    suspend fun getBreakInEmp(employeeId: Int, clockInOutSessionId: String): BreakInBreakOut?

    @Query("SELECT * FROM break_in_break_out WHERE clockInOutSessionId = :clockInOutSessionId")
    suspend fun getBreakByClockSessionId(clockInOutSessionId: String): List<BreakInBreakOut>

    @Query("SELECT breakInOutSessionId FROM break_in_break_out WHERE employeeId = :employeeId AND isEmployeeBreakIn = 1")
    suspend fun getBreakInOutSession(employeeId: Int): String?

    @Query("SELECT * FROM break_in_break_out WHERE employeeId = :employeeId AND breakInOutSessionId =:breakInOutSessionId")
    suspend fun getBreakInOutSession(employeeId: Int, breakInOutSessionId: String): BreakInBreakOut?

    @Query("SELECT * FROM break_in_break_out")
    suspend fun getAllBreakInOut(): List<BreakInBreakOut>

    @Query("UPDATE break_in_break_out SET breakEndTime =:breakEndTime, breakEndTerminalId =:breakEndTerminalId, breakEndApprovedByEmployeeId=:breakEndApprovedByEmployeeId,isEmployeeBreakIn =:isEmployeeBreakIn WHERE breakInOutSessionId = :breakInOutSessionId AND employeeId = :employeeId")
    suspend fun updateBreakOut(
        breakEndTime: String,
        breakEndTerminalId: Int,
        breakEndApprovedByEmployeeId: Int,
        isEmployeeBreakIn: Int,
        breakInOutSessionId: String,
        employeeId: Int
    ): Int

    @Query("DELETE FROM break_in_break_out") // Change the table name accordingly
    suspend fun clearTable()


    @Query(
        """
    SELECT EXISTS(
        SELECT 1 
        FROM break_in_break_out
        WHERE employeeId = :employeeId
        AND clockInOutSessionId = :sessionId
        AND isEmployeeBreakIn = 1
    )
"""
    )
    suspend fun isEmployeeOnBreak(employeeId: Int, sessionId: String): Boolean

}
