package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.sync.CategoryListItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuCatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuCatList(categoryListItem: List<CategoryListItem>)

    @Query("SELECT * FROM menu_category_list WHERE menuId = :menuId AND isActive = '1' ORDER BY categoryOrder ASC")
    suspend fun getMenuCatList(menuId:Int): List<CategoryListItem>

    @Query("""
    SELECT DISTINCT c.*
    FROM menu_category_list c
    INNER JOIN menu_item_list i
        ON i.categoryId = c.categoryId
        AND i.isActive = '1'
        AND i.menuItemType LIKE '%' || :orderType || '%'
    WHERE c.menuId = :menuId
      AND c.isActive = '1'
    ORDER BY c.categoryOrder ASC
""")
    suspend fun getCategoriesWithItems(menuId: Int, orderType: String): List<CategoryListItem>

    @Query("""
    SELECT DISTINCT c.*
    FROM menu_category_list c
    INNER JOIN menu_item_list i
        ON i.categoryId = c.categoryId
        AND i.isActive = '1'
        AND i.menuItemType LIKE '%' || :orderType || '%'
    WHERE c.isActive = '1'
    ORDER BY c.categoryOrder ASC
""")
    fun getCategoriesWithItemsByOrderType(orderType: String): Flow<List<CategoryListItem>>


    @Query("SELECT * FROM menu_category_list WHERE isActive = '1' ORDER BY categoryOrder ASC")
    suspend fun getMenuAllCatList(): List<CategoryListItem>

    @Query("DELETE FROM menu_category_list") // Change the table name accordingly
    suspend fun clearTable()
}