package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.EmpList

@Dao
interface EmployeeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployees(employees: List<EmpList>)

    @Query("SELECT * FROM employee ")
    suspend fun getEmployees(): List<EmpList>


    @Query("SELECT * FROM employee WHERE employeeId = :employeeId")
    suspend fun getEmployeeById(employeeId: Int): EmpList

    @Query("DELETE FROM employee") // Change the table name accordingly
    suspend fun clearTable()
}