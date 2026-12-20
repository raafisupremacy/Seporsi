package com.seporsi.app.feature.more

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seporsi.app.core.network.UiState
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.ui.components.EmptyState
import com.seporsi.app.core.ui.components.ErrorState
import com.seporsi.app.core.ui.components.LoadingSkeleton
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Hijau100
import com.seporsi.app.core.ui.theme.Hijau800
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Merah100
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.Sambal100
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface as SurfaceColor
import com.seporsi.app.feature.orders.ConfirmActionDialog

@Composable
fun UserManagementScreen(
    viewModel: UserViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var userToDelete by remember { mutableStateOf<UserDto?>(null) }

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
                        text = "Kelola pengguna",
                        style = SeporsiTextStyle.title,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = Garis)
            }
        },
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
                if (content.data.isEmpty()) {
                    EmptyState(
                        icon = Icons.Rounded.Group,
                        title = "Belum ada pengguna",
                        body = "Akun baru dari halaman Daftar akan tampil di sini.",
                        modifier = Modifier.padding(innerPadding),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(Dimens.space4),
                        verticalArrangement = Arrangement.spacedBy(Dimens.space3),
                    ) {
                        item {
                            Text(
                                text = "Akun baru dari halaman Daftar otomatis menjadi karyawan.",
                                style = SeporsiTextStyle.caption.copy(color = InkMuted),
                                modifier = Modifier.padding(bottom = Dimens.space1),
                            )
                        }
                        items(content.data, key = { it.user.id }) { row ->
                            UserRowCard(
                                row = row,
                                enabled = !state.isSubmitting,
                                onChangeRole = { newRole ->
                                    viewModel.changeRole(row.user.id, newRole)
                                },
                                onDeleteClick = { userToDelete = row.user },
                            )
                        }
                    }
                }
            }
        }
    }

    userToDelete?.let { target ->
        ConfirmActionDialog(
            title = "Hapus akun ${target.name}?",
            body = "Pengguna ini akan langsung keluar dari aplikasi. Riwayat pesanan yang pernah dicatat tetap tersimpan.",
            confirmLabel = "Hapus akun",
            onDismiss = { userToDelete = null },
            onConfirm = {
                val id = target.id
                userToDelete = null
                viewModel.deleteUser(id)
            },
        )
    }
}

@Composable
private fun UserRowCard(
    row: UserRowItem,
    enabled: Boolean,
    onChangeRole: (String) -> Unit,
    onDeleteClick: () -> Unit,
) {
    val user = row.user
    val roleLabel = if (user.role == "owner") "Pemilik" else "Karyawan"
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(Dimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, Garis),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.space4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InitialsAvatar(name = user.name)
            Spacer(modifier = Modifier.width(Dimens.space3))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = SeporsiTextStyle.bodyStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = user.email,
                    style = SeporsiTextStyle.caption.copy(color = InkMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!row.canEdit) {
                    Text(
                        text = "Akun Anda",
                        style = SeporsiTextStyle.caption.copy(color = InkMuted),
                    )
                }
            }

            Spacer(modifier = Modifier.width(Dimens.space2))

            if (!row.canEdit) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Sambal100)
                        .padding(horizontal = Dimens.space3, vertical = Dimens.space1),
                ) {
                    Text(
                        text = roleLabel,
                        style = SeporsiTextStyle.label.copy(color = Sambal700),
                    )
                }
            } else {
                Box {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfaceColor,
                        border = BorderStroke(1.dp, Garis),
                        modifier = Modifier.clickable(enabled = enabled) { menuExpanded = true },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                start = Dimens.space3,
                                end = Dimens.space2,
                                top = Dimens.space1,
                                bottom = Dimens.space1,
                            ),
                        ) {
                            Text(text = roleLabel, style = SeporsiTextStyle.label)
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = "Ubah peran",
                                tint = Ink,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = SurfaceColor,
                    ) {
                        DropdownMenuItem(
                            text = { Text("Pemilik", style = SeporsiTextStyle.body) },
                            onClick = {
                                menuExpanded = false
                                if (user.role != "owner") onChangeRole("owner")
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Karyawan", style = SeporsiTextStyle.body) },
                            onClick = {
                                menuExpanded = false
                                if (user.role != "employee") onChangeRole("employee")
                            },
                        )
                    }
                }

                IconButton(
                    onClick = onDeleteClick,
                    enabled = enabled,
                    modifier = Modifier.size(Dimens.touchMin),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Hapus akun",
                        tint = Merah700,
                    )
                }
            }
        }
    }
}
