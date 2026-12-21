package com.seporsi.app.feature.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.OrderDto
import com.seporsi.app.core.network.dto.TransactionDto
import com.seporsi.app.core.ui.OrderStatus
import com.seporsi.app.core.ui.components.ErrorState
import com.seporsi.app.core.ui.components.LoadingSkeleton
import com.seporsi.app.core.ui.components.PrimaryButton
import com.seporsi.app.core.ui.components.SecondaryButton
import com.seporsi.app.core.ui.components.StatusChip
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
import com.seporsi.app.core.ui.theme.Sambal100
import com.seporsi.app.core.ui.theme.Sambal600
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface as SurfaceColor
import com.seporsi.app.core.util.DateFormat
import com.seporsi.app.core.util.Rupiah

@Composable
fun OrderDetailScreen(
    orderId: Long,
    viewModel: OrderDetailViewModel,
    onBack: () -> Unit,
    onEditOrder: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCancelDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) {
        viewModel.load()
    }

    LaunchedEffect(state.deleted) {
        if (state.deleted) onBack()
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val order = (state.content as? UiState.Success)?.data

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
                        text = "Pesanan #$orderId",
                        style = SeporsiTextStyle.title,
                        modifier = Modifier.weight(1f),
                    )
                    if (state.canEdit) {
                        IconButton(
                            onClick = { onEditOrder(orderId) },
                            modifier = Modifier.size(Dimens.touchMin),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Ubah pesanan",
                                tint = Ink,
                            )
                        }
                    }
                    if (state.canDelete) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.size(Dimens.touchMin),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Hapus pesanan",
                                tint = Merah700,
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = Garis)
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    containerColor = if (state.isSnackbarError) Merah100 else Hijau100,
                    contentColor = if (state.isSnackbarError) Merah700 else Hijau800,
                    shape = RoundedCornerShape(Dimens.radiusMd),
                    modifier = Modifier.padding(Dimens.space4),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
                    ) {
                        if (!state.isSnackbarError) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Hijau800,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = data.visuals.message,
                            style = SeporsiTextStyle.label.copy(
                                color = if (state.isSnackbarError) Merah700 else Hijau800,
                            ),
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (order != null && (state.primaryAction != null || state.canCancel)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Krem50)
                        .navigationBarsPadding()
                        .padding(horizontal = Dimens.space4, vertical = Dimens.space3),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    state.primaryAction?.let { action ->
                        PrimaryButton(
                            text = action.label,
                            onClick = viewModel::onPrimaryActionClick,
                            loading = state.isSubmitting,
                        )
                    }
                    if (state.canCancel) {
                        Spacer(modifier = Modifier.height(Dimens.space3))
                        Text(
                            text = "Batalkan pesanan",
                            style = SeporsiTextStyle.bodyStrong.copy(color = Merah700),
                            modifier = Modifier
                                .clickable(enabled = !state.isSubmitting) { showCancelDialog = true }
                                .padding(horizontal = Dimens.space4, vertical = Dimens.space2),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        when (val content = state.content) {
            UiState.Loading -> {
                LoadingSkeleton(
                    count = 3,
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(Dimens.space4),
                )
            }

            is UiState.Error -> {
                ErrorState(
                    message = content.message,
                    onRetry = viewModel::load,
                    modifier = Modifier.padding(innerPadding),
                )
            }

            is UiState.Success -> {
                OrderDetailBody(
                    order = content.data,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(Dimens.space4),
                )
            }
        }
    }

    if (state.paymentSheetOpen && order != null) {
        PaymentSheet(
            total = order.total,
            isSubmitting = state.isSubmitting,
            errorMessage = state.paymentError,
            onDismiss = viewModel::closePaymentSheet,
            onSubmit = { method, amount -> viewModel.pay(method, amount) },
        )
    }

    if (showCancelDialog) {
        ConfirmActionDialog(
            title = "Batalkan pesanan #$orderId?",
            body = "Pesanan akan berstatus Dibatalkan dan tidak masuk laporan penjualan.",
            confirmLabel = "Batalkan pesanan",
            onDismiss = { showCancelDialog = false },
            onConfirm = {
                showCancelDialog = false
                viewModel.cancelOrder()
            },
        )
    }

    if (showDeleteDialog) {
        ConfirmActionDialog(
            title = "Hapus pesanan #$orderId?",
            body = "Pesanan beserta rincian dan pembayaran akan dihapus permanen.",
            confirmLabel = "Hapus pesanan",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteOrder()
            },
        )
    }
}

