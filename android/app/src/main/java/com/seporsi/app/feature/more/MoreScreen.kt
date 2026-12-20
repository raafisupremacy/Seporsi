package com.seporsi.app.feature.more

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.seporsi.app.core.network.dto.UserDto
import com.seporsi.app.core.network.dto.isOwner
import com.seporsi.app.core.ui.theme.Dimens
import com.seporsi.app.core.ui.theme.Garis
import com.seporsi.app.core.ui.theme.Ink
import com.seporsi.app.core.ui.theme.InkMuted
import com.seporsi.app.core.ui.theme.Krem50
import com.seporsi.app.core.ui.theme.Merah700
import com.seporsi.app.core.ui.theme.Sambal100
import com.seporsi.app.core.ui.theme.Sambal700
import com.seporsi.app.core.ui.theme.SeporsiTextStyle
import com.seporsi.app.core.ui.theme.Surface
import com.seporsi.app.feature.menu.CategorySheet
import com.seporsi.app.feature.menu.CategoryViewModel
import com.seporsi.app.feature.orders.ConfirmActionDialog

@Composable
fun MoreScreen(
    user: UserDto?,
    categoryViewModel: CategoryViewModel,
    onOpenReport: () -> Unit,
    onOpenUsers: () -> Unit,
    onLogout: () -> Unit,
) {
    val isOwner = user?.isOwner == true
    var showCategorySheet by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Krem50)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.space4),
    ) {
        Text(text = "Lainnya", style = SeporsiTextStyle.title)

        Spacer(modifier = Modifier.height(Dimens.space4))

        Card(
            shape = RoundedCornerShape(Dimens.radiusLg),
            colors = CardDefaults.cardColors(containerColor = Surface),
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
                InitialsAvatar(name = user?.name ?: "U")
                Spacer(modifier = Modifier.width(Dimens.space4))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user?.name ?: "-",
                        style = SeporsiTextStyle.heading,
                    )
                    Text(
                        text = if (isOwner) "Pemilik" else "Karyawan",
                        style = SeporsiTextStyle.label.copy(color = InkMuted),
                    )
                }
            }
        }

        if (isOwner) {
            Spacer(modifier = Modifier.height(Dimens.space4))

            Card(
                shape = RoundedCornerShape(Dimens.radiusLg),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Garis),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MoreMenuRow(
                        icon = Icons.Rounded.BarChart,
                        label = "Laporan penjualan",
                        onClick = onOpenReport,
                    )
                    HorizontalDivider(thickness = 1.dp, color = Garis)
                    MoreMenuRow(
                        icon = Icons.Rounded.Group,
                        label = "Kelola pengguna",
                        onClick = onOpenUsers,
                    )
                    HorizontalDivider(thickness = 1.dp, color = Garis)
                    MoreMenuRow(
                        icon = Icons.Rounded.Category,
                        label = "Kategori menu",
                        onClick = { showCategorySheet = true },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(Dimens.space8))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showLogoutDialog = true }
                .padding(vertical = Dimens.space4),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = "Keluar",
                tint = Merah700,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(Dimens.space2))
            Text(
                text = "Keluar",
                style = SeporsiTextStyle.bodyStrong.copy(color = Merah700),
            )
        }
    }

    if (showCategorySheet) {
        CategorySheet(
            viewModel = categoryViewModel,
            onDismiss = { showCategorySheet = false },
        )
    }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Keluar dari Seporsi?",
            body = "Anda perlu masuk kembali untuk mencatat pesanan.",
            confirmLabel = "Keluar",
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
        )
    }
}

@Composable
private fun MoreMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.space4, vertical = Dimens.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Ink,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(Dimens.space3))
        Text(
            text = label,
            style = SeporsiTextStyle.bodyStrong,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = InkMuted,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier,
) {
    val initials = name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "U" }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Sambal100),
    ) {
        Text(
            text = initials,
            style = SeporsiTextStyle.bodyStrong.copy(color = Sambal700),
        )
    }
}
