package com.seporsi.app.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.ui.theme.Abu100
import com.seporsi.app.core.ui.theme.Abu700
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.OnSambal
import com.seporsi.app.core.ui.theme.Sambal600
import com.seporsi.app.core.ui.theme.SeporsiTextStyle

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = { if (!loading) onClick() },
        enabled = enabled && !loading,
        shape = RoundedCornerShape(Dimens.radiusMd),
        colors = ButtonDefaults.buttonColors(
            containerColor = Sambal600,
            contentColor = OnSambal,
            disabledContainerColor = if (loading) Sambal600 else Abu100,
            disabledContentColor = if (loading) OnSambal else Abu700,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.buttonHeight),
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = OnSambal,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text(
                text = text,
                style = SeporsiTextStyle.bodyStrong.copy(
                    color = if (enabled) OnSambal else Abu700,
                ),
            )
        }
    }
}
