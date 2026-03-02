package com.slatex.pos.presentation.component.dialog

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.button.CustomOutlinedButton
import com.slatex.pos.theme.AppBgWhite
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.SlatexPosTheme

@Composable
fun CustomAlertDialog(
    title: String,
    body: String,
    positiveButtonText: String = "Yes",
    negativeButtonText: String = "No",
    positiveCallback: (() -> Unit)? = null,
    negativeCallback: (() -> Unit)? = null,
    isCancelable: Boolean = false,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = {
            if (isCancelable) {
                negativeCallback?.invoke()
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = isCancelable,
            dismissOnClickOutside = isCancelable
        )
    ) {

        Surface(
            shape = RoundedCornerShape(AppDimens.radius6),
            tonalElevation = AppDimens.dialogElevation,
            color = AppBgWhite,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 560.dp)
                .padding(AppDimens.dialogPadding)
        ) {

            Column(
                modifier = Modifier
                    .padding(AppDimens.padding24)
                    .fillMaxWidth()
            ) {

                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = title,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(AppDimens.padding16))

                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(AppDimens.padding20))

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if(negativeButtonText.isNotEmpty()){
                        CustomOutlinedButton(
                            modifier = Modifier.weight(1f),
                            text = negativeButtonText,
                            onClick = {
                                negativeCallback?.invoke()
                                onDismiss()
                            }
                        )
                        Spacer(modifier = Modifier.width(AppDimens.padding16))
                    }
                    if(positiveButtonText.isNotEmpty()){
                        CustomButton(
                            modifier = Modifier.weight(1f),
                            text = positiveButtonText,
                            onClick = {
                                positiveCallback?.invoke()
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }

    }
}


@Preview(
    showBackground = true,
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL,
    device = Devices.AUTOMOTIVE_1024p, // Landscape device
)
@Composable
fun CustomAlertDialogPreview() {
    SlatexPosTheme {
        CustomAlertDialog(
            title = "Logout",
            body = "Are you sure want to logout?",
            positiveButtonText = "Yes",
            negativeButtonText = "No",
            onDismiss = { }
        )

    }
}