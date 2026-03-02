package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.ItemListItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItemList(categoryListItem: List<ItemListItem>)

    @Query("SELECT * ,CASE WHEN :orderType = '1' THEN COALESCE(priceTakeaway, price) WHEN :orderType = '2' THEN COALESCE(priceDelivery, price) ELSE price END as price FROM menu_item_list WHERE categoryId = :catID AND isActive = '1' AND menuItemType  LIKE '%' || :orderType || '%' ORDER BY itemOrder ASC")
    suspend fun getMenuItemList(catID:Int,orderType: String): List<ItemListItem>

    @Query("SELECT * ,CASE WHEN :orderType = '1' THEN COALESCE(priceTakeaway, price) WHEN :orderType = '2' THEN COALESCE(priceDelivery, price) ELSE price END as price FROM menu_item_list WHERE isActive = '1' AND menuItemType  LIKE '%' || :orderType || '%' ORDER BY itemOrder ASC")
    fun getMenuItemListByOrderType(orderType: String): Flow<List<ItemListItem>>

    @Query("SELECT * FROM menu_item_list WHERE isActive = '1' ORDER BY itemOrder ASC")
    suspend fun getMenuAllItemList(): List<ItemListItem>

    @Query("SELECT *,CASE WHEN :orderType = '1' THEN COALESCE(priceTakeaway, price) WHEN :orderType = '2' THEN COALESCE(priceDelivery, price) ELSE price END as price FROM menu_item_list WHERE menuItemType LIKE '%' || :orderType || '%'  AND itemName  LIKE '%' || :itemName || '%' AND isActive = '1' ORDER BY itemOrder ASC")
    suspend fun getMenuItemSearchList(itemName:String,orderType: String): List<ItemListItem>

    @Query("DELETE FROM menu_item_list")
    suspend fun clearTable()

    @Query("SELECT *,CASE WHEN :orderType = '1' THEN COALESCE(priceTakeaway, price) WHEN :orderType = '2' THEN COALESCE(priceDelivery, price) ELSE price END as price FROM  menu_item_list WHERE isActive = '1' AND isFavourite = '1' AND menuItemType  LIKE '%' || :orderType || '%' ORDER BY itemOrder ASC")
    suspend fun getFavMenuItemList(orderType: String): List<ItemListItem>

    @Query("SELECT *,CASE WHEN :orderType = '1' THEN COALESCE(priceTakeaway, price) WHEN :orderType = '2' THEN COALESCE(priceDelivery, price) ELSE price END as price FROM  menu_item_list WHERE isActive = '1' AND isFavourite = '1' AND menuItemType  LIKE '%' || :orderType || '%' ORDER BY itemOrder ASC")
    fun getFavMenuItemListByOrderType(orderType: String): Flow<List<ItemListItem>>

}