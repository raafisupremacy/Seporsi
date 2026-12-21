package com.seporsi.app.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.ui.components.PrimaryButton
import com.seporsi.app.core.ui.components.SeporsiTextField
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Hijau100
import com.seporsi.app.core.ui.theme.Hijau800
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Merah100
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    initialMessage: String?,
    onInitialMessageShown: () -> Unit,
    onNavigateToRegister: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialMessage) {
        if (!initialMessage.isNullOrBlank()) {
            viewModel.resetForm()
            snackbarHostState.showSnackbar(initialMessage)
            onInitialMessageShown()
        }
    }

    Scaffold(
        containerColor = Krem50,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Hijau100,
                    contentColor = Hijau800,
                    shape = RoundedCornerShape(Dimens.radiusMd),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Krem50)
                .statusBarsPadding()
                .imePadding()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.space4),
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.height(Dimens.space8))

            Text(
                text = "Seporsi",
                style = SeporsiTextStyle.display,
            )
            Spacer(modifier = Modifier.height(Dimens.space1))
            Text(
                text = "Warung Makan Berkah",
                style = SeporsiTextStyle.body.copy(color = InkMuted),
            )

            Spacer(modifier = Modifier.height(Dimens.space6))

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage!!,
                    style = SeporsiTextStyle.label.copy(color = Merah700),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.radiusMd))
                        .background(Merah100)
                        .padding(Dimens.space3),
                )
                Spacer(modifier = Modifier.height(Dimens.space4))
            }

            SeporsiTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email",
                placeholder = "Masukkan email",
                error = state.emailError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )

            Spacer(modifier = Modifier.height(Dimens.space4))

            SeporsiTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Password",
                placeholder = "Masukkan password",
                error = state.passwordError,
                isPassword = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            )

            Spacer(modifier = Modifier.height(Dimens.space6))

            PrimaryButton(
                text = "Masuk",
                onClick = viewModel::submit,
                loading = state.isLoading,
            )

            Spacer(modifier = Modifier.height(Dimens.space6))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Belum punya akun? ",
                    style = SeporsiTextStyle.body.copy(color = InkMuted),
                )
                Text(
                    text = "Daftar",
                    style = SeporsiTextStyle.bodyStrong.copy(color = Sambal700),
                    modifier = Modifier
                        .clickable { onNavigateToRegister() }
                        .padding(vertical = Dimens.space2, horizontal = Dimens.space1),
                )
            }

            Spacer(modifier = Modifier.height(Dimens.space8))
        }
    }
}
