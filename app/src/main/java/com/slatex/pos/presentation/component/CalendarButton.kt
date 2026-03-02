package com.slatex.pos.presentation.component

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slatex.pos.core.utils.DateUtil.SHORT_SERVER_DATE_FORMAT
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.theme.AppDimens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter


@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalendarButton(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceVariant,
    selectedDate: String? = null,          // yyyy-MM-dd
    borderWidth: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    borderRadius: Dp = 0.dp,
    enablePreviousDate: Boolean = true,   // default false
    enableFutureDate: Boolean = false,      // default true
    onDateSelected: (String) -> Unit       // yyyy-MM-dd
) {
    val myPrefs = remember { MyPrefs() }

    var showDialog by remember { mutableStateOf(false) }

    // Display formatter (UI only)
    val displayFormatter = remember {
        DateTimeFormatter.ofPattern(
            myPrefs[MyPrefs.androidDisplayDate, ""].substringBefore(" ")
        )
    }

    // Server formatter
    val serverFormatter = remember {
        DateTimeFormatter.ofPattern(SHORT_SERVER_DATE_FORMAT)
    }

    // INITIAL DATE — MUST USE UTC
    val initialMillis = remember(selectedDate) {
        selectedDate
            ?.let {
                LocalDate.parse(it, serverFormatter)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
            } ?: 0L
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val pickedDate = Instant.ofEpochMilli(utcTimeMillis)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate()

                val today = LocalDate.now(ZoneOffset.UTC)

                val pastAllowed =
                    enablePreviousDate || !pickedDate.isBefore(today)

                val futureAllowed =
                    enableFutureDate || !pickedDate.isAfter(today)

                return pastAllowed && futureAllowed
            }
        }
    )

    // -------- BUTTON UI --------
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(AppDimens.radius8))
            .background(color)
            .clickable { showDialog = true }
            .border(borderWidth, borderColor, RoundedCornerShape(borderRadius))
            .padding(
                horizontal = AppDimens.padding12,
                vertical = AppDimens.padding16
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = selectedDate
                ?.let {
                    LocalDate.parse(it, serverFormatter)
                        .format(displayFormatter)
                } ?: "Select date",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.width(AppDimens.padding8))

        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = "Select date"
        )
    }

    // -------- DATE PICKER DIALOG --------
    if (showDialog) {
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val pickedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .format(serverFormatter)

                            onDateSelected(pickedDate)
                        }
                        showDialog = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                state = datePickerState
            )
        }
    }
}





