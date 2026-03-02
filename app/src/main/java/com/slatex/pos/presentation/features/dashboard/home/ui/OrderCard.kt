package com.slatex.pos.presentation.features.dashboard.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.slatex.pos.R
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.ORDER_COLLECTION_TIME
import com.slatex.pos.core.utils.DateUtil.TIME_FORMAT
import com.slatex.pos.core.utils.DateUtil.utcToLocalHome
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util.getStatusColors
import com.slatex.pos.core.utils.extensions.returnIconBasedOnOrderType
import com.slatex.pos.core.utils.extensions.returnOrderTypeBasedOnModeAndId
import com.slatex.pos.core.utils.extensions.toPaymentStatusName
import com.slatex.pos.core.utils.extensions.toPriceString
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.domain.order.enums.PaymentStatus
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.presentation.component.CommonIcon
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.features.dashboard.home.OrderAcceptRejectEvent
import com.slatex.pos.presentation.features.dashboard.home.OrderUiModel
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.CheckInButtonColor
import com.slatex.pos.theme.orderCardCompletedStatusColour
import com.slatex.pos.theme.orderCardContactBgColor
import com.slatex.pos.theme.orderCardContactTextColor
import com.slatex.pos.theme.orderCardRefundedStatusColour
import com.slatex.pos.theme.orderCardVoidComplemantryStatusColour

@Composable
fun OrderCard(
    ui: OrderUiModel,
    modifier: Modifier = Modifier,
    onItemClick: (AllOrderData) -> Unit,
    onOrderAcceptRejectEvent: (OrderAcceptRejectEvent) -> Unit
) {

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AppDimens.radius12))
            .background(Color.White)
            .border(
                1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(AppDimens.radius12)
            )
            .clickable {
                onItemClick(ui.raw)
            }
    ) {

        Column {

            // ─────────── TOP ROW ───────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ui.headerBgColor, RoundedCornerShape(AppDimens.radius8))
                    .padding(AppDimens.padding8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CommonIcon(
                    icon = ui.headerIcon,
                    tint = ui.headerContentColor,
                    modifier = Modifier.size(AppDimens.iconSize16)
                )

                Text(
                    text = ui.headerTitle,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = AppDimens.padding8),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ui.headerContentColor
                    )
                )

                Text(
                    text = "#${ui.ticketNo}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = ui.headerContentColor
                    )
                )
            }

            // ───────── DATE + AMOUNT ROW ─────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = AppDimens.padding8,
                        vertical = AppDimens.padding8
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CommonIcon(
                    icon = R.drawable.ic_order_calender,
                    tint = Color.Gray,
                    modifier = Modifier.size(AppDimens.iconSize20)
                )

                Text(
                    text = ui.formattedDate,
                    modifier = Modifier.padding(start = AppDimens.padding8),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.DarkGray
                    )
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = ui.totalAmount,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                )
            }

            // ───────── TABLE ROW ─────────
            ui.tableName.takeIf { !it.isNullOrEmpty() }?.let { table ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = AppDimens.padding8,
                            end = AppDimens.padding8,
                            bottom = AppDimens.padding8
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CommonIcon(
                        icon = R.drawable.ic_order_header_dinein,
                        tint = Color.Gray,
                        modifier = Modifier.size(AppDimens.iconSize20)
                    )

                    Text(
                        text = table,
                        modifier = Modifier.padding(start = AppDimens.padding8),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // ───────── ORDER MODE ─────────
            if (ui.orderModeName.isNotEmpty() && ui.orderModeName != "POS") {
                Text(
                    text = ui.orderModeName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = AppDimens.padding8,
                            end = AppDimens.padding8,
                            bottom = AppDimens.padding8
                        ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // ───────── COLLECTION TIME ─────────
            if (ui.millCollectionDateTime.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = AppDimens.padding8,
                            end = AppDimens.padding8,
                            bottom = AppDimens.padding8
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CommonIcon(
                        icon = R.drawable.ic_order_calender,
                        tint = Color.Gray,
                        modifier = Modifier.size(AppDimens.iconSize20)
                    )

                    Text(
                        text = ui.millCollectionDateTime,
                        modifier = Modifier.padding(start = AppDimens.padding8),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.DarkGray
                        )
                    )
                }
            }

            // ───────── INVOICE + PAYMENT ─────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = AppDimens.padding8,
                        end = AppDimens.padding8,
                        bottom = AppDimens.padding8
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CommonIcon(
                    icon = R.drawable.ic_order_invoice,
                    tint = Color.Gray,
                    modifier = Modifier.size(AppDimens.iconSize20)
                )

                Text(
                    text = ui.invoiceNo,
                    modifier = Modifier.padding(start = AppDimens.padding8),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.weight(1f))

                if (ui.paymentStatusName.isNotEmpty()) {
                    Text(
                        text = ui.paymentStatusName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ui.paymentStatusColor
                        )
                    )
                }
            }

            // ───────── CUSTOMER INFO ─────────
            if (
                !ui.userName.isNullOrEmpty() ||
                !ui.phoneNumber.isNullOrEmpty() ||
                !ui.addressText.isNullOrEmpty()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            orderCardContactBgColor,
                            RoundedCornerShape(AppDimens.radius8)
                        )
                        .padding(AppDimens.padding8),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.padding3)
                ) {

                    ui.userName?.let { name ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CommonIcon(
                                icon = R.drawable.ic_order_person,
                                tint = Color.DarkGray,
                                modifier = Modifier.size(AppDimens.iconSize16)
                            )
                            Text(
                                text = name,
                                modifier = Modifier.padding(start = AppDimens.padding8),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = orderCardContactTextColor
                                )
                            )
                        }
                    }

                    ui.phoneNumber?.let { phone ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CommonIcon(
                                icon = R.drawable.ic_order_phone,
                                tint = Color.DarkGray,
                                modifier = Modifier.size(AppDimens.iconSize16)
                            )
                            Text(
                                text = phone,
                                modifier = Modifier.padding(start = AppDimens.padding8),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = orderCardContactTextColor
                                )
                            )
                        }
                    }

                    ui.addressText?.let { address ->
                        Row(verticalAlignment = Alignment.Top) {
                            CommonIcon(
                                icon = R.drawable.ic_order_location,
                                tint = Color.DarkGray,
                                modifier = Modifier.size(AppDimens.iconSize16)
                            )
                            Text(
                                text = address,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = AppDimens.padding8),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = orderCardContactTextColor
                                )
                            )
                        }
                    }
                }
            }

            // ───────── ACCEPT / REJECT ─────────
            if (ui.showAcceptRejectButtons) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppDimens.padding6),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.padding8)
                ) {

                    CustomButton(
                        text = "REJECT",
                        bgColor = orderCardContactBgColor,
                        textColor = Color.Black,
                        onClick = {
                            onOrderAcceptRejectEvent(
                                OrderAcceptRejectEvent.Reject(ui.raw)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    CustomButton(
                        text = "ACCEPT",
                        bgColor = CheckInButtonColor,
                        onClick = {
                            onOrderAcceptRejectEvent(
                                OrderAcceptRejectEvent.Accept(ui.raw)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

