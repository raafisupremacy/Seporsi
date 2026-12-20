package com.seporsi.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.ui.theme.Abu100
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Surface

@Composable
fun LoadingSkeleton(
    count: Int = 4,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.space3),
    ) {
        repeat(count) {
            Card(
                shape = RoundedCornerShape(Dimens.radiusLg),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Garis),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(Dimens.space4)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(Dimens.radiusSm))
                                .background(Abu100)
                        )
                        Box(
                            modifier = Modifier
                                .width(88.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Abu100)
                        )
                    }
                    Spacer(modifier = Modifier.height(Dimens.space3))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(Dimens.radiusSm))
                            .background(Abu100)
                    )
                    Spacer(modifier = Modifier.height(Dimens.space2))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(Dimens.radiusSm))
                            .background(Abu100)
                    )
                    Spacer(modifier = Modifier.height(Dimens.space3))
                    HorizontalDivider(thickness = 1.dp, color = Garis)
                    Spacer(modifier = Modifier.height(Dimens.space3))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(Dimens.radiusSm))
                                .background(Abu100)
                        )
                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(Dimens.radiusSm))
                                .background(Abu100)
                        )
                    }
                }
            }
        }
    }
}
