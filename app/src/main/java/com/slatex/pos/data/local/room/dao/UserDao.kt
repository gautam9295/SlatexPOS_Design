package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.slatex.pos.domain.dto.response.sync.UserDetails

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(userList: List<UserDetails>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertsingleuser(item: UserDetails)

    @Update
    fun updateSingleUser(item: UserDetails)

    @Query("SELECT * FROM user_details WHERE mobileNumber = :mobileNo AND isActive = 1")
    suspend fun getUser(mobileNo: String): List<UserDetails>

    @Query("DELETE FROM user_details")
    suspend fun clearTable()

    @Query("SELECT * FROM user_details WHERE mobileNumber = :mobileNumber LIMIT 1")
    fun getUserByMobileNumber(mobileNumber: String): UserDetails?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertUser(item: UserDetails)

    @Update
    fun updateUser(item: UserDetails)

    @Transaction
    fun upsertUser(item: UserDetails) {
        val existingUser = getUserByMobileNumber(item.mobileNumber.toString())
        if (existingUser == null) {
            insertUser(item) // Add new entry
        } else {
            val updatedUser = existingUser.copy(
                country = item.country,
                address = item.address,
                addressType = item.addressType,
                restaurantId = item.restaurantId,
                branchId = item.branchId,
                cityName = item.cityName,
                customerNotes = item.customerNotes,
                employeeId = item.employeeId,
                landmark = item.landmark,
                latitude = item.latitude,
                mobileNumber = item.mobileNumber,
                numberOfGuest = item.numberOfGuest,
                pincode = item.pincode,
                isActive = item.isActive,
                stateName = item.stateName,
                street1 = item.street1,
                street2 = item.street2,
                userName = item.userName,
                terminalId = item.terminalId,
                emailAddress = item.emailAddress,
            )
            updateUser(updatedUser) // Update existing entry
        }
    }

}