package com.seporsi.app.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.Sambal600
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface

@Composable
fun SeporsiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    prefix: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = SeporsiTextStyle.label,
            )
            Spacer(modifier = Modifier.height(Dimens.space2))
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            minLines = minLines,
            isError = error != null,
            textStyle = SeporsiTextStyle.body,
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(text = placeholder, style = SeporsiTextStyle.body.copy(color = InkMuted)) }
            } else {
                null
            },
            prefix = prefix,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                visualTransformation
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password",
                            tint = InkMuted,
                        )
                    }
                }
            } else {
                trailingIcon
            },
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(Dimens.radiusMd),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Surface,
                unfocusedContainerColor = Surface,
                errorContainerColor = Surface,
                focusedBorderColor = Sambal600,
                unfocusedBorderColor = Garis,
                errorBorderColor = Merah700,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink,
                cursorColor = Sambal600,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.inputHeight),
        )

        if (error != null) {
            Spacer(modifier = Modifier.height(Dimens.space1))
            Text(
                text = error,
                style = SeporsiTextStyle.caption.copy(color = Merah700),
            )
        }
    }
}
