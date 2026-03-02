package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "tender_price_details")
data class TenderPriceDetail (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val value: Double,
    var quantity: Int = 1
): Parcelable