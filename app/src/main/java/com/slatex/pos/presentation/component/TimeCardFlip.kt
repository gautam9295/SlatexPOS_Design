package com.slatex.pos.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import com.slatex.pos.flavor.FlavorManager
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.theme.AppDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeCardFlip(
    isFlipped: Boolean,
    modifier: Modifier = Modifier,
    onOpenTimeCard: (Boolean) -> Unit
) {

    // Flip animation
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(1000), // 600
        label = ""
    )

    if (rotation <= 90f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppDimens.padding24),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = FlavorManager.getChangePinTimeCardImage()),
                contentDescription = null,
                modifier = Modifier.size(AppDimens.timeCardIconSize150)
            )

            Spacer(modifier = Modifier.height(AppDimens.padding24))

            CustomButton(
                text = "Time Card",
                onClick = {
                    onOpenTimeCard(true)

                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal =AppDimens.timeCardIconSize150)
            )
        }
    }
    else{
        Card(
            modifier = modifier
                .fillMaxSize()
                .padding(vertical = AppDimens.timeCardIconSize150, horizontal = AppDimens.padding100)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12 * density
                },
            shape = RoundedCornerShape(AppDimens.padding50),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(AppDimens.elevation4)
        ) {

            val contentRotation = if (rotation > 90f) 180f else 0f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = contentRotation },
                contentAlignment = Alignment.Center
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(AppDimens.padding24),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Scan Fingerprint",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(AppDimens.padding8))

                    Text(
                        text = "Scan your fingerprint to continue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(AppDimens.loginIconSize))

                    Image(
                        painter = painterResource(id = FlavorManager.getFingerPrintImage()),
                        contentDescription = null,
                        modifier = Modifier.size(AppDimens.timeCardIconSize150)
                    )
                }
            }
        }
    }


}
