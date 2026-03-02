package com.slatex.pos.presentation.component.bottomsheet

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slatex.pos.R
import com.slatex.pos.presentation.component.button.CustomIconTextButton
import com.slatex.pos.presentation.component.timer.CircularCountdownTimer
import com.slatex.pos.presentation.features.auth.pin.EmployeeDetailsToDisplay
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.CheckInButtonColor
import com.slatex.pos.theme.CheckInSuccessColor
import com.slatex.pos.theme.CheckOutButtonColor
import com.slatex.pos.theme.CheckOutSuccessColor
import com.slatex.pos.theme.EndBreakButtonColor
import com.slatex.pos.theme.EndBreakSuccessColor
import com.slatex.pos.theme.SlatexPosTheme
import com.slatex.pos.theme.StartBreakButtonColor
import com.slatex.pos.theme.StartBreakSuccessColor
import kotlinx.coroutines.delay


/// don't remove any parameter or commented code for now as it amy be needed in future
@Composable
fun TimeCardBottomSheet(
    timeCardState: TimeCardState,
    empDetails: EmployeeDetailsToDisplay,
    onCheckIn: () -> Unit,
    onCheckOut: () -> Unit,
    onStartBreak: () -> Unit,
    onEndBreak: () -> Unit,
    onCloseSuccess: () -> Unit
) {

    when (timeCardState) {

        /* ---------------------------------------------------------
           CHECK IN OPTIONS
        --------------------------------------------------------- */
        TimeCardState.CheckInOptions -> {
            CompactActionCard(
                timeCardState = TimeCardState.CheckInOptions,
                leftTitle = empDetails.empList.empName ?: "-",
                leftSubtitle = "Order Receiver",
                leftId = "ID:${empDetails.empList.employeeId}",
                primaryText = "Check In",
                primaryColor = CheckInButtonColor,
                primaryIcon = R.drawable.ic_checkin_img,       // ⬅ HERE
                onPrimary = onCheckIn,
                onClose = onCloseSuccess
            )
        }

        /* ---------------------------------------------------------
           CHECK IN SUCCESS → AUTO CLOSE
        --------------------------------------------------------- */
        TimeCardState.CheckInSuccess -> {
            AutoCloseSuccessCard(
                background = CheckInSuccessColor,
                header = "Welcome!",
                name = empDetails.empList.empName ?: "-",
                role = "Order Receiver",
                id = "ID:${empDetails.empList.employeeId}",
                time = empDetails.time,
                rightLabel = "Check In",
                onAutoClose = onCloseSuccess
            )
        }

        /* ---------------------------------------------------------
           BREAK OPTIONS
        --------------------------------------------------------- */
        TimeCardState.BreakOptions -> {
            CompactActionCard(
                timeCardState = TimeCardState.BreakOptions,
                leftTitle = empDetails.empList.empName ?: "-",
                leftSubtitle = "Order Receiver",
                leftId = "ID:${empDetails.empList.employeeId}",
                primaryText = "Start Break",
                primaryColor = StartBreakButtonColor,
                secondaryText = "Check Out",
                secondaryColor = CheckOutButtonColor,
                onPrimary = onStartBreak,
                primaryIcon = R.drawable.ic_start_break_img,       // ⬅ HERE
                secondaryIcon = R.drawable.ic_checkout_img,       // ⬅ HERE
                onSecondary = onCheckOut,
                onClose = onCloseSuccess

            )
        }

        /* ---------------------------------------------------------
           BREAK START SUCCESS → AUTO CLOSE
        --------------------------------------------------------- */
        TimeCardState.BreakStartSuccess -> {
            AutoCloseSuccessCard(
                background = StartBreakSuccessColor,
                header = "Have Happy Meal",
                name = empDetails.empList.empName ?: "-",
                role = "Order Receiver",
                id = "ID:${empDetails.empList.employeeId}",
                time = empDetails.time,
                rightLabel = "Start Break",
                onAutoClose = onCloseSuccess
            )
        }

        /* ---------------------------------------------------------
           BREAK END OPTIONS
        --------------------------------------------------------- */
        TimeCardState.BreakEndOptions -> {
            CompactActionCard(
                timeCardState = TimeCardState.BreakEndOptions,
                leftTitle = empDetails.empList.empName ?: "-",
                leftSubtitle = "Order Receiver",
                leftId = "ID:${empDetails.empList.employeeId}",
                primaryText = "End Break",
                primaryColor = EndBreakButtonColor,
                onPrimary = onEndBreak,
                primaryIcon = R.drawable.ic_start_break_img,
                onClose = onCloseSuccess
            )
        }

        /* ---------------------------------------------------------
           BREAK END SUCCESS → AUTO CLOSE
        --------------------------------------------------------- */
        TimeCardState.BreakEndSuccess -> {
            AutoCloseSuccessCard(
                background = EndBreakSuccessColor,
                header = "Welcome Back!",
                name = empDetails.empList.empName ?: "-",
                role = "Order Receiver",
                id = "ID:${empDetails.empList.employeeId}",
                time = empDetails.time,
                rightLabel = "End Break",
                onAutoClose = onCloseSuccess
            )
        }

        /* ---------------------------------------------------------
           CHECKOUT SUCCESS → AUTO CLOSE
        --------------------------------------------------------- */
        TimeCardState.CheckOutSuccess -> {
            AutoCloseSuccessCard(
                background = CheckOutSuccessColor,
                header = "Have a Nice Day!",
                name = empDetails.empList.empName ?: "-",
                role = "Order Receiver",
                id = "ID:${empDetails.empList.employeeId}",
                time = empDetails.time,
                rightLabel = "Check Out",
                onAutoClose = onCloseSuccess
            )
        }

        else -> Unit
    }
}

