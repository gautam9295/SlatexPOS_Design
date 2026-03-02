package com.slatex.pos.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object AppDimens {

    @Composable
    private fun scaled(dp: Dp): Dp {
        val scale = LocalScaleFactor.current
        return (dp.value * scale).dp
    }

    // Margins / Padding
    val padding3: Dp @Composable get() = scaled(3.dp)
    val padding6: Dp @Composable get() = scaled(6.dp)
    val padding7: Dp @Composable get() = scaled(7.dp)
    val padding8: Dp @Composable get() = scaled(8.dp)
    val padding10: Dp @Composable get() = scaled(10.dp)
    val padding12: Dp @Composable get() = scaled(12.dp)
    val padding14: Dp @Composable get() = scaled(14.dp)
    val padding16: Dp @Composable get() = scaled(16.dp)
    val padding20: Dp @Composable get() = scaled(20.dp)
    val padding24: Dp @Composable get() = scaled(24.dp)
    val padding40: Dp @Composable get() = scaled(40.dp)
    val padding50: Dp @Composable get() = scaled(50.dp)

    // Corner radius
    val radius6: Dp @Composable get() = scaled(6.dp)
    val radius8: Dp @Composable get() = scaled(8.dp)
    val radius12: Dp @Composable get() = scaled(12.dp)


    // Elevation
    val elevation2: Dp @Composable get() = scaled(2.dp)
    val elevation4: Dp @Composable get() = scaled(4.dp)
    val elevation8: Dp @Composable get() = scaled(8.dp)

    //Divider Thickness
    val dividerThickness : Dp @Composable get() = scaled(1.dp)



    //region Dialog
    val dialogCornerRadius: Dp @Composable get() = scaled(24.dp)
    val dialogElevation: Dp @Composable get() = scaled(6.dp)
    val dialogPadding: Dp @Composable get() = scaled(16.dp)
    //endregion

    // Icon Size
    val iconSize16: Dp @Composable get() = scaled(16.dp)
    val iconSize20: Dp @Composable get() = scaled(20.dp)
    val iconSize24: Dp @Composable get() = scaled(24.dp)
    val iconSize30: Dp @Composable get() = scaled(30.dp)
    val iconSize40: Dp @Composable get() = scaled(40.dp)
    val iconSize60: Dp @Composable get() = scaled(60.dp)
    val imageSize100: Dp @Composable get() = scaled(100.dp)

    // Sidebar
    val drawerCollapsedWidth: Dp @Composable get() = scaled(85.dp)
    val drawerExpandedWidth: Dp @Composable get() = scaled(270.dp)
    val drawerRoundedCorner: Dp @Composable get() = scaled(16.dp)
    val drawerRowIconSize: Dp @Composable get() = scaled(50.dp)
    val drawerHeight52: Dp @Composable get() = scaled(52.dp)


    //region screen
    val splashIconSize: Dp @Composable get() = scaled(280.dp)
    val loginIconSize: Dp @Composable get() = scaled(40.dp)


    val timeCardIconSize150: Dp @Composable get() = scaled(150.dp)
    val padding100: Dp @Composable get() = scaled(100.dp)
    val padding150: Dp @Composable get() = scaled(150.dp)
    val pinBoxSize20: Dp @Composable get() = scaled(20.dp)
    val pinKeypadIconSize64: Dp @Composable get() = scaled(64.dp)

    val commonChipCardWidth200: Dp @Composable get() = scaled(200.dp)
    val commonChipCardWidth250: Dp @Composable get() = scaled(250.dp)
    val commonChipCardHeight100: Dp @Composable get() = scaled(100.dp)

    val headerSize64: Dp @Composable get() = scaled(64.dp)

    val homeScreenTabViewSize: Dp @Composable get() = scaled(74.dp)

    val denominationCardHeight: Dp @Composable get() = scaled(120.dp)

    //end region

    //region
}
