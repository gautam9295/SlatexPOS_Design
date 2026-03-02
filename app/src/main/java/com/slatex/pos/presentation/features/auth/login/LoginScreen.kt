package com.slatex.pos.presentation.features.auth.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.slatex.pos.BuildConfig
import com.slatex.pos.R
import com.slatex.pos.flavor.FlavorManager
import com.slatex.pos.presentation.component.button.CustomButton
import com.slatex.pos.presentation.component.textfield.CustomTextField
import com.slatex.pos.presentation.component.LoadingView
import com.slatex.pos.presentation.component.RoundCheckboxWithText
import com.slatex.pos.presentation.component.snackbar.SnackbarVisualsCustom
import com.slatex.pos.presentation.component.snackbar.SweetToastUtil
import com.slatex.pos.theme.AppDimens
import com.slatex.pos.theme.SlatexPosTheme


@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val keyboardController = LocalSoftwareKeyboardController.current
    var passwordVisible by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Handle One-Time Events
    LaunchedEffect(Unit) {
        viewModel.loadSavedCredentials()
        viewModel.events.collect { event ->
            when (event) {
                is LoginEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.snackbarData)
                }

                LoginEvent.NavigatePin -> {
                    onLoginSuccess()
                }
            }
        }

    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            ) { snackbarData ->
                val vis = (snackbarData.visuals as SnackbarVisualsCustom)
                SweetToastUtil.displayToastTypeWise(vis)
            }
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingView(onDismiss = {})
        }

        val screenPadding = LocalConfiguration.current.screenWidthDp.dp * 0.30f
        Box(
            modifier = Modifier
                .imePadding()
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = screenPadding)
        ) {
            // Centered column for main content; spacing uses spacedBy so margins are always respected
            Column(
                modifier = Modifier
                    .align(Alignment.Center) // center the whole column
                    .wrapContentHeight(),    // don't stretch vertically
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(id = FlavorManager.getLoginLogoResId()),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(bottom = AppDimens.padding8)
                        .height(AppDimens.iconSize40)
                )

                CustomTextField(
                    value = state.username,
                    onValueChange = viewModel::onUsernameChange,
                    placeholder = "Enter Username",
                    maxLength = 200,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppDimens.padding16)
                )

                CustomTextField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = "Enter Password",
                    maxLength = 20,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        keyboardController?.hide()
                        viewModel.login(context)
                    }),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val iconRes = if (passwordVisible) {
                            R.drawable.ic_visibility
                        } else {
                            R.drawable.ic_visibility_off
                        }
                        val description = if (passwordVisible) "Hide password" else "Show password"
                        IconButton(modifier = Modifier.size(AppDimens.iconSize20) ,onClick = { passwordVisible = !passwordVisible }) {
                            Icon(painter = painterResource(id = iconRes), description)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(AppDimens.padding6))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    RoundCheckboxWithText(
                        text = "Remember Me",
                        checked = state.rememberMe,
                        onCheckedChange = viewModel::onRememberMeChange
                    )
                }

                CustomButton(
                    text = "Login",
                    onClick = {
                        keyboardController?.hide()
                        viewModel.login(context)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppDimens.padding16)
                )

                Text(
                    text = "Version : ${BuildConfig.VERSION_NAME}",
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = AppDimens.padding16),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Version always at bottom center (respects padding)

        }

    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    SlatexPosTheme {

    }
}