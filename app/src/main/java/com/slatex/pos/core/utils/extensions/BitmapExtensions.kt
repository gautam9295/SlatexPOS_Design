package com.slatex.pos.core.utils.extensions

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.util.Base64
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import coil.decode.SvgDecoder
import coil.imageLoader
import coil.request.ImageRequest
import com.slatex.pos.R
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.TableList
import java.io.ByteArrayOutputStream
import java.io.File

// ---------------------------
// Bitmap Extensions
// ---------------------------
/** Convert Bitmap to Base64 string */
fun Bitmap.toBase64(): String {
    val byteArrayOutputStream = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
    val byteArray = byteArrayOutputStream.toByteArray()
    return Base64.encodeToString(byteArray, Base64.NO_WRAP)
}





/** Convert Base64 string to Bitmap */
fun String.toBitmap(): Bitmap? {
    return try {
        val bytes = Base64.decode(this, Base64.NO_WRAP)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
        null
    }
}

// ---------------------------
// View Extensions
// ---------------------------

/** Render any View into a Bitmap with exact width & height */
fun View.toBitmap(width: Int, height: Int): Bitmap {
    val widthSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY)
    val heightSpec = View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)

    measure(widthSpec, heightSpec)
    layout(0, 0, width, height)

    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
        val canvas = Canvas(it)
        draw(canvas)
    }
}

// ---------------------------
// CanvasItem Extensions
// ---------------------------

/** Generate a Bitmap from CanvasItem with layout & color filter */

fun CanvasItem.toBitmap(context: Context): Bitmap {

    // ✅ Use fixed density context (same as createBitmapFromLayout)
    val fixedContext = context.mdpiContext()
    val inflater = LayoutInflater.from(fixedContext)

    val view = inflater.inflate(R.layout.table_layout_item, null, false)

    val imageView = view.findViewById<ImageView>(R.id.table_img)
    val tableNumber = view.findViewById<TextView>(R.id.table_number)

    tableNumber.text = tableName.toText()

    // ✅ Let ImageView handle scaling
    imageView.scaleType = ImageView.ScaleType.FIT_CENTER
    imageView.adjustViewBounds = true

    // ✅ Decode Base64 → Drawable/Bitmap (NO manual scaling)
    val bitmap = runCatching {
        val bytes = Base64.decode(homeBitmap, Base64.NO_WRAP)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()

    imageView.setImageBitmap(bitmap)

    imageView.imageTintList = ColorStateList.valueOf(
        ContextCompat.getColor(
            fixedContext,
            if (isBooked == true) R.color.light_pink_btn else R.color.table_color
        )
    )

    // ✅ EXACT same size logic
    val sizePx = 140

    view.measure(
        View.MeasureSpec.makeMeasureSpec(sizePx, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(sizePx, View.MeasureSpec.EXACTLY)
    )
    view.layout(0, 0, sizePx, sizePx)

    // ✅ Draw exactly once
    return Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).also {
        val canvas = Canvas(it)
        view.draw(canvas)
    }
}





//fun createBitmapFromLayout(context: Context, layoutResId: Int, item: TableList): Bitmap? {
//    // Inflate the layout to a View
//    val layoutInflater = LayoutInflater.from(context)
//    val view = layoutInflater.inflate(layoutResId, null)
//
//    // Measure and layout the view
//    view.measure(
//        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
//        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
//    )
//    view.layout(0, 0, view.measuredWidth, view.measuredHeight)
//    val imageView = view.findViewById<ImageView>(R.id.table_img)
//    val tableNumber = view.findViewById<TextView>(R.id.table_number)
//    tableNumber.text = item.tableName.toString()
//    val file = File(item.tableLocalPath)
//
//    if (file.exists()) {
//        imageView.load(file) {
//            decoderFactory(SvgDecoder.Factory())
//
//            listener(
//                onSuccess = { _, _ ->
//                    // Apply tint AFTER the SVG is loaded
//                    imageView.imageTintList =
//                        ColorStateList.valueOf(Color.parseColor("#F4D1D2"))
//                }
//            )
//        }
//    }
//
//    // Create a bitmap with the same dimensions as the view
//    val bitmap =
//        Bitmap.createBitmap(view.measuredWidth, view.measuredHeight, Bitmap.Config.ARGB_8888)
//    // Draw the view onto the bitmap's canvas
//    val canvas = Canvas(bitmap)
//    view.draw(canvas)
//
//    return bitmap
//}
fun Context.mdpiContext(): Context {
    val metrics = DisplayMetrics().apply {
        densityDpi = DisplayMetrics.DENSITY_140
        density = 1f
        scaledDensity = 1f
        widthPixels = resources.displayMetrics.widthPixels
        heightPixels = resources.displayMetrics.heightPixels
    }

    val config = Configuration(resources.configuration)
    config.densityDpi = DisplayMetrics.DENSITY_140

    return createConfigurationContext(config).apply {
        resources.displayMetrics.setTo(metrics)
    }
}

suspend fun createBitmapFromLayout(context: Context, layoutResId: Int, item: TableList): Bitmap? {
    val fixedContext = context.mdpiContext()
    val layoutInflater = LayoutInflater.from(fixedContext)

    val view = layoutInflater.inflate(layoutResId, null)

    val sizePx = 140 // EXACTLY 100px now

    view.measure(
        View.MeasureSpec.makeMeasureSpec(sizePx, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(sizePx, View.MeasureSpec.EXACTLY)
    )
    view.layout(0, 0, sizePx, sizePx)


    val imageView = view.findViewById<ImageView>(R.id.table_img)
    val tableNumber = view.findViewById<TextView>(R.id.table_number)
    tableNumber.text = item.tableName.toString()

    val file = File(item.tableLocalPath)
    if (file.exists()) {
        val request = ImageRequest.Builder(context)
            .data(file)
            .decoderFactory(SvgDecoder.Factory())
            .build()

        // Suspend function; must be called inside coroutine
        val result = context.imageLoader.execute(request)
        imageView.setImageDrawable(result.drawable)
        imageView.imageTintList = ColorStateList.valueOf(Color.parseColor("#F4D1D2"))
    }

    // Draw view into bitmap
    val bitmap = Bitmap.createBitmap(140, 140, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    view.draw(canvas)

    return bitmap
}

/** Convert CanvasItem to Base64 Bitmap directly */
fun CanvasItem.toBase64Bitmap(context: Context): String {
    return toBitmap(context).toBase64()
}


fun getBitmapFromVector(mContext: Context, @DrawableRes drawableRes: Int): Bitmap {
    val drawable = AppCompatResources.getDrawable(mContext, drawableRes)!!
    val bitmap = createBitmap(drawable.intrinsicWidth.takeIf { it > 0 } ?: 1,
        drawable.intrinsicHeight.takeIf { it > 0 } ?: 1)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}