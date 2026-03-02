package com.slatex.pos.core.utils

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Rect
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Patterns
import android.view.WindowManager
import androidx.compose.ui.graphics.Color
import com.slatex.pos.BuildConfig
import com.slatex.pos.MyApp
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.model.RoleAccess
import com.slatex.pos.presentation.features.dashboard.ModuleFlags
import com.slatex.pos.presentation.features.dashboard.settings.floormanagement.custom_canvas.RectDto
import com.slatex.pos.theme.DeliveryTabBadgeColor
import com.slatex.pos.theme.DeliveryTabBgColor
import com.slatex.pos.theme.DineInTabBadgeColor
import com.slatex.pos.theme.DineInTabBgColor
import com.slatex.pos.theme.TakeAwayTabBadgeColor
import com.slatex.pos.theme.TakeAwayTabBgColor
import com.slatex.pos.theme.WebTabBadgeColor
import com.slatex.pos.theme.WebTabBgColor
import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

object Util {

    fun md5(input: String): String {
        val bytes = MessageDigest.getInstance("MD5").digest(input.toByteArray())
        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }

    fun isValidEmail(target: CharSequence): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(target).matches()
    }

    fun handlePhoneClick(context: Context, phone: String, onCopy: (String) -> Unit) {
        val uri = Uri.parse("tel:$phone")
        val intent = Intent(Intent.ACTION_DIAL, uri)

        // Check if there is an app that can handle the intent
        if (intent.resolveActivity(context.packageManager) != null) {
            try {
                context.startActivity(intent)
            } catch (s: SecurityException) {
                Logger.e("${s.message}")
                copyToClipboard(context, phone)
                onCopy("Copied to clipboard.")
            }
        } else {
            Logger.e("Intent not found")
            // Handle the case where no app can handle the dial intent
            copyToClipboard(context, phone)
            onCopy("Copied to clipboard.")
        }
    }

    private fun copyToClipboard(context: Context, text: String) {
        val clipboardManager =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("label", text)
        clipboardManager.setPrimaryClip(clip)
    }

    fun Context.findActivity(): Activity {
        var context = this
        while (context is ContextWrapper) {
            if (context is Activity) return context
            context = context.baseContext
        }
        throw IllegalStateException("no activity")
    }


    fun displaySystemDialog(sTitle: String?, sMassage: String?) {
        val refresh = Handler(Looper.getMainLooper())
        refresh.post {
            val alertDialog = AlertDialog.Builder(MyApp.appContext)
                .setTitle(sTitle)
                .setMessage(sMassage)
                .create()
            alertDialog.setButton(
                AlertDialog.BUTTON_NEUTRAL,
                "OK"
            ) { dialog, which -> alertDialog.dismiss() }
            alertDialog.window!!.setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT)
            alertDialog.show()
        }
    }


    fun isOnline(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val capabilities =
            connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
        if (capabilities != null) {
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) && capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                ) -> {
//                    Logger.i("Internet :-  NetworkCapabilities.TRANSPORT_CELLULAR")
                    return true
                }

                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) && capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                ) -> {
//                    Logger.i("Internet :-  NetworkCapabilities.TRANSPORT_WIFI")
                    return true
                }

                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) && capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                ) -> {
//                    Logger.i("Internet :-  NetworkCapabilities.TRANSPORT_ETHERNET")
                    return true
                }
                /* capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) -> {
                     Logger.i("Internet :-  NetworkCapabilities.NET_CAPABILITY_INTERNET")
                     return true
                 }*/
            }
        }
        return false
    }

    fun getGreetingMessage(): String {
        val timeZone = ZoneId.of(MyPrefs()[MyPrefs.TIME_ZONE, "America/Edmonton"])

        val hour = LocalTime.now(timeZone).hour

        return when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Good Night"
        }
    }


    fun flagsBasedOnModuleListIdForSideBar(moduleListId: String?): ModuleFlags {
        val modules = moduleListId?.split(",") ?: emptyList()
        val showTimecard = "1" in modules
        val showCashDrawer = "2" in modules
        val showGiftCard = "3" in modules
        return ModuleFlags(showTimecard, showCashDrawer, showGiftCard)
    }


    fun getStatusColors(status: Int): Pair<Color, Color> {

        return when (status) {

            0 -> Pair(
                DineInTabBgColor,   // Blue Text
                DineInTabBadgeColor    // Light Blue Background
            )

            1 -> Pair(
                TakeAwayTabBgColor,   // Green Text
                TakeAwayTabBadgeColor   // Light Green BG
            )

            2 -> Pair(
                DeliveryTabBgColor,   // Red Text
                DeliveryTabBadgeColor    // Light Red BG
            )

            4, 3 -> Pair(
                WebTabBgColor,   // Amber
                WebTabBadgeColor    // Light Amber BG
            )

            else -> Pair(
                Color.Black,
                Color.White    // Neutral BG
            )
        }
    }

    fun returnStatusAndColor(paymentStatus: Int): Pair<Color, String> {

        when (paymentStatus) {


            RoleAccess.ORDER_PARTIALLY_PAID.id -> {
                return Color.Green to "OPEN BALANCE"
            }

            RoleAccess.ORDER_COMPLETED.id -> {
                return Color.Green to "PAID"
            }

            RoleAccess.ORDER_VOID.id -> {
                return Color.Red to "VOID"
            }

            RoleAccess.ORDER_PLACED.id -> {
                return Color.Red to "UNPAID"
            }

            RoleAccess.ORDER_COMPLIMENTARY.id -> {
                return Color.Green to "COMPLIMENTARY"
            }

            RoleAccess.ORDER_REFUNDED.id -> {
                return Color.Red to "REFUNDED"
            }

            else -> {
                return Color.Black to ""
            }

        }

    }

    fun getOrderTypeBasedOnOrderMode(orderType: String): String {
        return when (orderType) {
            "1" -> "TakeAway"
            "2" -> "Delivery"
            else -> "Dine-In"

        }
    }

    fun convertAmountToWords(amountStr: String, currency: String = "CAD"): String {
        val amount = BigDecimal(amountStr).setScale(2, RoundingMode.HALF_UP)

        val integerPart = amount.toBigInteger().toInt()
        val decimalPart = amount.remainder(BigDecimal.ONE).movePointRight(2).toInt()

        val integerWords = numberToWords(integerPart)
        val decimalWords = numberToWords(decimalPart)

        return "$currency $integerWords dollars and $decimalWords cents only"
    }

    fun numberToWords(num: Int): String {
        if (num == 0) return "zero"

//        val units = arrayOf("", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine")
//        val teens = arrayOf("ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen", "seventeen", "eighteen", "nineteen")
//        val tens = arrayOf("", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety")
        val thousands = arrayOf("", "thousand", "million", "billion")

        var n = num
        var word = ""
        var place = 0

        while (n > 0) {
            val chunk = n % 1000
            if (chunk != 0) {
                val chunkWords = convertChunk(chunk)
                word = "$chunkWords ${thousands[place]} $word".trim()
            }
            n /= 1000
            place++
        }
        return word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }

    fun convertChunk(num: Int): String {
        val units =
            arrayOf("", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine")
        val teens = arrayOf(
            "ten",
            "eleven",
            "twelve",
            "thirteen",
            "fourteen",
            "fifteen",
            "sixteen",
            "seventeen",
            "eighteen",
            "nineteen"
        )
        val tens = arrayOf(
            "",
            "",
            "twenty",
            "thirty",
            "forty",
            "fifty",
            "sixty",
            "seventy",
            "eighty",
            "ninety"
        )

        var result = ""
        val hundreds = num / 100
        val remainder = num % 100
        val tensPlace = remainder / 10
        val onesPlace = remainder % 10

        if (hundreds > 0) {
            result += "${units[hundreds]} hundred "
        }
        if (remainder in 10..19) {
            result += teens[remainder - 10]
        } else {
            if (tensPlace > 0) {
                result += tens[tensPlace] + " "
            }
            if (onesPlace > 0) {
                result += units[onesPlace]
            }
        }
        return result.trim()
    }

    fun RectDto.width(): Int = right - left
    fun RectDto.height(): Int = bottom - top
    fun RectDto.offsetTo(newLeft: Int, newTop: Int): RectDto {
        val w = width()
        val h = height()
        return copy(
            left = newLeft,
            top = newTop,
            right = newLeft + w,
            bottom = newTop + h
        )
    }

    fun Rect.isStrictlyOverlapping(
        other: Rect,
        gapPx: Int = 4   // 👈 IMPORTANT (2–6 is ideal)
    ): Boolean {
        val a = Rect(
            left + gapPx,
            top + gapPx,
            right - gapPx,
            bottom - gapPx
        )

        val b = Rect(
            other.left + gapPx,
            other.top + gapPx,
            other.right - gapPx,
            other.bottom - gapPx
        )
        Logger.i("Rect $a $b")

        // If shrinking collapses rect, don't block
        if (a.width() <= 0 || a.height() <= 0) return false
        if (b.width() <= 0 || b.height() <= 0) return false

        return Rect.intersects(a, b)
    }

    fun RectDto.intersects(other: RectDto): Boolean =
        left < other.right &&
                right > other.left &&
                top < other.bottom &&
                bottom > other.top

    fun Rect.overlapsVisually(
        other: Rect,
        insetPx: Int = 20 // 👈 tune: 16–24 works for your images
    ): Boolean {

        val a = Rect(
            left + insetPx,
            top + insetPx,
            right - insetPx,
            bottom - insetPx
        )

        val b = Rect(
            other.left + insetPx,
            other.top + insetPx,
            other.right - insetPx,
            other.bottom - insetPx
        )

        // Safety: if rect collapses, allow placement
        if (a.width() <= 0 || a.height() <= 0) return false
        if (b.width() <= 0 || b.height() <= 0) return false

        return Rect.intersects(a, b)
    }

    fun generateTerminalNumber(branchId: Int, terminalId: Int): Int {
        require(terminalId in 0..99) { "Terminal ID must be between 0 and 99" }

        return branchId * 100 + terminalId
    }

}