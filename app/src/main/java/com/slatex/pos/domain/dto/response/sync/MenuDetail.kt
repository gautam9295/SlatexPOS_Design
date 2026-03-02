package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class MenuDetail(

	@field:SerializedName("category_list")
	val categoryList: List<CategoryListItem>? = null,

	@field:SerializedName("menu_list")
	val menuList: List<MenuListItem>? = null,

	@field:SerializedName("item_list")
	val itemList: List<ItemListItem>? = null,

	@field:SerializedName("item_size_list")
	val itemSizeList: List<ItemSizeList>? = null,

	@field:SerializedName("modifiers")
	val modifiers: Modifiers? = null
): Parcelable