package com.slatex.pos.presentation.component.snackbar


import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import com.slatex.pos.R
import com.slatex.pos.theme.ColorDimBlack
import com.slatex.pos.theme.ColorErrorDark
import com.slatex.pos.theme.ColorErrorDim
import com.slatex.pos.theme.ColorInfoDark
import com.slatex.pos.theme.ColorInfoDim
import com.slatex.pos.theme.ColorSuccessDark
import com.slatex.pos.theme.ColorSuccessDim
import com.slatex.pos.theme.ColorWarningDark
import com.slatex.pos.theme.ColorWarningDim

data class SnackbarVisualsCustom(
    override val message: String,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = true,
    override val duration: SnackbarDuration = if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Indefinite,
    val contentAlignment: Alignment = Alignment.BottomCenter,
    val type: SnackbarType = SnackbarType.ERROR,
    val onClickAction: () -> Unit = {}
) : SnackbarVisuals

enum class SnackbarType {
    ERROR, WARNING, INFO, SUCCESS
}

interface SweetToastProperty {
    fun getResourceId(): Int
    fun getBackgroundColor(): Color
    fun getBorderColor(): Color
    fun getTextColor(): Color
    fun getIconColor() : Color
}

class Error : SweetToastProperty {
    override fun getResourceId(): Int = R.drawable.ic_error_toast
    override fun getBackgroundColor(): Color = ColorErrorDim
    override fun getBorderColor(): Color = ColorErrorDark
    override fun getTextColor(): Color = ColorDimBlack
    override fun getIconColor(): Color = ColorErrorDark
}

class Info : SweetToastProperty {
    override fun getResourceId(): Int = R.drawable.ic_info_toast
    override fun getBackgroundColor(): Color = ColorInfoDim
    override fun getBorderColor(): Color = ColorInfoDark
    override fun getTextColor(): Color = ColorDimBlack
    override fun getIconColor(): Color = ColorInfoDark

}


class Success : SweetToastProperty {
    override fun getResourceId(): Int = R.drawable.ic_success_toast
    override fun getBackgroundColor(): Color = ColorSuccessDim
    override fun getBorderColor(): Color = ColorSuccessDark
    override fun getTextColor(): Color = ColorDimBlack
    override fun getIconColor(): Color = ColorSuccessDark
}


class Warning : SweetToastProperty {
    override fun getResourceId(): Int = R.drawable.ic_warning_toast
    override fun getBackgroundColor(): Color = ColorWarningDim
    override fun getBorderColor(): Color = ColorWarningDark
    override fun getTextColor(): Color = ColorDimBlack
    override fun getIconColor(): Color = ColorWarningDark
}