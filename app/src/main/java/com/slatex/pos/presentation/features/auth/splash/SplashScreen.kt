package com.slatex.pos.presentation.features.auth.splash

import android.Manifest
import android.os.Build
import android.view.animation.OvershootInterpolator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.slatex.pos.flavor.FlavorManager
import com.slatex.pos.navigation.Screen
import com.slatex.pos.presentation.component.dialog.CustomAlertDialog
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.PrimaryLight
import com.slatex.pos.theme.SlatexPosTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SplashScreen(
    viewModel: SplashViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit,
) {
    val overshoot = remember { OvershootInterpolator(4f) }

    val requiredPermissions = remember {
        buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    val permissionsState = rememberMultiplePermissionsState(requiredPermissions)

    val scale = remember { Animatable(0f) }

    // Animation
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 0.7f,
            animationSpec = tween(
                durationMillis = 1600,
                easing = { overshoot.getInterpolation(it) }
            )
        )
    }

    // Request permissions after animation starts
    LaunchedEffect(Unit) {
        delay(500)
        permissionsState.launchMultiplePermissionRequest()
    }

    // Navigate when granted
    LaunchedEffect(permissionsState.allPermissionsGranted) {
        if (permissionsState.allPermissionsGranted) {
            delay(800)
            onNavigate(viewModel.handleNavigationFromSplash())
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = FlavorManager.getSplashLogoResId()),
            contentDescription = "Logo",
            modifier = Modifier
                .size(AppDimens.splashIconSize)
                .scale(scale.value),
            colorFilter = ColorFilter.tint(PrimaryLight)
        )
    }

    if (permissionsState.shouldShowRationale) {
        CustomAlertDialog(
            title = "Permissions Required",
            body = "We need the requested permissions to continue.",
            positiveButtonText = "Okay",
            negativeButtonText = "",
            positiveCallback = {
                permissionsState.launchMultiplePermissionRequest()
            },
            onDismiss = {}
        )
    }
}



@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    SlatexPosTheme {
        SplashScreen {}
    }
}

