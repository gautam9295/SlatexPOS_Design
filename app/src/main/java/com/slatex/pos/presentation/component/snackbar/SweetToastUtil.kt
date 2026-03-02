package com.slatex.pos.presentation.component.snackbar

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.slatex.pos.R
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.SecondaryLight
import com.slatex.pos.theme.SlatexPosTheme

object SweetToastUtil {

    @Composable
    fun displayToastTypeWise(vis: SnackbarVisualsCustom) {
        when (vis.type) {
            SnackbarType.ERROR -> {
                SweetToastUtil.SweetError(
                    message = vis.message,
                    contentAlignment = vis.contentAlignment
                )
            }

            SnackbarType.WARNING -> {
                SweetToastUtil.SweetWarning(
                    message = vis.message,
                    contentAlignment = vis.contentAlignment
                )
            }

            SnackbarType.INFO -> {
                SweetToastUtil.SweetInfo(
                    message = vis.message,
                    contentAlignment = vis.contentAlignment
                )
            }

            SnackbarType.SUCCESS -> {
                SweetToastUtil.SweetSuccess(
                    message = vis.message,
                    contentAlignment = vis.contentAlignment
                )
            }
        }
    }

    @Composable
    fun SweetSuccess(
        title : String = "Success",
        message: String = "",
        textAction: String = "",
        onClick: () -> Unit = {},
        duration: Int = Toast.LENGTH_LONG,
        padding: PaddingValues = PaddingValues(16.dp),
        contentAlignment: Alignment = Alignment.BottomCenter
    ) {
        val sweetSuccessToast = CustomSweetToast(LocalContext.current)
        sweetSuccessToast.MakeToast(
            title = title,
            message = message,
            textAction = textAction,
            onClick = {
                sweetSuccessToast.cancel()
                onClick()
            },
            duration = duration,
            type = Success(),
            padding = padding,
            contentAlignment = contentAlignment
        )
        sweetSuccessToast.show()
    }

    @Composable
    fun SweetError(
        title : String = "Error",
        message: String,
        textAction: String = "",
        onClick: () -> Unit = {},
        duration: Int = Toast.LENGTH_LONG,
        padding: PaddingValues = PaddingValues(16.dp),
        contentAlignment: Alignment = Alignment.BottomCenter,
    ) {

        val sweetErrorToast = CustomSweetToast(LocalContext.current)
        sweetErrorToast.MakeToast(
            title = title,
            message = message,
            textAction = textAction,
            onClick = {
                sweetErrorToast.cancel()
                onClick()
            },
            duration = duration,
            type = Error(),
            padding = padding,
            contentAlignment = contentAlignment
        )
        sweetErrorToast.show()
    }

    @Composable
    fun SweetInfo(
        title : String = "Info",
        message: String,
        textAction: String = "",
        onClick: () -> Unit = {},
        duration: Int = Toast.LENGTH_LONG,
        padding: PaddingValues = PaddingValues(16.dp),
        contentAlignment: Alignment = Alignment.BottomCenter
    ) {
        val sweetInfoToast = CustomSweetToast(LocalContext.current)
        sweetInfoToast.MakeToast(
            title = title,
            message = message,
            textAction = textAction,
            onClick = {
                sweetInfoToast.cancel()
                onClick()
            },
            duration = duration,
            type = Info(),
            padding = padding,
            contentAlignment = contentAlignment
        )
        sweetInfoToast.show()
    }

    @Composable
    fun SweetWarning(
        title : String = "Warning",
        message: String,
        textAction: String = "",
        onClick: () -> Unit = {},
        duration: Int = Toast.LENGTH_LONG,
        padding: PaddingValues = PaddingValues(16.dp),
        contentAlignment: Alignment = Alignment.BottomCenter
    ) {
        val sweetWarningToast = CustomSweetToast(LocalContext.current)
        sweetWarningToast.MakeToast(
            title = title,
            message = message,
            onClick = {
                sweetWarningToast.cancel()
                onClick()
            },
            textAction = textAction,
            duration = duration,
            type = Warning(),
            padding = padding,
            contentAlignment = contentAlignment
        )
        sweetWarningToast.show()
    }

