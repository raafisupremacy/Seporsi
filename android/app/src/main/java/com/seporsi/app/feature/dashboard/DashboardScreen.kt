package com.seporsi.app.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.ui.components.EmptyState
import com.seporsi.app.core.ui.components.ErrorState
import com.seporsi.app.core.ui.components.LoadingSkeleton
import com.seporsi.app.core.ui.components.OrderCard
import com.seporsi.app.core.ui.components.PrimaryButton
import com.seporsi.app.core.ui.theme.Biru800
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Hijau800
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Kunyit900
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOrderClick: (Long) -> Unit,
    onNewOrderClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    PullToRefreshBox(
        isRefreshing = false,
        onRefresh = { viewModel.load() },
        modifier = Modifier
            .fillMaxSize()
            .background(Krem50)
            .statusBarsPadding(),
    ) {
        when (val state = uiState) {
            UiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(Dimens.space4),
                ) {
                    Text(text = "Beranda", style = SeporsiTextStyle.title)
                    Spacer(modifier = Modifier.height(Dimens.space4))
                    LoadingSkeleton(count = 3)
                }
            }

            is UiState.Error -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "Beranda",
                        style = SeporsiTextStyle.title,
                        modifier = Modifier.padding(Dimens.space4),
                    )
                    ErrorState(
                        message = state.message,
                        onRetry = viewModel::retry,
                    )
                }
            }

            is UiState.Success -> {
                val data = state.data
                val subtitle = if (!data.isOwner && !data.employeeFirstName.isNullOrBlank()) {
                    "${data.dateLabel} · ${data.employeeFirstName}"
                } else {
                    data.dateLabel
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(Dimens.space4),
                    verticalArrangement = Arrangement.spacedBy(Dimens.space3),
                ) {
                    item {
                        Column {
                            Text(text = "Beranda", style = SeporsiTextStyle.title)
                            Spacer(modifier = Modifier.height(Dimens.space1))
                            Text(
                                text = subtitle,
                                style = SeporsiTextStyle.caption.copy(color = InkMuted),
                            )
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(Dimens.radiusLg),
                            colors = CardDefaults.cardColors(containerColor = Surface),
                            border = BorderStroke(1.dp, Garis),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(Dimens.space4)) {
                                if (data.isOwner && data.salesText != null) {
                                    Text(
                                        text = "Penjualan hari ini",
                                        style = SeporsiTextStyle.label.copy(color = InkMuted),
                                    )
                                    Spacer(modifier = Modifier.height(Dimens.space2))
                                    Text(
                                        text = data.salesText,
                                        style = SeporsiTextStyle.display,
                                    )
                                    Spacer(modifier = Modifier.height(Dimens.space2))
                                    Text(
                                        text = "${data.completedToday} pesanan selesai",
                                        style = SeporsiTextStyle.caption.copy(color = InkMuted),
                                    )
                                } else {
                                    Text(
                                        text = "Pesanan hari ini",
                                        style = SeporsiTextStyle.label.copy(color = InkMuted),
                                    )
                                    Spacer(modifier = Modifier.height(Dimens.space2))
                                    Text(
                                        text = "${data.ordersToday}",
                                        style = SeporsiTextStyle.display,
                                    )
                                    Spacer(modifier = Modifier.height(Dimens.space2))
                                    Text(
                                        text = "${data.completedToday} selesai · ${data.cancelledToday} dibatalkan",
                                        style = SeporsiTextStyle.caption.copy(color = InkMuted),
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
                        ) {
                            StatusCountCard(
                                label = "Menunggu",
                                count = data.pendingCount,
                                countColor = Kunyit900,
                                modifier = Modifier.weight(1f),
                            )
                            StatusCountCard(
                                label = "Diproses",
                                count = data.processingCount,
                                countColor = Biru800,
                                modifier = Modifier.weight(1f),
                            )
                            StatusCountCard(
                                label = "Siap diambil",
                                count = data.readyCount,
                                countColor = Hijau800,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(Dimens.space2))
                        Text(
                            text = if (data.isOwner) "Pesanan aktif" else "Perlu diproses",
                            style = SeporsiTextStyle.heading,
                        )
                    }

                    if (data.activeOrders.isEmpty()) {
                        item {
                            EmptyState(
                                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                title = "Belum ada pesanan aktif",
                                body = "Buat pesanan baru saat pelanggan datang.",
                            )
                        }
                    } else {
                        items(data.activeOrders, key = { it.id }) { order ->
                            OrderCard(
                                order = order,
                                onClick = { onOrderClick(order.id) },
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(Dimens.space2))
                        PrimaryButton(
                            text = "+ Pesanan baru",
                            onClick = onNewOrderClick,
                        )
                        Spacer(modifier = Modifier.height(Dimens.space2))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusCountCard(
    label: String,
    count: Int,
    countColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Garis),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(Dimens.space3)) {
            Text(
                text = label,
                style = SeporsiTextStyle.caption.copy(color = InkMuted),
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(Dimens.space2))
            Text(
                text = "$count",
                style = SeporsiTextStyle.title.copy(color = countColor),
            )
        }
    }
}
