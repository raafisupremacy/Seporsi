package com.seporsi.app.feature.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.network.dto.ChartPointDto
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Sambal600
import com.seporsi.app.core.ui.theme.SeporsiTextStyle

@Composable
fun SalesBarChart(
    points: List<ChartPointDto>,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return

    val maxRevenue = points.maxOf { it.revenue }.coerceAtLeast(1L)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
        ) {
            val guideLines = 4
            for (i in 0 until guideLines) {
                val y = size.height * i / (guideLines - 1).toFloat()
                drawLine(
                    color = Garis,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            val count = points.size
            val slotWidth = size.width / count.toFloat()
            val gap = (slotWidth * 0.24f).coerceAtLeast(2.dp.toPx())
            val barWidth = (slotWidth - gap).coerceAtLeast(2.dp.toPx())
            val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

            points.forEachIndexed { index, point ->
                if (point.revenue <= 0L) return@forEachIndexed
                val fraction = point.revenue.toFloat() / maxRevenue.toFloat()
                val barHeight = (size.height * fraction).coerceAtLeast(4.dp.toPx())
                val left = index * slotWidth + gap / 2f
                val top = size.height - barHeight

                drawRoundRect(
                    color = Sambal600,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner,
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.space2))

        val dense = points.size > 14
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEachIndexed { index, point ->
                // Grafik bulanan: tampilkan tanggal 1, kelipatan 5, dan tanggal terakhir tanpa saling bertumpuk.
                val isLast = index == points.lastIndex
                val isFifthDay = (index + 1) % 5 == 0 && points.lastIndex - index >= 2
                val showLabel = !dense || index == 0 || isFifthDay || isLast
                Text(
                    text = if (showLabel) point.label else "",
                    style = SeporsiTextStyle.caption.copy(color = InkMuted),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .weight(1f)
                        .wrapContentWidth(unbounded = true),
                )
            }
        }
    }
}
