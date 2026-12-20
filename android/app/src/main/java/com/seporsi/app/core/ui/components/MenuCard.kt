package com.seporsi.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.seporsi.app.core.network.dto.ProductDto
import com.seporsi.app.core.ui.theme.Abu100
import com.seporsi.app.core.ui.theme.Abu700
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.OnSambal
import com.seporsi.app.core.ui.theme.Sambal600
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface
import com.seporsi.app.core.util.Rupiah

@Composable
fun MenuCard(
    product: ProductDto,
    canClick: Boolean,
    onClick: () -> Unit,
    onToggleAvailability: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val available = product.isAvailable

    Card(
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Garis),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .then(if (canClick) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(Dimens.menuPhoto)
                    .clip(RoundedCornerShape(Dimens.radiusMd))
                    .background(Abu100)
                    .alpha(if (available) 1f else 0.45f),
                contentAlignment = Alignment.Center,
            ) {
                if (!product.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.RestaurantMenu,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(Dimens.space3))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = SeporsiTextStyle.bodyStrong.copy(
                        color = if (available) Ink else InkMuted,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(Dimens.space1))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
                ) {
                    Text(
                        text = Rupiah.format(product.price),
                        style = SeporsiTextStyle.body.copy(color = InkMuted),
                    )
                    if (!available) {
                        Text(
                            text = "Habis",
                            style = SeporsiTextStyle.caption.copy(color = Merah700),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(Dimens.space2))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(
                    checked = available,
                    onCheckedChange = { onToggleAvailability() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnSambal,
                        checkedTrackColor = Sambal600,
                        uncheckedThumbColor = Abu700,
                        uncheckedTrackColor = Abu100,
                        uncheckedBorderColor = Garis,
                    ),
                )
                Text(
                    text = if (available) "Tersedia" else "Habis",
                    style = SeporsiTextStyle.caption.copy(color = InkMuted),
                )
            }
        }
    }
}
