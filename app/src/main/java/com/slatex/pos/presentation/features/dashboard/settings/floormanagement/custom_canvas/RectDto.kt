package com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas


import android.graphics.Rect
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class RectDto(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
) : Parcelable {

    fun width(): Int = right - left
    fun height(): Int = bottom - top

    fun toRect(): Rect = Rect(left, top, right, bottom)


    companion object {
        fun fromRect(rect: Rect): RectDto =
            RectDto(
                left = rect.left,
                top = rect.top,
                right = rect.right,
                bottom = rect.bottom
            )
    }
}
