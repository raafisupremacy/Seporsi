package com.seporsi.app.feature.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.seporsi.app.core.network.dto.ProductDto
import com.seporsi.app.core.ui.components.ErrorState
import com.seporsi.app.core.ui.components.LoadingSkeleton
import com.seporsi.app.core.ui.components.PrimaryButton
import com.seporsi.app.core.ui.components.QuantityStepper
import com.seporsi.app.core.ui.components.SeporsiTextField
import com.seporsi.app.core.ui.theme.Abu100
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.GarisTegas
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Merah100
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.Sambal100
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface as SurfaceColor
import com.seporsi.app.core.util.Rupiah

@Composable
fun OrderFormScreen(
    viewModel: OrderFormViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    // Pesan error tampil di atas daftar; gulir ke atas supaya terlihat walau tombol Simpan ditekan dari bawah.
    LaunchedEffect(state.error) {
        if (state.error != null) {
            listState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(state.savedOrderId) {
        val id = state.savedOrderId
        if (id != null) {
            viewModel.onNavigatedAfterSave()
            onSaved(id)
        }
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
                        text = if (state.isEdit) "Ubah pesanan" else "Pesanan baru",
                        style = SeporsiTextStyle.title,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Garis)
            }
        },
        bottomBar = {
            if (!state.isLoading && state.loadError == null) {
                Surface(
                    color = SurfaceColor,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding(),
                    ) {
                        HorizontalDivider(thickness = 1.dp, color = Garis)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.space4, vertical = Dimens.space3),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${state.totalQuantity} porsi · ${state.totalText}",
                                style = SeporsiTextStyle.bodyStrong,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(Dimens.space3))
                            PrimaryButton(
                                text = "Simpan pesanan",
                                onClick = viewModel::save,
                                loading = state.isSubmitting,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        when {
            state.isLoading -> {
                LoadingSkeleton(
                    count = 4,
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(Dimens.space4),
                )
            }

            state.loadError != null -> {
                ErrorState(
                    message = state.loadError!!,
                    onRetry = viewModel::load,
                    modifier = Modifier.padding(innerPadding),
                )
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(vertical = Dimens.space4),
                    verticalArrangement = Arrangement.spacedBy(Dimens.space3),
                ) {
                    item {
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
                    }

                    if (state.error != null) {
                        item {
                            Text(
                                text = state.error!!,
                                style = SeporsiTextStyle.label.copy(color = Merah700),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Dimens.space4)
                                    .clip(RoundedCornerShape(Dimens.radiusMd))
                                    .background(Merah100)
                                    .padding(Dimens.space3),
                            )
                        }
                    }

                    items(state.visibleProducts, key = { it.id }) { product ->
                        val qty = state.quantities[product.id] ?: 0
                        OrderProductRow(
                            product = product,
                            quantity = qty,
                            onIncrement = { viewModel.increment(product) },
                            onDecrement = { viewModel.decrement(product.id) },
                            modifier = Modifier.padding(horizontal = Dimens.space4),
                        )
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.space4)
                                .padding(top = Dimens.space2),
                            verticalArrangement = Arrangement.spacedBy(Dimens.space4),
                        ) {
                            SeporsiTextField(
                                value = state.customerName,
                                onValueChange = viewModel::onCustomerNameChange,
                                label = "Nama pelanggan (opsional)",
                                placeholder = "Contoh: Bu Rina",
                            )
                            SeporsiTextField(
                                value = state.customerPhone,
                                onValueChange = viewModel::onCustomerPhoneChange,
                                label = "Nomor HP (opsional)",
                                placeholder = "Contoh: 081234567890",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            )
                            SeporsiTextField(
                                value = state.notes,
                                onValueChange = viewModel::onNotesChange,
                                label = "Catatan",
                                placeholder = "Contoh: Tidak pedas, sambal dipisah",
                                singleLine = false,
                                minLines = 3,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderProductRow(
    product: ProductDto,
    quantity: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = quantity > 0
    val available = product.isAvailable
    val cardColor = if (selected) Sambal100 else SurfaceColor

    Card(
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, Garis),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth(),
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
                Text(
                    text = if (!available && selected) {
                        "${Rupiah.format(product.price)} · Habis"
                    } else {
                        Rupiah.format(product.price)
                    },
                    style = SeporsiTextStyle.label.copy(color = InkMuted),
                )
            }

            Spacer(modifier = Modifier.width(Dimens.space2))

            when {
                // Menu yang terlanjur dipilih lalu habis tetap bisa dikurangi dari pesanan.
                !available && quantity == 0 -> {
                    Text(
                        text = "Habis",
                        style = SeporsiTextStyle.label.copy(color = InkMuted),
                        modifier = Modifier.padding(horizontal = Dimens.space2),
                    )
                }

                quantity == 0 -> {
                    OutlinedButton(
                        onClick = onIncrement,
                        shape = RoundedCornerShape(Dimens.radiusMd),
                        border = BorderStroke(1.dp, GarisTegas),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceColor,
                            contentColor = Ink,
                        ),
                        contentPadding = PaddingValues(horizontal = Dimens.space4, vertical = Dimens.space2),
                    ) {
                        Text(text = "Tambah", style = SeporsiTextStyle.label)
                    }
                }

                else -> {
                    QuantityStepper(
                        quantity = quantity,
                        onDecrement = onDecrement,
                        onIncrement = onIncrement,
                    )
                }
            }
        }
    }
}
