package com.seporsi.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.seporsi.app.core.ui.OrderStatus
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.SeporsiTextStyle

@Composable
fun StatusChip(
    status: OrderStatus,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(status.containerColor)
            .padding(horizontal = Dimens.space3, vertical = Dimens.space1),
    ) {
        Text(
            text = status.label,
            style = SeporsiTextStyle.label.copy(color = status.contentColor),
        )
    }
}
