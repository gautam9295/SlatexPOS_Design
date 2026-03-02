package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.sync.CustomerProfileItem

@Dao
interface CustomerProfileDao {
    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomerProfiles(customerProfileItem: List<CustomerProfileItem>)

    @Transaction
    @Query("SELECT * FROM customer_profile_item WHERE customerScreenType =:screenType")
    suspend fun getAllCustomerProfiles(screenType : String): List<CustomerProfileItem>?

    @Transaction
    @Query("DELETE FROM customer_profile_item") // Change the table name accordingly
    suspend fun clearTable()

}