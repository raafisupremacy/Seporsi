package com.seporsi.app.feature.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.ui.OrderStatus
import com.seporsi.app.core.ui.components.EmptyState
import com.seporsi.app.core.ui.components.ErrorState
import com.seporsi.app.core.ui.components.LoadingSkeleton
import com.seporsi.app.core.ui.components.OrderCard
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Sambal100
import com.seporsi.app.core.ui.theme.Sambal600
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface as SurfaceColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListScreen(
    viewModel: OrderListViewModel,
    onOrderClick: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Krem50)
            .statusBarsPadding(),
    ) {
        Text(
            text = "Pesanan",
            style = SeporsiTextStyle.title,
            modifier = Modifier.padding(
                start = Dimens.space4,
                end = Dimens.space4,
                top = Dimens.space4,
                bottom = Dimens.space3,
            ),
        )

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            singleLine = true,
            textStyle = SeporsiTextStyle.body,
            placeholder = {
                Text(
                    text = "Cari nama pelanggan atau nomor",
                    style = SeporsiTextStyle.body.copy(color = InkMuted),
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari",
                    tint = InkMuted,
                )
            },
            trailingIcon = if (state.query.isNotEmpty()) {
                {
                    IconButton(onClick = viewModel::clearSearch) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus pencarian",
                            tint = InkMuted,
                        )
                    }
                }
            } else {
                null
            },
            shape = RoundedCornerShape(Dimens.radiusMd),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceColor,
                unfocusedContainerColor = SurfaceColor,
                focusedBorderColor = Sambal600,
                unfocusedBorderColor = Garis,
                focusedTextColor = Ink,
                unfocusedTextColor = Ink,
                cursorColor = Sambal600,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.space4)
                .heightIn(min = Dimens.inputHeight),
        )

        Spacer(modifier = Modifier.height(Dimens.space3))

        val filterOptions: List<OrderStatus?> = listOf(null) + OrderStatus.entries
        LazyRow(
            contentPadding = PaddingValues(horizontal = Dimens.space4),
            horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
        ) {
            items(filterOptions) { status ->
                val selected = state.selectedStatus == status
                FilterChipPill(
                    label = status?.label ?: "Semua",
                    selected = selected,
                    onClick = { viewModel.selectStatus(status) },
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.space3))

        PullToRefreshBox(
            isRefreshing = false,
            onRefresh = { viewModel.load() },
            modifier = Modifier.fillMaxSize(),
        ) {
            when (val content = state.content) {
                UiState.Loading -> {
                    LoadingSkeleton(
                        count = 4,
                        modifier = Modifier.padding(horizontal = Dimens.space4),
                    )
                }

                is UiState.Error -> {
                    ErrorState(
                        message = content.message,
                        onRetry = viewModel::load,
                    )
                }

                is UiState.Success -> {
                    if (content.data.isEmpty()) {
                        if (state.query.isNotBlank()) {
                            EmptyState(
                                icon = Icons.Rounded.SearchOff,
                                title = state.emptyTitle,
                                body = "Coba cari dengan nama lain atau nomor pesanan.",
                                actionLabel = "Hapus pencarian",
                                onAction = viewModel::clearSearch,
                            )
                        } else {
                            EmptyState(
                                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                                title = state.emptyTitle,
                                body = "Pesanan yang masuk hari ini akan muncul di sini.",
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = Dimens.space4,
                                end = Dimens.space4,
                                bottom = Dimens.space4,
                            ),
                            verticalArrangement = Arrangement.spacedBy(Dimens.space3),
                        ) {
                            items(content.data, key = { it.id }) { order ->
                                OrderCard(
                                    order = order,
                                    onClick = { onOrderClick(order.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) Sambal100 else SurfaceColor,
        border = if (selected) null else BorderStroke(1.dp, Garis),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = SeporsiTextStyle.label.copy(
                color = if (selected) Sambal700 else Ink,
            ),
            modifier = Modifier.padding(
                horizontal = Dimens.space4,
                vertical = Dimens.space2,
            ),
        )
    }
}
