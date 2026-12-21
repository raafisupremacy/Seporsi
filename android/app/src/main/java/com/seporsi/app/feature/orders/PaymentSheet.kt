package com.seporsi.app.feature.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.ui.components.PrimaryButton
import com.seporsi.app.core.ui.components.SeporsiTextField
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Hijau100
import com.seporsi.app.core.ui.theme.Hijau800
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Merah100
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.Sambal100
import com.seporsi.app.core.ui.theme.Sambal600
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface as SurfaceColor
import com.seporsi.app.core.util.Rupiah
import com.seporsi.app.core.util.ThousandsTransformation

private data class PaymentMethodOption(
    val api: String,
    val label: String,
    val icon: ImageVector,
)

private val paymentMethods = listOf(
    PaymentMethodOption("cash", "Tunai", Icons.Rounded.Payments),
    PaymentMethodOption("qris", "QRIS", Icons.Rounded.QrCode),
    PaymentMethodOption("transfer", "Transfer", Icons.Rounded.AccountBalance),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentSheet(
    total: Long,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (method: String, amount: Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMethod by remember { mutableStateOf("cash") }
    var amountText by remember(total) { mutableStateOf(total.toString()) }

    val parsedAmount = Rupiah.parse(amountText)
    val change = if (parsedAmount != null) PaymentCalculator.change(total, parsedAmount) else null
    val quickAmounts = remember(total) { PaymentCalculator.quickAmounts(total) }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = sheetState,
        containerColor = SurfaceColor,
        shape = RoundedCornerShape(topStart = Dimens.radiusLg, topEnd = Dimens.radiusLg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = Dimens.space4)
                .padding(bottom = Dimens.space5),
        ) {
            Text(
                text = "Catat pembayaran",
                style = SeporsiTextStyle.title,
            )

            Spacer(modifier = Modifier.height(Dimens.space4))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total",
                    style = SeporsiTextStyle.body.copy(color = InkMuted),
                )
                Text(
                    text = Rupiah.format(total),
                    style = SeporsiTextStyle.display,
                )
            }

            Spacer(modifier = Modifier.height(Dimens.space5))

            Text(
                text = "Metode bayar",
                style = SeporsiTextStyle.label,
            )
            Spacer(modifier = Modifier.height(Dimens.space2))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
            ) {
                paymentMethods.forEach { option ->
                    val selected = selectedMethod == option.api
                    Surface(
                        shape = RoundedCornerShape(Dimens.radiusMd),
                        color = if (selected) Sambal100 else SurfaceColor,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) Sambal600 else Garis,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedMethod = option.api },
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = Dimens.space3),
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.label,
                                tint = if (selected) Sambal700 else Ink,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.height(Dimens.space1))
                            Text(
                                text = option.label,
                                style = SeporsiTextStyle.label.copy(
                                    color = if (selected) Sambal700 else Ink,
                                ),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimens.space4))

            if (selectedMethod == "cash") {
                SeporsiTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { char -> char.isDigit() } },
                    label = "Uang diterima",
                    placeholder = "0",
                    error = if (parsedAmount != null && parsedAmount < total) {
                        "Nominal kurang dari total"
                    } else {
                        errorMessage
                    },
                    prefix = {
                        Text(
                            text = "Rp ",
                            style = SeporsiTextStyle.body.copy(color = InkMuted),
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = ThousandsTransformation(),
                )

                Spacer(modifier = Modifier.height(Dimens.space3))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
                ) {
                    quickAmounts.forEachIndexed { index, quick ->
                        val label = if (index == 0) "Uang pas" else Rupiah.format(quick)
                        val isSelected = parsedAmount == quick
                        FilterChipPill(
                            label = label,
                            selected = isSelected,
                            onClick = {
                                amountText = quick.toString()
                            },
                        )
                    }
                }

                if (change != null) {
                    Spacer(modifier = Modifier.height(Dimens.space4))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimens.radiusMd))
                            .background(Hijau100)
                            .padding(horizontal = Dimens.space4, vertical = Dimens.space3),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Kembalian",
                            style = SeporsiTextStyle.body.copy(color = Hijau800),
                        )
                        Text(
                            text = Rupiah.format(change),
                            style = SeporsiTextStyle.heading.copy(color = Hijau800),
                        )
                    }
                }
            } else {
                Text(
                    text = "Nominal dicatat otomatis sebesar ${Rupiah.format(total)}.",
                    style = SeporsiTextStyle.body.copy(color = InkMuted),
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(Dimens.space3))
                    Text(
                        text = errorMessage,
                        style = SeporsiTextStyle.label.copy(color = Merah700),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimens.radiusMd))
                            .background(Merah100)
                            .padding(Dimens.space3),
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimens.space5))

            val canPay = if (selectedMethod == "cash") {
                parsedAmount != null && parsedAmount >= total
            } else {
                true
            }

            PrimaryButton(
                text = "Simpan pembayaran",
                enabled = canPay,
                loading = isSubmitting,
                onClick = {
                    val amount = if (selectedMethod == "cash") (parsedAmount ?: 0L) else total
                    onSubmit(selectedMethod, amount)
                },
            )
        }
    }
}
