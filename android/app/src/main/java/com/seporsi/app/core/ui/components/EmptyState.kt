package com.seporsi.app.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.space6, vertical = Dimens.space8),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = InkMuted,
            modifier = Modifier.size(48.dp),
        )
        Spacer(modifier = Modifier.height(Dimens.space4))
        Text(
            text = title,
            style = SeporsiTextStyle.heading,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(Dimens.space2))
        Text(
            text = body,
            style = SeporsiTextStyle.body.copy(color = InkMuted),
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(Dimens.space5))
            Text(
                text = actionLabel,
                style = SeporsiTextStyle.bodyStrong.copy(color = Sambal700),
                modifier = Modifier
                    .clickable(onClick = onAction)
                    .padding(horizontal = Dimens.space4, vertical = Dimens.space2),
            )
        }
    }
}
