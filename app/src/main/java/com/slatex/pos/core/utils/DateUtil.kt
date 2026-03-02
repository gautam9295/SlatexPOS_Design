package com.slatex.pos.core.utils

import android.os.Build
import androidx.annotation.RequiresApi
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object DateUtil {

    const val SERVER_TIMESTAMP = "yyyy-MM-dd HH:mm:ss"
    const val ORDER_COLLECTION_TIME = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
    const val SERVER_TIMESTAMP_MILLIS = "yyyy-MM-dd HH:mm:ss.SSS"
    const val SHORT_SERVER_DATE_FORMAT = "yyyy-MM-dd"
    const val SHORT_DATE_FORMAT = "dd-MM-yyyy"
    const val TIME_FORMAT = "hh:mm aa"
    const val DISPLAY_FULL_DATE_FORMAT = "$SHORT_DATE_FORMAT $TIME_FORMAT"
    const val SERVER_LOCAL_TIMESTAMP = "dd/MM/yyyy HH:mm:ss"

    val myPref = MyPrefs()
    fun getShortCurrentDate(defaultDateFormat: String = SHORT_SERVER_DATE_FORMAT): String {
        val df = SimpleDateFormat(defaultDateFormat, Locale.getDefault())
        df.timeZone = TimeZone.getDefault()
        return df.format(Date()).uppercase()
    }

    fun currentDateTime(format: String = SERVER_TIMESTAMP): String {
        val dateFormat = SimpleDateFormat(format, Locale.getDefault())
        dateFormat.timeZone = TimeZone.getDefault()
        return dateFormat.format(Calendar.getInstance().time).replace(".", "").replace("am", "AM")
            .replace("pm", "PM")
    }

    fun changeFormat(
        date: String?,
        fromFormat: String = SERVER_TIMESTAMP,
        toFormat: String = SERVER_TIMESTAMP
    ): String {
        if (date.isNullOrEmpty())
            return ""

        return try {
            val fromFormatter = SimpleDateFormat(fromFormat, Locale.US)
            val toFormatter = SimpleDateFormat(toFormat, Locale.US)
            val dateObj = fromFormatter.parse(date)
            dateObj?.let {
                return toFormatter.format(it)
                    .replace("am", "AM")
                    .replace("pm", "PM")
            }
            ""
        } catch (e: Exception) {
            ""
        }
    }

    fun String.toFormattedDate(
        inputFormat: String = "yyyy-MM-dd HH:mm:ss",
        outputFormat: String = MyPrefs()[MyPrefs.androidDisplayDate, ""]
    ): String {
        return try {
            val inputDateFormat = SimpleDateFormat(inputFormat, Locale.getDefault())
            val outputDateFormat = SimpleDateFormat(outputFormat, Locale.getDefault())
            val date = inputDateFormat.parse(this)
            if (date != null) {
                outputDateFormat.format(date).replace(".", "").replace("am", "AM")
                    .replace("pm", "PM")
            } else {
                this
            }
        } catch (e: Exception) {
            this // Return original string if parsing fails
        }
    }

    fun String.toFormattedDate2(
        inputFormat: String = "yyyy-MM-dd HH:mm:ss",
        outputFormat: String = MyPrefs()[MyPrefs.androidDisplayDate, ""]
        // outputFormat: String = "yyyy-MM-dd\nhh:mm:ss a"
    ): String {
        return try {
            val inputDateFormat = SimpleDateFormat(inputFormat, Locale.getDefault())
            val outputDateFormat = SimpleDateFormat(outputFormat, Locale.getDefault())

            val date = inputDateFormat.parse(this)
            if (date != null) {
                outputDateFormat.format(date).replace(".", "").replace("am", "AM")
                    .replace("pm", "PM")
            } else {
                this
            }
        } catch (e: Exception) {
            this // Return original string if parsing fails
        }
    }

    fun getFormattedDate(timeInMillis: Long): String {
        val calender = Calendar.getInstance()
        calender.timeInMillis = timeInMillis
        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        return dateFormat.format(calender.timeInMillis)
    }

    fun convertMillisToDate(millis: Long): String {
        val formatter = SimpleDateFormat("dd-MM-yyyy")
        return formatter.format(Date(millis))
    }

    fun getCurrentDateGmt(): String {
        val sdf = SimpleDateFormat(SHORT_SERVER_DATE_FORMAT, Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun getCurrentTimestampDB(): String {
        val currentTimestamp = System.currentTimeMillis()

        val employeeId = myPref[MyPrefs.C_EMPLOYEE_ID, 0].toString()
        val terminalId = myPref[MyPrefs.TERMINAL_ID, 0].toString()

        val concatenatedString = currentTimestamp.toString() + "_" + employeeId + "_" + terminalId

        return concatenatedString
    }

    fun getCurrentDateTimeUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun getCurrentTimestamp(): Long = System.currentTimeMillis()


    fun getCurrentTimeZONEDateTime(): String {
        val apiTimeZone = myPref[MyPrefs.TIME_ZONE, ""]
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone(apiTimeZone)
        return sdf.format(Date())
    }

    fun formatToTimeOnly(dateString: String): String {
        return try {
            val apiTimeZone = myPref[MyPrefs.TIME_ZONE, ""]
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

            // Apply target timezone to output
            outputFormat.timeZone = TimeZone.getTimeZone(apiTimeZone)

            // Parse using system default timezone
            val date = inputFormat.parse(dateString)
            if (date != null) outputFormat.format(date) else ""
        } catch (e: Exception) {
            ""
        }
    }
    fun formatTimestamp(timestamp: Long, pattern: String, timeZoneId: String? = null): String {
        val date = Date(timestamp)
        val formatter = SimpleDateFormat(pattern, Locale.getDefault())
        if (timeZoneId != null) {
            formatter.timeZone = TimeZone.getTimeZone(timeZoneId)
        }
        return formatter.format(date).replace(".", "").replace("am", "AM").replace("pm", "PM")
    }

    fun String.utcToLocalHome(): String {
        return try {
            val inputFormat =
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
            val dateApi = myPref[MyPrefs.androidDisplayDate, ""].split(" ")[0]

            // Use "hh:mm:ss a" but force uppercase for AM/PM
            val outputFormat = SimpleDateFormat("$dateApi\nhh:mm a", Locale.getDefault()).apply {
                timeZone = TimeZone.getDefault() // Convert to local timezone
            }

            val date = inputFormat.parse(this)
            date?.let {
                outputFormat.format(it).replace(".", "").replace("am", "AM").replace("pm", "PM")
            } ?: this
        } catch (e: Exception) {
            this
        }
    }

    fun addMinutesToCurrentDateTime(minutesToAdd: Int): String {
        val format = SimpleDateFormat(ORDER_COLLECTION_TIME, Locale.getDefault())
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MINUTE, minutesToAdd) // Add minutes to the Calendar
        return format.format(calendar.time) // Format Calendar back to String
    }

    fun convertStringToDateTime(
        dateTimeStr: String,
        dateTimeFormat: String = SERVER_TIMESTAMP
    ): Date {
        val format = SimpleDateFormat(dateTimeFormat, Locale.getDefault())
        return format.parse(dateTimeStr)!!
    }
    fun convertDateFormat(dateString: String): String {
        val inputFormat = SimpleDateFormat(SERVER_TIMESTAMP, Locale.getDefault())
        val outputFormat = SimpleDateFormat(
            ORDER_COLLECTION_TIME,
            Locale.getDefault()
        )// Desired output format
        val date = inputFormat.parse(dateString) // Parse the input date
        return outputFormat.format(date!!) // Format the parsed date
    }

    fun convertToIso8601Utc(dateTimeStr: String): String? {
        val knownFormats = listOf(
            "yyyy-MM-dd,HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd"
        )

        for (formatStr in knownFormats) {
            try {
                val parser = SimpleDateFormat(formatStr, Locale.getDefault())
                if (formatStr.contains("'Z'")) {
                    parser.timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = parser.parse(dateTimeStr)
                if (date != null) {
                    val isoFormat =
                        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                    isoFormat.timeZone = TimeZone.getTimeZone("UTC")
                    return isoFormat.format(date)
                }
            } catch (e: Exception) {
                // Ignore and try next format
            }
        }

        return null // If none matched
    }


    fun formatDate(date: String): String {
        return date.format(DateTimeFormatter.ofPattern(SHORT_SERVER_DATE_FORMAT))
    }


    fun String.utcToLocal(): String {
        return try {
            val inputFormat =
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
            val outputFormat = SimpleDateFormat(
                myPref[MyPrefs.androidDisplayDate, ""],
                Locale.getDefault()
            ).apply {
                timeZone = TimeZone.getDefault() // Convert to local timezone
            }
            val date = inputFormat.parse(this)
            date?.let {
                outputFormat.format(it).replace(".", "").replace("am", "AM").replace("pm", "PM")
            } ?: this
        } catch (e: Exception) {
            this
        }
    }

    fun String.utcToLocalDateOnly(): String {
        return try {
            val inputFormat = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                Locale.getDefault()
            ).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }

            val fullFormat = SimpleDateFormat(
                myPref[MyPrefs.androidDisplayDate, "dd MMM yyyy"],
                Locale.getDefault()
            ).apply {
                timeZone = TimeZone.getDefault()
            }

            val date = inputFormat.parse(this)
            date?.let {
                fullFormat.format(it)
                    .substringBefore(" ") // ✅ removes time
            } ?: this
        } catch (e: Exception) {
            this
        }
    }

    fun getDateBeforeHours(hours: Long): String {
        val currentTimeMillis = System.currentTimeMillis()
        val before48HoursMillis = currentTimeMillis - TimeUnit.HOURS.toMillis(hours)

        val date = Date(before48HoursMillis)

        val formatter = SimpleDateFormat(ORDER_COLLECTION_TIME, Locale.getDefault())
        formatter.timeZone = TimeZone.getTimeZone("UTC") // ensure Zulu (UTC) timezone
        return formatter.format(date)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun calculateTotalTime(startDateTime: String, endDateTime: String): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

        val start = LocalDateTime.parse(startDateTime, formatter)
        val end = LocalDateTime.parse(endDateTime, formatter)

        val duration = Duration.between(start, end).coerceAtLeast(Duration.ZERO)

        val totalSeconds = duration.seconds

        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun calculateTotalBreakTime(
        breaks: List<BreakInBreakOut>
    ): String {

        if (breaks.isEmpty()) return "00:00:00"

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

        val totalSeconds = breaks.sumOf { item ->
            if (
                item.breakStartTime.isNullOrEmpty() ||
                item.breakEndTime.isNullOrEmpty() ||
                item.breakStartTime == "0" ||
                item.breakEndTime == "0"
            ) {
                0L
            } else {
                val start = LocalDateTime.parse(item.breakStartTime, formatter)
                val end = LocalDateTime.parse(item.breakEndTime, formatter)
                Duration.between(start, end).seconds
            }
        }

        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun getElapsedTime(
        clockIn: String
    ): String {
        val apiTimeZone = myPref[MyPrefs.TIME_ZONE, ""]
        val timeZone = TimeZone.getTimeZone(apiTimeZone)

        val sdf = SimpleDateFormat(SERVER_TIMESTAMP, Locale.getDefault()).apply {
            this.timeZone = timeZone
        }

        val clockInDate = sdf.parse(clockIn) ?: return "00:00:00"
        val diffMillis = Date().time - clockInDate.time

        val totalSeconds = diffMillis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }


    fun isFutureDateTime(
        selectedDateTime: String,
        format: String = SERVER_TIMESTAMP // yyyy-MM-dd HH:mm:ss
    ): Boolean {
        return try {

            val apiTimeZone = myPref[MyPrefs.TIME_ZONE, "UTC"]
            val serverTimeZone = TimeZone.getTimeZone(apiTimeZone)
            val sdf = SimpleDateFormat(format, Locale.getDefault()).apply {
                timeZone = serverTimeZone
            }
            val selectedCal = Calendar.getInstance(serverTimeZone).apply {
                time = sdf.parse(selectedDateTime) ?: return false
            }
            val nowCal = Calendar.getInstance(serverTimeZone)
            selectedCal.set(Calendar.SECOND, 0)
            selectedCal.set(Calendar.MILLISECOND, 0)
            nowCal.set(Calendar.SECOND, 0)
            nowCal.set(Calendar.MILLISECOND, 0)
            val utcZone = TimeZone.getTimeZone("UTC")
            val selectedUtc = Calendar.getInstance(utcZone).apply {
                timeInMillis = selectedCal.timeInMillis
            }
            val nowUtc = Calendar.getInstance(utcZone).apply {
                timeInMillis = nowCal.timeInMillis
            }
            selectedUtc.timeInMillis >= nowUtc.timeInMillis

        } catch (e: Exception) {
            Logger.e("isFutureDateTime error: ${e.message}")
            false
        }
    }

}