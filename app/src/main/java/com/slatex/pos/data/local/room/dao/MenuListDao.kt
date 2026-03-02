package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.sync.MenuListItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuListDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuList(menuList: List<MenuListItem>)

    @Query("SELECT * FROM menu_list WHERE isActive = '1' ORDER BY menuOrder ASC")
    suspend fun getMenuList(): List<MenuListItem>

    @Query("""
    SELECT DISTINCT m.*
    FROM menu_list m
    INNER JOIN menu_category_list c 
        ON c.menuId = m.menuId
        AND c.isActive = '1'
    INNER JOIN menu_item_list i 
        ON i.categoryId = c.categoryId
        AND i.isActive = '1'
        AND i.menuItemType LIKE '%' || :orderType || '%'
    WHERE m.isActive = '1'
    ORDER BY m.menuOrder ASC
""")
    fun getMenusWithItems(orderType: String): Flow<List<MenuListItem>>


    @Query("DELETE FROM menu_list") // Change the table name accordingly
    suspend fun clearTable()

}