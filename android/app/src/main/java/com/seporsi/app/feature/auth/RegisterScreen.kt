package com.seporsi.app.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.ui.components.PrimaryButton
import com.seporsi.app.core.ui.components.SeporsiTextField
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Merah100
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onBack: () -> Unit,
    onRegistered: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.registeredMessage) {
        val msg = state.registeredMessage
        if (msg != null) {
            viewModel.onNavigatedToLogin()
            onRegistered(msg)
        }
    }

    Scaffold(
        containerColor = Krem50,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = Dimens.space2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(Dimens.touchMin),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Ink,
                        )
                    }
                    Spacer(modifier = Modifier.width(Dimens.space1))
                    Text(
                        text = "Daftar akun",
                        style = SeporsiTextStyle.title,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Garis)
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Krem50)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(Dimens.space4),
            ) {
                PrimaryButton(
                    text = "Daftar",
                    onClick = viewModel::submit,
                    loading = state.isLoading,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.space4, vertical = Dimens.space4),
        ) {
            Text(
                text = "Akun baru otomatis terdaftar sebagai karyawan.",
                style = SeporsiTextStyle.label.copy(color = InkMuted),
            )

            Spacer(modifier = Modifier.height(Dimens.space5))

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
                value = state.name,
                onValueChange = viewModel::onNameChange,
                label = "Nama",
                placeholder = "Masukkan nama lengkap",
                error = state.nameError,
            )

            Spacer(modifier = Modifier.height(Dimens.space4))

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

            Spacer(modifier = Modifier.height(Dimens.space4))

            SeporsiTextField(
                value = state.confirmation,
                onValueChange = viewModel::onConfirmationChange,
                label = "Ulangi password",
                placeholder = "Ulangi password",
                error = state.confirmationError,
                isPassword = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            )

            Spacer(modifier = Modifier.height(Dimens.space6))
        }
    }
}
