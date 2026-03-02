package com.slatex.pos.presentation.component.dialog

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.slatex.pos.R
import com.slatex.pos.core.utils.DateUtil.SERVER_TIMESTAMP
import com.slatex.pos.data.local.preference.MyPrefs
import java.text.SimpleDateFormat
import java.util.*

private enum class PickerStep {
    DATE, TIME
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerDialog(
    maxDays: Int? = null,
    initialDateTime: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val context = LocalContext.current

    val apiTimeZone = MyPrefs()[MyPrefs.TIME_ZONE, ""]
    val timeZone = TimeZone.getTimeZone(apiTimeZone)

    val sdf = remember {
        SimpleDateFormat(SERVER_TIMESTAMP, Locale.getDefault()).apply {
            this.timeZone = timeZone
        }
    }

    val selectedCal = remember {
        Calendar.getInstance(timeZone).apply {
            initialDateTime?.let {
                runCatching { time = sdf.parse(it)!! }
            }
        }
    }

    var step by remember { mutableStateOf(PickerStep.DATE) }

    val utc = TimeZone.getTimeZone("UTC")

    val todayUtcStart = Calendar.getInstance(utc).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val maxUtcEnd = remember(maxDays) {
        if (maxDays == null || maxDays == 0) {
            null
        } else {
            Calendar.getInstance(utc).apply {
                add(Calendar.DAY_OF_MONTH, maxDays)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
        }
    }

    // ---------------- DATE PICKER ----------------
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedCal.timeInMillis,
        selectableDates = object : SelectableDates {

            override fun isSelectableDate(utcTimeMillis: Long): Boolean {

                if (utcTimeMillis < todayUtcStart.timeInMillis) {
                    return false
                }

                maxUtcEnd?.let {
                    if (utcTimeMillis > it.timeInMillis) {
                        return false
                    }
                }

                return true
            }
        }
    )

    if (step == PickerStep.DATE) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->

                            val utcCal = Calendar.getInstance(utc).apply {
                                timeInMillis = utcMillis
                            }

                            selectedCal.set(
                                utcCal.get(Calendar.YEAR),
                                utcCal.get(Calendar.MONTH),
                                utcCal.get(Calendar.DAY_OF_MONTH),
                                selectedCal.get(Calendar.HOUR_OF_DAY),
                                selectedCal.get(Calendar.MINUTE),
                                0
                            )
                        }
                        step = PickerStep.TIME
                    }
                ) {
                    Text("Next")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // ---------------- TIME PICKER ----------------
    if (step == PickerStep.TIME) {

        val timePickerDialog = TimePickerDialog(
            context,
            R.style.CustomTimePickerTheme,
            { _, hour, minute ->

                val tempCal = selectedCal.clone() as Calendar
                tempCal.set(Calendar.HOUR_OF_DAY, hour)
                tempCal.set(Calendar.MINUTE, minute)
                tempCal.set(Calendar.SECOND, 0)

                // 🔥 If maxDays restriction exists, validate last day time
                if (maxDays != null && maxDays != 0 && maxUtcEnd != null) {

                    val maxLocalCal = Calendar.getInstance(timeZone).apply {
                        timeInMillis = maxUtcEnd.timeInMillis
                    }

                    val isSameMaxDay =
                        tempCal.get(Calendar.YEAR) == maxLocalCal.get(Calendar.YEAR) &&
                                tempCal.get(Calendar.DAY_OF_YEAR) == maxLocalCal.get(Calendar.DAY_OF_YEAR)

                    if (isSameMaxDay && tempCal.after(maxLocalCal)) {
                        Toast.makeText(
                            context,
                            "Time exceeds allowed limit",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@TimePickerDialog
                    }
                }

                selectedCal.time = tempCal.time
                onConfirm(sdf.format(selectedCal.time))
            },
            selectedCal.get(Calendar.HOUR_OF_DAY),
            selectedCal.get(Calendar.MINUTE),
            false
        )

        timePickerDialog.setOnCancelListener {
            onDismiss()
        }

        timePickerDialog.show()
    }
}
