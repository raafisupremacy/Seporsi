package com.seporsi.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.ui.OrderStatus
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface
import com.seporsi.app.core.util.DateFormat
import com.seporsi.app.core.util.Rupiah

@Composable
fun OrderCard(
    order: OrderDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = OrderStatus.from(order.status)
    val customerLabel = order.customer?.name?.takeIf { it.isNotBlank() } ?: "Tanpa nama"
    val itemsSummary = order.items.joinToString(", ") { "${it.quantity}× ${it.productName}" }
    val timeLabel = DateFormat.time(order.orderDate)

    Card(
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Garis),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(Dimens.space4)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "#${order.id}",
                    style = SeporsiTextStyle.heading,
                )
                StatusChip(status = status)
            }

            Spacer(modifier = Modifier.height(Dimens.space1))

            Text(
                text = "$timeLabel · $customerLabel",
                style = SeporsiTextStyle.caption.copy(color = InkMuted),
            )

            if (itemsSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(Dimens.space2))
                Text(
                    text = itemsSummary,
                    style = SeporsiTextStyle.body,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(Dimens.space3))
            HorizontalDivider(thickness = 1.dp, color = Garis)
            Spacer(modifier = Modifier.height(Dimens.space3))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${order.totalQuantity} porsi",
                    style = SeporsiTextStyle.caption.copy(color = InkMuted),
                )
                Text(
                    text = Rupiah.format(order.total),
                    style = SeporsiTextStyle.bodyStrong,
                )
            }
        }
    }
}
