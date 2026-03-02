package com.slatex.pos.presentation.component.table

import android.R.attr.contentDescription
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.slatex.pos.R
import com.slatex.pos.theme.TableSelected
import com.slatex.pos.theme.TableUnselected

@Composable
fun TableItemComposable(
    tableName: String,
    homeBitmap: Bitmap?,
    isBooked: Boolean,
    modifier: Modifier = Modifier,
    width: Dp,
    height: Dp
) {
    val tintColor = if (isBooked) TableSelected else TableUnselected
    val colorFilter = ColorFilter.tint(tintColor)

    Box(
        modifier = modifier
            .size(width, height)
    ) {

        // Background Image
        Image(
            bitmap = (homeBitmap ?: BitmapFactory.decodeResource(
                LocalContext.current.resources,
                R.drawable.bg_rounded_stroke
            )).asImageBitmap(),
            contentDescription = "Table Image",
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Fit,
            colorFilter = colorFilter
        )

        // Table number
        Text(
            text = tableName,
            modifier = Modifier
                .align(Alignment.Center)
                .width(width / 2), // same as @dimen/_30sdp
            maxLines = 2,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
