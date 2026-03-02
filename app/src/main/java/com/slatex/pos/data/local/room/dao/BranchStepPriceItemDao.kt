package com.slatex.pos.data.local.room.dao


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.BranchStepPriceItem

@Dao
interface BranchStepPriceItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBranchStepPriceItem(branchStepPriceItem: List<BranchStepPriceItem>)

    @Query("SELECT * FROM branch_step_price_item WHERE extraIngredientParentCategoryStepId =:extraCatID AND extraIngredientCategoryStepId = :parantStepID AND isActive = '1'ORDER BY sequence ASC")
    suspend fun getBranchStepPriceItem(extraCatID:Int,parantStepID:Int): List<BranchStepPriceItem>

    @Query("""
    SELECT *,
    CASE 
        WHEN :orderType = 1 THEN COALESCE(priceTakeaway, price)
        WHEN :orderType = 2 THEN COALESCE(priceDelivery, price)
        ELSE price
    END AS finalPrice
    FROM branch_step_price_item
    WHERE extraIngredientParentCategoryStepId = :extraCatID
      AND extraIngredientCategoryStepId = :parentStepID
      AND isActive = '1'
    ORDER BY sequence ASC
""")
    suspend fun getBranchStepPriceItem(extraCatID:Int,parentStepID:Int,orderType : Int): List<BranchStepPriceItem>

    @Query("DELETE FROM branch_step_price_item")
    suspend fun clearBranchStepPriceItem()
}