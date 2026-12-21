package com.seporsi.app.feature.menu

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.seporsi.app.core.ui.components.ErrorState
import com.seporsi.app.core.ui.components.LoadingSkeleton
import com.seporsi.app.core.ui.components.PrimaryButton
import com.seporsi.app.core.ui.components.SeporsiTextField
import com.seporsi.app.core.ui.theme.Abu100
import com.seporsi.app.core.ui.theme.Abu700
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.GarisTegas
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
import com.seporsi.app.core.util.ImageCompressor
import com.seporsi.app.core.util.ThousandsTransformation
import com.seporsi.app.feature.orders.ConfirmActionDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuFormScreen(
    viewModel: MenuFormViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val compressed = withContext(Dispatchers.IO) {
                        ImageCompressor.compress(context, uri)
                    }
                    viewModel.onImageSelected(compressed)
                } catch (_: Exception) {
                    viewModel.onImageError("Gagal memproses foto yang dipilih")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    LaunchedEffect(state.finished) {
        if (state.finished) onBack()
    }

    Scaffold(
        containerColor = Krem50,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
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
                        text = if (state.isEdit) "Ubah menu" else "Tambah menu",
                        style = SeporsiTextStyle.title,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Garis)
            }
        },
    ) { innerPadding ->
        when {
            state.isLoading -> {
                LoadingSkeleton(
                    count = 3,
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
                val photoModel: Any? = state.pickedImageFile ?: state.existingImageUrl
                val selectedCategoryName = state.categories
                    .firstOrNull { it.id == state.categoryId }
                    ?.name
                    .orEmpty()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(Dimens.space4),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val launchPicker = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }

                    if (photoModel != null) {
                        AsyncImage(
                            model = photoModel,
                            contentDescription = "Foto menu",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(144.dp)
                                .clip(RoundedCornerShape(Dimens.radiusLg))
                                .clickable(onClick = launchPicker),
                        )
                        Spacer(modifier = Modifier.height(Dimens.space2))
                        Text(
                            text = "Ganti foto",
                            style = SeporsiTextStyle.label.copy(color = Sambal700),
                            modifier = Modifier
                                .clickable(onClick = launchPicker)
                                .padding(Dimens.space2),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(144.dp)
                                .clip(RoundedCornerShape(Dimens.radiusLg))
                                .background(Surface)
                                .drawBehind {
                                    drawRoundRect(
                                        color = GarisTegas,
                                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                                        style = Stroke(
                                            width = 1.5.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                                        ),
                                    )
                                }
                                .clickable(onClick = launchPicker),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = "Pilih foto",
                                    tint = Ink,
                                    modifier = Modifier.size(28.dp),
                                )
                                Spacer(modifier = Modifier.height(Dimens.space2))
                                Text(text = "Pilih foto", style = SeporsiTextStyle.label)
                            }
                        }
                        Spacer(modifier = Modifier.height(Dimens.space2))
                        Text(
                            text = "Dari galeri atau kamera",
                            style = SeporsiTextStyle.caption.copy(color = InkMuted),
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimens.space5))

                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage!!,
                            style = SeporsiTextStyle.label.copy(color = Merah700),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(Dimens.radiusMd))
                                .background(Merah100)
                                .padding(Dimens.space3),
                        )
                        Spacer(modifier = Modifier.height(Dimens.space4))
                    }

                    SeporsiTextField(
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        label = "Nama menu",
                        placeholder = "Contoh: Nasi pecel lele",
                        error = state.nameError,
                    )

                    Spacer(modifier = Modifier.height(Dimens.space4))

                    SeporsiTextField(
                        value = state.price,
                        onValueChange = viewModel::onPriceChange,
                        label = "Harga",
                        placeholder = "14.000",
                        error = state.priceError,
                        prefix = {
                            Text(
                                text = "Rp ",
                                style = SeporsiTextStyle.body.copy(color = InkMuted),
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = ThousandsTransformation(),
                    )

                    Spacer(modifier = Modifier.height(Dimens.space4))

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Kategori", style = SeporsiTextStyle.label)
                        Spacer(modifier = Modifier.height(Dimens.space2))

                        ExposedDropdownMenuBox(
                            expanded = categoryMenuExpanded,
                            onExpandedChange = { categoryMenuExpanded = !categoryMenuExpanded },
                        ) {
                            OutlinedTextField(
                                value = selectedCategoryName,
                                onValueChange = {},
                                readOnly = true,
                                isError = state.categoryError != null,
                                textStyle = SeporsiTextStyle.body,
                                placeholder = {
                                    Text(
                                        text = "Pilih kategori",
                                        style = SeporsiTextStyle.body.copy(color = InkMuted),
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded)
                                },
                                shape = RoundedCornerShape(Dimens.radiusMd),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Surface,
                                    unfocusedContainerColor = Surface,
                                    errorContainerColor = Surface,
                                    focusedBorderColor = Sambal600,
                                    unfocusedBorderColor = Garis,
                                    errorBorderColor = Merah700,
                                    focusedTextColor = Ink,
                                    unfocusedTextColor = Ink,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            )

                            ExposedDropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false },
                                containerColor = Surface,
                            ) {
                                state.categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(text = category.name, style = SeporsiTextStyle.body) },
                                        onClick = {
                                            viewModel.onCategorySelect(category.id)
                                            categoryMenuExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        if (state.categoryError != null) {
                            Spacer(modifier = Modifier.height(Dimens.space1))
                            Text(
                                text = state.categoryError!!,
                                style = SeporsiTextStyle.caption.copy(color = Merah700),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Dimens.space4))

                    SeporsiTextField(
                        value = state.description,
                        onValueChange = viewModel::onDescriptionChange,
                        label = if (state.isEdit) "Keterangan" else "Keterangan (opsional)",
                        placeholder = "Tambahkan catatan menu, tingkat kepedasan, atau porsi",
                        singleLine = false,
                        minLines = 3,
                    )

                    if (state.isEdit) {
                        Spacer(modifier = Modifier.height(Dimens.space4))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "Tersedia", style = SeporsiTextStyle.bodyStrong)
                            Switch(
                                checked = state.isAvailable,
                                onCheckedChange = viewModel::onAvailabilityChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OnSambal,
                                    checkedTrackColor = Sambal600,
                                    uncheckedThumbColor = Abu700,
                                    uncheckedTrackColor = Abu100,
                                    uncheckedBorderColor = Garis,
                                ),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Dimens.space6))

                    PrimaryButton(
                        text = if (state.isEdit) "Simpan perubahan" else "Simpan menu",
                        onClick = viewModel::save,
                        loading = state.isSubmitting,
                    )

                    if (state.isEdit) {
                        Spacer(modifier = Modifier.height(Dimens.space3))
                        Text(
                            text = "Hapus menu",
                            style = SeporsiTextStyle.bodyStrong.copy(color = Merah700),
                            modifier = Modifier
                                .clickable(enabled = !state.isSubmitting) { showDeleteDialog = true }
                                .padding(horizontal = Dimens.space4, vertical = Dimens.space2),
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimens.space4))
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmActionDialog(
            title = "Hapus menu ini?",
            body = "Menu yang belum pernah dipesan akan dihapus permanen beserta fotonya.",
            confirmLabel = "Hapus menu",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                viewModel.delete()
            },
        )
    }
}