/* ---------------------------------------------------------
   COMPACT ACTION CARD + Icons Added
--------------------------------------------------------- */
@Composable
private fun CompactActionCard(
    timeCardState: TimeCardState,
    leftTitle: String,
    leftSubtitle: String,
    leftId: String,
    primaryText: String,
    primaryColor: Color,
    primaryIcon: Int,
    onPrimary: () -> Unit,
    onClose: () -> Unit,
    secondaryText: String? = null,
    secondaryColor: Color = Color.LightGray,
    secondaryIcon: Int? = null,
    onSecondary: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .widthIn(min = 350.dp, max = 820.dp)
            .wrapContentHeight()
            .shadow(
                elevation = AppDimens.elevation8,
                shape = RoundedCornerShape(
                    topStart = AppDimens.dialogCornerRadius,
                    topEnd = AppDimens.dialogCornerRadius,
                    bottomStart = 0.dp,
                    bottomEnd = 0.dp
                ),
                clip = false
            )
            .background(
                color = Color.White,
                shape = RoundedCornerShape(
                    topStart = AppDimens.dialogCornerRadius,
                    topEnd = AppDimens.dialogCornerRadius,
                    bottomStart = 0.dp,
                    bottomEnd = 0.dp
                )
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppDimens.padding24, horizontal = AppDimens.padding16),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // LEFT PROFILE SECTION
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    leftTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
//                Text(
//                    leftSubtitle,
//                    style = MaterialTheme.typography.bodyMedium.copy(
//                        color = Color.Gray
//                    )
//                )
//                Text(
//                    leftId, style = MaterialTheme.typography.bodySmall.copy(
//                        color = Color.Gray
//                    )
//                )
            }

            // ---------------------------------------------------------
            // BUTTON ROW - KEEPS BUTTONS TOGETHER
            // ---------------------------------------------------------
            Row(
                modifier = Modifier.wrapContentWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
            ) {

                // PRIMARY BUTTON

                CustomIconTextButton(
                    modifier = Modifier.widthIn(min = AppDimens.padding50),
                    text = primaryText,
                    icon = primaryIcon,
                    bgColor = primaryColor,
                    onClick = onPrimary,
                )

                // SECONDARY BUTTON (optional)
                if (secondaryText != null && onSecondary != null && secondaryIcon != null) {
                    CustomIconTextButton(
                        modifier = Modifier.widthIn(min = AppDimens.padding50),
                        text = secondaryText,
                        icon = secondaryIcon,
                        bgColor = secondaryColor,
                        onClick = onSecondary,
                    )
                }


                // ---------------------------------------------------------
                // FIXED SPACE BEFORE CLOSE ICON
                // ---------------------------------------------------------
                Spacer(modifier = Modifier.width(AppDimens.padding8))

                // CLOSE ICON BUTTON (40dp circle)

//                CustomIconButton(
//                    icon = R.drawable.ic_close,
//                    bgColor = AppDarkBlue,
//                    onClick = onClose,
//                )


                key(timeCardState) {
                    CircularCountdownTimer(
                        totalSeconds = 15,
                        onFinished = onClose
                    )
                }

            }


        }
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL,
    device = Devices.AUTOMOTIVE_1024p, // Landscape device
)
@Composable
fun CompactActionCardPreView() {
    SlatexPosTheme {
        CompactActionCard(
            timeCardState = TimeCardState.BreakEndOptions,
            leftTitle = "Adam Smit",
            leftSubtitle = "Order Receiver",
            leftId = "ID:5555",
            primaryText = "Start Break",
            primaryColor = Color(0xFF1976D2),
            secondaryText = "Check Out",
            secondaryColor = Color(0xFFD32F2F),
            onPrimary = { },
            primaryIcon = R.drawable.ic_start_break_img,       // ⬅ HERE
            secondaryIcon = R.drawable.ic_checkout_img,       // ⬅ HERE
            onSecondary = { },
            onClose = {}

        )
    }
}


