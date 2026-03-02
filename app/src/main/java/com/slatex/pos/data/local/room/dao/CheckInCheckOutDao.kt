package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import kotlinx.coroutines.flow.Flow


@Dao
interface CheckInCheckOutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkInCheckOut: CheckInCheckOut)

    @Query("DELETE FROM check_in_check_out WHERE employeeId =:employeeId AND clockInOutSessionId =:clockInOutSessionId")
    suspend fun deleteCheckBySessionId(employeeId: Int, clockInOutSessionId: String)

    @Query("DELETE FROM check_in_check_out WHERE clockInOutSessionId =:clockInOutSessionId")
    suspend fun deleteCheckBySessionId(clockInOutSessionId: String)

    @Query("SELECT * FROM check_in_check_out WHERE clockInOutSessionId = :sessionId")
    suspend fun getCheckInBySessionId(sessionId: String): List<CheckInCheckOut>

    @Query(
        """
        SELECT c.*, b.* 
        FROM check_in_check_out c
        LEFT JOIN break_in_break_out b
        ON c.clockInOutSessionId = b.clockInOutSessionId
        WHERE c.employeeId = :employeeId
    """
    )
    suspend fun getJoinedCheckInOutWithBreaks(employeeId: Int): List<CheckInCheckOut>

    @Query("SELECT clockInOutSessionId FROM check_in_check_out WHERE employeeId = :employeeId AND isEmployeeClockin = 1")
    suspend fun getCheckCheckOutSessionGet(employeeId: Int): String?

    @Query("SELECT * FROM check_in_check_out WHERE employeeId = :employeeId  ORDER BY clockInTime DESC LIMIT 1")
    fun getAllCheckInOut(employeeId: Int): CheckInCheckOut?

    @Query("SELECT * FROM check_in_check_out WHERE isEmployeeClockin = 1 AND employeeId = :employeeId  ORDER BY clockInTime DESC LIMIT 1")
    fun getCheckedInObject(employeeId: Int): Flow<CheckInCheckOut?>

    @Query("SELECT * FROM check_in_check_out")
    suspend fun getAllCheckInOutWithoutEmpID(): List<CheckInCheckOut>

    @Query("UPDATE check_in_check_out SET clockOutTime =:clockOutTime, clockOutTerminalId =:clockOutTerminalId, clockOutApprovedByEmployeeId=:clockOutApprovedByEmployeeId,isEmployeeClockin = :isEmployeeClockIn WHERE clockInOutSessionId = :sessionId AND employeeId = :employeeId")
    suspend fun updateCheckOut(
        clockOutTime: String,
        clockOutTerminalId: Int,
        clockOutApprovedByEmployeeId: Int,
        isEmployeeClockIn: Int,
        sessionId: String,
        employeeId: Int
    ): Int

    @Query("DELETE FROM check_in_check_out") // Change the table name accordingly
    suspend fun clearTable()


    @Query(
        """
    SELECT EXISTS (
        SELECT 1 
        FROM check_in_check_out 
        WHERE employeeId = :employeeId 
        AND isEmployeeClockin = 1 
        
    )
"""
    )
    suspend fun isEmployeeClockedIn(employeeId: Int): Boolean

    @Query(
        """
    SELECT clockInOutSessionId 
    FROM check_in_check_out
    WHERE employeeId = :employeeId 
    AND isEmployeeClockin = 1
    LIMIT 1
"""
    )
    suspend fun getActiveClockInSession(employeeId: Int): String?


    @Query(
        """
    SELECT * 
    FROM check_in_check_out
    WHERE employeeId = :employeeId 
    AND isEmployeeClockin = 1
    LIMIT 1
        """
    )
    suspend fun getClockedInByEmpId(employeeId: Int): CheckInCheckOut?

}
