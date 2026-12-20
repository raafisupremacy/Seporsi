package com.seporsi.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.GarisTegas
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val contentColor = if (destructive) Merah700 else Ink
    val borderColor = if (destructive) Merah700 else GarisTegas

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(Dimens.radiusMd),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Surface,
            contentColor = contentColor,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.buttonHeight),
    ) {
        Text(
            text = text,
            style = SeporsiTextStyle.bodyStrong.copy(color = contentColor),
        )
    }
}
