package com.seporsi.app.feature.menu

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.ui.components.SecondaryButton
import com.seporsi.app.core.ui.components.SeporsiTextField
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Merah100
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySheet(
    viewModel: CategoryViewModel,
    onDismiss: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Surface,
        shape = RoundedCornerShape(topStart = Dimens.radiusLg, topEnd = Dimens.radiusLg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.space4)
                .padding(bottom = Dimens.space5),
        ) {
            Text(
                text = "Kategori",
                style = SeporsiTextStyle.title,
            )

            Spacer(modifier = Modifier.height(Dimens.space3))

            if (state.error != null) {
                Text(
                    text = state.error!!,
                    style = SeporsiTextStyle.label.copy(color = Merah700),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.radiusMd))
                        .background(Merah100)
                        .padding(Dimens.space3),
                )
                Spacer(modifier = Modifier.height(Dimens.space3))
            }

            state.categories.forEachIndexed { idx, category ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Dimens.space2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = category.name, style = SeporsiTextStyle.bodyStrong)
                        Text(
                            text = "${category.productsCount} menu",
                            style = SeporsiTextStyle.caption.copy(color = InkMuted),
                        )
                    }
                    IconButton(
                        onClick = { viewModel.startEdit(category) },
                        modifier = Modifier.size(Dimens.touchMin),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Ubah kategori",
                            tint = Ink,
                        )
                    }
                    IconButton(
                        onClick = { viewModel.delete(category) },
                        modifier = Modifier.size(Dimens.touchMin),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Hapus kategori",
                            tint = Merah700,
                        )
                    }
                }
                if (idx < state.categories.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = Garis)
                }
            }

            Spacer(modifier = Modifier.height(Dimens.space4))

            SeporsiTextField(
                value = state.inputName,
                onValueChange = viewModel::onInputNameChange,
                label = "",
                placeholder = if (state.editingCategoryId != null) {
                    "Ubah nama kategori"
                } else {
                    "Nama kategori baru"
                },
            )

            Spacer(modifier = Modifier.height(Dimens.space3))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
            ) {
                if (state.editingCategoryId != null) {
                    SecondaryButton(
                        text = "Batal",
                        onClick = viewModel::cancelEdit,
                        modifier = Modifier.weight(1f),
                    )
                }
                SecondaryButton(
                    text = if (state.editingCategoryId != null) "Simpan" else "Tambah kategori",
                    enabled = !state.isSubmitting,
                    onClick = viewModel::save,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
