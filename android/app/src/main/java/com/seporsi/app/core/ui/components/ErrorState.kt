package com.seporsi.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.GarisTegas
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String = "Pastikan HP dan laptop server tersambung ke Wi-Fi yang sama.",
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.space6, vertical = Dimens.space8),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = InkMuted,
            modifier = Modifier.size(48.dp),
        )
        Spacer(modifier = Modifier.height(Dimens.space4))
        Text(
            text = message,
            style = SeporsiTextStyle.heading,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(Dimens.space2))
        Text(
            text = subtitle,
            style = SeporsiTextStyle.body.copy(color = InkMuted),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(Dimens.space5))
        OutlinedButton(
            onClick = onRetry,
            shape = RoundedCornerShape(Dimens.radiusMd),
            border = BorderStroke(1.dp, GarisTegas),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Surface,
                contentColor = Ink,
            ),
            modifier = Modifier.height(Dimens.touchMin),
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = Ink,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(Dimens.space2))
            Text(
                text = "Coba lagi",
                style = SeporsiTextStyle.bodyStrong,
            )
        }
    }
}