/* ---------------------------------------------------------
   SUCCESS CARD WITH AUTO CLOSE (NO X BUTTON)
--------------------------------------------------------- */
@Composable
private fun AutoCloseSuccessCard(
    background: Color,
    header: String,
    name: String,
    role: String,
    id: String,
    time: String,
    rightLabel: String,
    onAutoClose: () -> Unit
) {

    LaunchedEffect(Unit) {
        delay(3000)   // auto close after 3 seconds
        onAutoClose()
    }

    Card(
        modifier = Modifier
            .widthIn(min = 350.dp, max = 820.dp)
            .wrapContentHeight()
            .shadow(
                AppDimens.dialogElevation, RoundedCornerShape(
                    topStart = AppDimens.dialogCornerRadius,
                    topEnd = AppDimens.dialogCornerRadius,
                    bottomStart = 0.dp,
                    bottomEnd = 0.dp
                )
            ),
        shape = RoundedCornerShape(
            topStart = AppDimens.dialogCornerRadius,
            topEnd = AppDimens.dialogCornerRadius,
            bottomStart = 0.dp,
            bottomEnd = 0.dp
        ),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.padding24),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    header,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.DarkGray
                    )
                )


                Spacer(modifier = Modifier.height(AppDimens.padding8))

                Text(
                    name,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(AppDimens.padding8))
//                Text(
//                    role, style = MaterialTheme.typography.bodyMedium.copy(
//                        color = Color.Gray
//                    )
//                )
//                Text(
//                    id, style = MaterialTheme.typography.bodySmall.copy(
//                        color = Color.Gray
//                    )
//                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    time,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                )
                Text(
                    rightLabel, style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.Gray
                    )
                )
            }
        }
    }
}


@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL,
    device = Devices.AUTOMOTIVE_1024p, // Landscape device
)
@Composable
fun AutoCloseSuccessCardPreView() {
    SlatexPosTheme {
        AutoCloseSuccessCard(
            background = Color(0xFFFDECEF),
            header = "Have a Nice Day!",
            name = "Adam Smit",
            role = "Order Receiver",
            id = "ID:1234",
            time = "01:00 PM",
            rightLabel = "Check Out",
            onAutoClose = {}
        )
    }
}


