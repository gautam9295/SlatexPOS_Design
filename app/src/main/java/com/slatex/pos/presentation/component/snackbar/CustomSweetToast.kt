package com.slatex.pos.presentation.component.snackbar

import android.R.id.message
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.slatex.pos.R

class CustomSweetToast(context: Context) : Toast(context) {
    @Composable
    fun MakeToast(
        title: String,
        message: String,
        textAction: String = "",
        onClick: () -> Unit = {},
        duration: Int = LENGTH_LONG,
        type: SweetToastProperty,
        padding: PaddingValues,
        contentAlignment: Alignment
    ) {
        val context = LocalContext.current
        val views = ComposeView(context)

        views.setContent {
            SweetToastUtil.SetViewNew(
                titleTxt = title,
                messageTxt = message,
                resourceIcon = type.getResourceId(),
                resourceIconTwo = R.drawable.ic_close,
                backgroundColor = type.getBackgroundColor(),
                borderColor = type.getBorderColor(),
                textColor = type.getTextColor(),
                iconColor = type.getIconColor(),
                padding = padding,
                onClick = onClick,
                contentAlignment = contentAlignment
            )
//            SweetToastUtil.SetViewNew(
//                messageTxt = "hellow  this is test  hellow  this is test   hellow  this is test  hellow  this is test hellow  this is test hellow  this is test hellow  this is test ",
//                textAction = "ok",
//                resourceIcon = Info().getResourceId(),
//                resourceIconTwo = R.drawable.ic_bg_icon_toast,
//                backgroundColor = Info().getBackgroundColor(),
//                borderColor = Info().getBorderColor(),
//                textColor = Info().getTextColor(),
//                iconColor = Info().getIconColor(),
//                padding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 50.dp),
//                onClick = {},
//                contentAlignment = Alignment.BottomCenter
//            )
        }

        views.setViewTreeSavedStateRegistryOwner(LocalSavedStateRegistryOwner.current)
        views.setViewTreeLifecycleOwner(LocalLifecycleOwner.current)
        views.setViewTreeViewModelStoreOwner(LocalViewModelStoreOwner.current)

        this.duration = duration
        this.view = views
    }
}