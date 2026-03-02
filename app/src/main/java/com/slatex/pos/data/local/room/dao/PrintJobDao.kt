package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.slatex.pos.domain.dto.print.PrintJobEntity
import com.slatex.pos.domain.dto.print.PrintJobStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface PrintJobDao {
    @Insert
    suspend fun insert(job: PrintJobEntity): Long

    @Query("SELECT * FROM print_jobs WHERE status = :status ORDER BY createdAt ASC")
    fun getAllPrintListByStatus(status: PrintJobStatus = PrintJobStatus.FAILED): Flow<List<PrintJobEntity>>

    @Query("SELECT * FROM print_jobs WHERE status = :status ORDER BY createdAt ASC LIMIT 1")
    suspend fun getNextJob(status: PrintJobStatus = PrintJobStatus.PENDING): PrintJobEntity?

    @Query("SELECT * FROM print_jobs WHERE status = :status ORDER BY createdAt ASC LIMIT 1")
    fun getNextJobFlow(status: PrintJobStatus = PrintJobStatus.PENDING): Flow<PrintJobEntity?>

    @Query("UPDATE print_jobs SET status = :newStatus WHERE status = :oldStatus")
    suspend fun retryFailedJobs(
        oldStatus: PrintJobStatus = PrintJobStatus.FAILED,
        newStatus: PrintJobStatus = PrintJobStatus.PENDING
    )


    @Query("SELECT EXISTS(SELECT 1 FROM print_jobs WHERE status = :status)")
    fun hasPendingJobs(status: PrintJobStatus = PrintJobStatus.PENDING): Flow<Boolean>


    @Query("Update print_jobs set status = :status where id = :createdAt")
    suspend fun updateJob(createdAt: Long,status: PrintJobStatus = PrintJobStatus.FAILED)

//    @Update
//    suspend fun updateJob(job: PrintJobEntity)

    @Query("Delete FROM print_jobs WHERE id = :id")
    suspend fun deleteJobById(id: Long)

    @Query("DELETE FROM print_jobs WHERE status = :status")
    suspend fun deleteFailedJobs(status: PrintJobStatus = PrintJobStatus.FAILED)

    @Delete
    suspend fun deleteJob(job: PrintJobEntity)

    @Query("DELETE FROM print_jobs") // Change the table name accordingly
    suspend fun clearTable()
}