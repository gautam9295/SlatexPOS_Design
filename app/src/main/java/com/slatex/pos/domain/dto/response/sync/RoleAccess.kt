package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class RoleAccess(

	@SerializedName("sequence")
	val sequence: Int? = null,

	@SerializedName("parent_access_role_id")
	val parentAccessRoleId: Int? = null,

	@SerializedName("is_active")
	val isActive: String? = null,

	@SerializedName("role_type")
	val roleType: String? = null,

	@SerializedName("description")
	val description: String? = null,

	@SerializedName("m_access_role_id")
	val mAccessRoleId: Int? = null,

	@SerializedName("access_role_name")
	val accessRoleName: String? = null,

	@SerializedName("is_delete")
	val isDelete: String? = null
): Parcelable
