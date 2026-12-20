package com.seporsi.app.feature.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.ui.components.EmptyState
import com.seporsi.app.core.ui.components.ErrorState
import com.seporsi.app.core.ui.components.LoadingSkeleton
import com.seporsi.app.core.ui.components.MenuCard
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Hijau100
import com.seporsi.app.core.ui.theme.Hijau800
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Merah100
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.OnSambal
import com.seporsi.app.core.ui.theme.Sambal600
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface
import com.seporsi.app.feature.orders.FilterChipPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuListScreen(
    viewModel: MenuListViewModel,
    categoryViewModel: CategoryViewModel,
    onAddMenu: () -> Unit,
    onEditMenu: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCategorySheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = Krem50,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (state.isSnackbarError) Merah100 else Hijau100,
                    contentColor = if (state.isSnackbarError) Merah700 else Hijau800,
                    shape = RoundedCornerShape(Dimens.radiusMd),
                )
            }
        },
        floatingActionButton = {
            if (state.canManage) {
                ExtendedFloatingActionButton(
                    onClick = onAddMenu,
                    containerColor = Sambal600,
                    contentColor = OnSambal,
                    shape = RoundedCornerShape(Dimens.radiusMd),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = "Tambah menu",
                            style = SeporsiTextStyle.bodyStrong.copy(color = OnSambal),
                        )
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Krem50)
                .statusBarsPadding()
                .padding(innerPadding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = Dimens.space4,
                        end = Dimens.space4,
                        top = Dimens.space4,
                        bottom = Dimens.space3,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Menu", style = SeporsiTextStyle.title)
                if (state.canManage) {
                    Text(
                        text = "Kategori",
                        style = SeporsiTextStyle.bodyStrong.copy(color = Sambal700),
                        modifier = Modifier
                            .clickable { showCategorySheet = true }
                            .padding(horizontal = Dimens.space2, vertical = Dimens.space1),
                    )
                }
            }

            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                singleLine = true,
                textStyle = SeporsiTextStyle.body,
                placeholder = {
                    Text(
                        text = "Cari menu",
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
                    focusedContainerColor = Surface,
                    unfocusedContainerColor = Surface,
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

            LazyRow(
                contentPadding = PaddingValues(horizontal = Dimens.space4),
                horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
            ) {
                item {
                    FilterChipPill(
                        label = "Semua",
                        selected = state.selectedCategoryId == null,
                        onClick = { viewModel.selectCategory(null) },
                    )
                }
                items(state.categories, key = { it.id }) { category ->
                    FilterChipPill(
                        label = category.name,
                        selected = state.selectedCategoryId == category.id,
                        onClick = { viewModel.selectCategory(category.id) },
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
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (state.query.isNotBlank()) {
                                    EmptyState(
                                        icon = Icons.Rounded.SearchOff,
                                        title = "Tidak ada menu untuk \"${state.query.trim()}\"",
                                        body = "Coba cari dengan kata kunci lain.",
                                        actionLabel = "Hapus pencarian",
                                        onAction = viewModel::clearSearch,
                                    )
                                } else {
                                    EmptyState(
                                        icon = Icons.Rounded.RestaurantMenu,
                                        title = "Belum ada menu",
                                        body = "Menu yang ditambahkan akan tampil di sini.",
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = Dimens.space4,
                                    end = Dimens.space4,
                                    bottom = 88.dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(Dimens.space3),
                            ) {
                                items(content.data, key = { it.id }) { product ->
                                    MenuCard(
                                        product = product,
                                        canClick = state.canManage,
                                        onClick = { onEditMenu(product.id) },
                                        onToggleAvailability = {
                                            viewModel.toggleAvailability(product)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCategorySheet) {
        CategorySheet(
            viewModel = categoryViewModel,
            onDismiss = {
                showCategorySheet = false
                viewModel.refreshCategoriesAndMenu()
            },
        )
    }
}
