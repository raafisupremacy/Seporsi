package com.seporsi.app.feature.report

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.ui.components.ErrorState
import com.seporsi.app.core.ui.components.LoadingSkeleton
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Kunyit500
import com.seporsi.app.core.ui.theme.Sambal100
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface as SurfaceColor

@Composable
fun ReportScreen(
    viewModel: ReportViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    Scaffold(
        containerColor = Krem50,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceColor)
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = Dimens.space2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(Dimens.touchMin),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Ink,
                        )
                    }
                    Spacer(modifier = Modifier.width(Dimens.space1))
                    Text(
                        text = "Laporan",
                        style = SeporsiTextStyle.title,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Garis)
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(Dimens.space4),
            verticalArrangement = Arrangement.spacedBy(Dimens.space4),
        ) {
            PeriodSelector(
                selected = state.selectedPeriod,
                onSelect = viewModel::selectPeriod,
            )

            when (val content = state.content) {
                UiState.Loading -> LoadingSkeleton(count = 3)

                is UiState.Error -> ErrorState(
                    message = content.message,
                    onRetry = viewModel::load,
                )

                is UiState.Success -> {
                    val data = content.data

                    Text(
                        text = data.dateRangeText,
                        style = SeporsiTextStyle.caption.copy(color = InkMuted),
                    )

                    Card(
                        shape = RoundedCornerShape(Dimens.radiusLg),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = BorderStroke(1.dp, Garis),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(Dimens.space4)) {
                            Text(
                                text = "Total pendapatan",
                                style = SeporsiTextStyle.label.copy(color = InkMuted),
                            )
                            Spacer(modifier = Modifier.height(Dimens.space2))
                            Text(
                                text = data.totalRevenueText,
                                style = SeporsiTextStyle.display,
                            )
                            Spacer(modifier = Modifier.height(Dimens.space2))
                            Text(
                                text = "${data.ordersCompleted} pesanan selesai · ${data.ordersCancelled} dibatalkan",
                                style = SeporsiTextStyle.caption.copy(color = InkMuted),
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(Dimens.radiusLg),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = BorderStroke(1.dp, Garis),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(Dimens.space4)) {
                            Text(
                                text = data.period.chartTitle,
                                style = SeporsiTextStyle.heading,
                            )
                            Spacer(modifier = Modifier.height(Dimens.space4))
                            if (data.emptyMessage != null) {
                                Text(
                                    text = data.emptyMessage,
                                    style = SeporsiTextStyle.body.copy(color = InkMuted),
                                )
                            } else {
                                SalesBarChart(points = data.chart)
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(Dimens.radiusLg),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = BorderStroke(1.dp, Garis),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(Dimens.space4)) {
                            Text(
                                text = "Menu terlaris",
                                style = SeporsiTextStyle.heading,
                            )
                            Spacer(modifier = Modifier.height(Dimens.space3))

                            if (data.topProducts.isEmpty()) {
                                Text(
                                    text = data.emptyMessage ?: "Belum ada penjualan pada periode ini",
                                    style = SeporsiTextStyle.body.copy(color = InkMuted),
                                )
                            } else {
                                data.topProducts.forEachIndexed { idx, row ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = Dimens.space2),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${row.rank}",
                                            style = SeporsiTextStyle.bodyStrong.copy(color = InkMuted),
                                            modifier = Modifier.width(20.dp),
                                        )
                                        if (row.highlight) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = "Terlaris",
                                                tint = Kunyit500,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(modifier = Modifier.width(Dimens.space1))
                                        }
                                        Text(
                                            text = row.name,
                                            style = SeporsiTextStyle.bodyStrong,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(modifier = Modifier.width(Dimens.space2))
                                        Text(
                                            text = row.quantityText,
                                            style = SeporsiTextStyle.caption.copy(color = InkMuted),
                                        )
                                        Spacer(modifier = Modifier.width(Dimens.space3))
                                        Text(
                                            text = row.revenueText,
                                            style = SeporsiTextStyle.bodyStrong,
                                        )
                                    }
                                    if (idx < data.topProducts.lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = Garis)
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(Dimens.radiusLg),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = BorderStroke(1.dp, Garis),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(Dimens.space4)) {
                            Text(
                                text = "Per metode bayar",
                                style = SeporsiTextStyle.heading,
                            )
                            Spacer(modifier = Modifier.height(Dimens.space3))
                            data.paymentRows.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Dimens.space2),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(text = row.label, style = SeporsiTextStyle.bodyStrong)
                                    Text(text = row.amountText, style = SeporsiTextStyle.bodyStrong)
                                }
                                if (idx < data.paymentRows.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = Garis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodSelector(
    selected: ReportPeriod,
    onSelect: (ReportPeriod) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(Dimens.radiusMd),
        color = SurfaceColor,
        border = BorderStroke(1.dp, Garis),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.space1),
        ) {
            ReportPeriod.entries.forEach { period ->
                val active = period == selected
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(Dimens.radiusSm))
                        .background(if (active) Sambal100 else SurfaceColor)
                        .clickable { onSelect(period) }
                        .padding(vertical = Dimens.space2),
                ) {
                    Text(
                        text = period.label,
                        style = SeporsiTextStyle.label.copy(
                            color = if (active) Sambal700 else Ink,
                        ),
                    )
                }
            }
        }
    }
}