    @Composable
    fun SetView(
        messageTxt: String,
        textAction: String = "",
        resourceIcon: Int,
        backgroundColor: Color,
        borderColor: Color,
        textColor: Color,
        iconColor: Color,
        padding: PaddingValues,
        contentAlignment: Alignment,
        onClick: () -> Unit = {}

    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = contentAlignment
        ) {

            Surface(
                modifier = Modifier
                    .wrapContentSize(),
                color = Color.Transparent
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Ltr,
                    LocalDensity provides Density(
                        LocalDensity.current.density,
                        1f // - we set here default font scale instead of system one
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 60.dp)
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .background(
                                color = backgroundColor,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .background(
                                    color = backgroundColor,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        )
                        {
                            Image(
                                modifier = Modifier
                                    .size(24.dp),
                                painter = painterResource(id = resourceIcon),
                                contentDescription = "",
                                colorFilter = ColorFilter.tint(iconColor)
                            )
                            Text(
                                text = " $messageTxt",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textAlign = TextAlign.Justify,
                                    color = textColor
                                ),
                                modifier = Modifier.padding(5.dp)
                            )

                        }
                        if (textAction.isNotBlank())
                            TextButton(modifier = Modifier.height(40.dp), onClick = onClick) {
                                Text(textAction)
                            }

                    }

                }

            }
        }
    }

    @Composable
    fun SetViewNew(
        titleTxt: String,
        messageTxt: String,
        resourceIcon: Int,
        resourceIconTwo: Int,
        backgroundColor: Color,
        borderColor: Color,
        textColor: Color,
        iconColor: Color,
        padding: PaddingValues,
        contentAlignment: Alignment,
        onClick: () -> Unit = {}

    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = contentAlignment
        ) {
            Surface(
                modifier = Modifier
                    .wrapContentSize(),
                color = Color.Transparent
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Ltr,
                    LocalDensity provides Density(
                        LocalDensity.current.density,
                        1f // - we set here default font scale instead of system one
                    )
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = contentAlignment
                    ) {

                        Row(
                            modifier = Modifier
                                .widthIn(max = 568.dp)
                                .fillMaxWidth()
                                .background(
                                    color = backgroundColor,      // use your provided bg color
                                    shape = RoundedCornerShape(AppDimens.radius12)
                                )
                                .border(
                                    width = 1.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(AppDimens.radius12)
                                )
                                .padding(AppDimens.padding16)
                        ) {

                            // LEFT RED ICON CONTAINER (as shown in screenshot)
                            Box(
                                modifier = Modifier
                                    .size(25.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = resourceIcon),
                                    contentDescription = null,
                                )
                            }

                            // TEXT BLOCK
                            Column(
                                modifier = Modifier
                                    .padding(horizontal = AppDimens.padding16)
                                    .weight(1f)

                            ) {
                                Text(
                                    text = titleTxt,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                )
                                Text(
                                    text = messageTxt,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = textColor
                                    )
                                )
                            }

                            // CLOSE ICON ON RIGHT (resourceIconTwo)
//                            Icon(
//                                painter = painterResource(id = resourceIconTwo),
//                                contentDescription = null,
//                                tint = SecondaryLight,
//                                modifier = Modifier
//                                    .size(15.dp)
//                                    .padding(2.dp)
//                                    .clickable { onClick() }
//                            )
                        }
                    }

                }

            }
        }
    }
}

@Preview(
    showBackground = true, showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL,
    device = Devices.AUTOMOTIVE_1024p, // Landscape device
)
@Composable
fun LoginScreenPreview() {
    SlatexPosTheme {
        SweetToastUtil.SetViewNew(
            titleTxt = "Well Done!",
            messageTxt = "you have failed",
            resourceIcon = Info().getResourceId(),
            resourceIconTwo = R.drawable.ic_close,
            backgroundColor = Info().getBackgroundColor(),
            borderColor =Info().getBorderColor(),
            textColor = Info().getTextColor(),
            iconColor = Info().getIconColor(),
            padding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 50.dp),
            onClick = {},
            contentAlignment = Alignment.BottomCenter
        )
    }
}