@Composable
private fun OrderDetailBody(
    order: OrderDto,
    modifier: Modifier = Modifier,
) {
    val status = OrderStatus.from(order.status)
    val recorder = order.user?.name?.trim()?.split(" ")?.firstOrNull()
    val metaText = buildString {
        append(DateFormat.time(order.orderDate))
        if (!recorder.isNullOrBlank()) {
            append(" · dicatat oleh ")
            append(recorder)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.space4),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        ) {
            StatusChip(status = status)
            Text(
                text = metaText,
                style = SeporsiTextStyle.caption.copy(color = InkMuted),
            )
        }

        if (status != OrderStatus.CANCELLED) {
            OrderProgressStepper(status = status)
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
                    text = "Pelanggan",
                    style = SeporsiTextStyle.label.copy(color = InkMuted),
                )
                Spacer(modifier = Modifier.height(Dimens.space1))
                Text(
                    text = order.customer?.name?.takeIf { it.isNotBlank() } ?: "Tanpa nama",
                    style = SeporsiTextStyle.bodyStrong,
                )
                if (!order.customer?.phone.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(Dimens.space1))
                    Text(
                        text = order.customer!!.phone!!,
                        style = SeporsiTextStyle.caption.copy(color = InkMuted),
                    )
                }
                if (!order.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(Dimens.space2))
                    Text(
                        text = "Catatan: ${order.notes}",
                        style = SeporsiTextStyle.caption.copy(color = InkMuted),
                    )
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
                    text = "Isi pesanan",
                    style = SeporsiTextStyle.heading,
                )
                Spacer(modifier = Modifier.height(Dimens.space3))

                order.items.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${item.quantity}× ${item.productName}",
                            style = SeporsiTextStyle.body,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(Dimens.space2))
                        Text(
                            text = Rupiah.format(item.subtotal),
                            style = SeporsiTextStyle.body,
                        )
                    }
                    if (idx < order.items.lastIndex) {
                        Spacer(modifier = Modifier.height(Dimens.space2))
                    }
                }

                Spacer(modifier = Modifier.height(Dimens.space3))
                HorizontalDivider(thickness = 1.dp, color = Garis)
                Spacer(modifier = Modifier.height(Dimens.space3))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Total", style = SeporsiTextStyle.heading)
                    Text(text = Rupiah.format(order.total), style = SeporsiTextStyle.heading)
                }
            }
        }

        order.transaction?.let { tx ->
            PaymentSummaryCard(transaction = tx)
        }
    }
}

@Composable
private fun PaymentSummaryCard(transaction: TransactionDto) {
    val methodLabel = when (transaction.paymentMethod) {
        "cash" -> "Tunai"
        "qris" -> "QRIS"
        "transfer" -> "Transfer"
        else -> transaction.paymentMethod
    }

    Card(
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, Garis),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.space4),
            verticalArrangement = Arrangement.spacedBy(Dimens.space2),
        ) {
            Text(
                text = "Pembayaran",
                style = SeporsiTextStyle.label.copy(color = InkMuted),
            )
            SummaryRow("Metode", methodLabel, boldValue = true)
            SummaryRow("Uang diterima", Rupiah.format(transaction.amount))
            SummaryRow("Kembalian", Rupiah.format(transaction.change))
            SummaryRow("Waktu bayar", DateFormat.time(transaction.paidAt))
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    boldValue: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = SeporsiTextStyle.body.copy(color = InkMuted),
        )
        Text(
            text = value,
            style = if (boldValue) SeporsiTextStyle.bodyStrong else SeporsiTextStyle.body,
        )
    }
}

@Composable
private fun OrderProgressStepper(status: OrderStatus) {
    val steps = listOf(
        OrderStatus.PENDING,
        OrderStatus.PROCESSING,
        OrderStatus.READY,
        OrderStatus.COMPLETED,
    )
    val currentIndex = steps.indexOf(status).coerceAtLeast(0)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        steps.forEachIndexed { index, step ->
            val reached = index <= currentIndex
            val isCompleted = status == OrderStatus.COMPLETED || index < currentIndex
            val isCurrent = index == currentIndex && status != OrderStatus.COMPLETED

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                // Tinggi tetap 22dp: lingkaran tahap berikutnya lebih kecil (18dp), labelnya harus tetap sejajar.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                when {
                                    index == 0 -> Krem50
                                    index <= currentIndex -> Sambal600
                                    else -> Garis
                                }
                            )
                    )
                    when {
                        isCompleted -> {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Sambal600,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        isCurrent -> {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Sambal100)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .background(Sambal600)
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceColor)
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceColor)
                                    .border(2.dp, Garis, CircleShape)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                when {
                                    index == steps.lastIndex -> Krem50
                                    index < currentIndex -> Sambal600
                                    else -> Garis
                                }
                            )
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.space1))

                Text(
                    text = step.label,
                    style = SeporsiTextStyle.caption.copy(
                        color = if (reached) Sambal700 else InkMuted,
                    ),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(Dimens.radiusLg),
            color = SurfaceColor,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.space4),
        ) {
            Column(modifier = Modifier.padding(Dimens.space5)) {
                Text(text = title, style = SeporsiTextStyle.heading)
                Spacer(modifier = Modifier.height(Dimens.space2))
                Text(
                    text = body,
                    style = SeporsiTextStyle.body.copy(color = InkMuted),
                )
                Spacer(modifier = Modifier.height(Dimens.space5))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
                ) {
                    SecondaryButton(
                        text = "Kembali",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(Dimens.radiusMd),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Merah700,
                            contentColor = OnSambal,
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(Dimens.space2),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = Dimens.buttonHeight),
                    ) {
                        Text(
                            text = confirmLabel,
                            style = SeporsiTextStyle.bodyStrong.copy(color = OnSambal),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
