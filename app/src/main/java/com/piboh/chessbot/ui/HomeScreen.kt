package com.piboh.chessbot.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.piboh.chessbot.R

@Composable
fun HomeScreen(
    permissions: PermissionSnapshot,
    running: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onNavigate: (Screen) -> Unit,
    onEnableCapture: () -> Unit,
    onEnableAccessibility: () -> Unit,
    onEnableOverlay: () -> Unit,
    onEnableBattery: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = null,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)),
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displaySmall)
                Text(
                    stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        Spacer(Modifier.height(26.dp))
        GradientButton(
            text = if (running) stringResource(R.string.home_stop) else stringResource(R.string.home_start),
            onClick = if (running) onStop else onStart,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(R.string.home_setup_hint),
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary,
        )

        SectionLabel(stringResource(R.string.home_status))
        SettingsCard {
            StatusRow(
                title = stringResource(R.string.home_projection),
                value = statusText(permissions.capture),
                active = permissions.capture,
                actionLabel = if (permissions.capture) null else stringResource(R.string.common_enable),
                onAction = onEnableCapture,
            )
            RowDivider()
            StatusRow(
                title = stringResource(R.string.home_accessibility),
                value = statusText(permissions.accessibility),
                active = permissions.accessibility,
                actionLabel = if (permissions.accessibility) null else stringResource(R.string.common_enable),
                onAction = onEnableAccessibility,
            )
            RowDivider()
            StatusRow(
                title = stringResource(R.string.home_overlay),
                value = statusText(permissions.overlay),
                active = permissions.overlay,
                actionLabel = if (permissions.overlay) null else stringResource(R.string.common_enable),
                onAction = onEnableOverlay,
            )
            RowDivider()
            StatusRow(
                title = stringResource(R.string.home_battery),
                value = statusText(permissions.battery),
                active = permissions.battery,
                actionLabel = if (permissions.battery) null else stringResource(R.string.common_enable),
                onAction = onEnableBattery,
            )
        }

        SectionLabel(stringResource(R.string.app_name))
        SettingsCard {
            CategoryRow(Icons.Outlined.Layers, MaterialTheme.colorScheme.primary, stringResource(R.string.category_overlay), onClick = { onNavigate(Screen.Overlay) })
            RowDivider()
            CategoryRow(Icons.Outlined.Settings, MaterialTheme.colorScheme.secondary, stringResource(R.string.category_settings), onClick = { onNavigate(Screen.Game) })
            RowDivider()
            CategoryRow(Icons.Outlined.Memory, MaterialTheme.colorScheme.tertiary, stringResource(R.string.settings_engine), onClick = { onNavigate(Screen.Engine) })
            RowDivider()
            CategoryRow(Icons.Outlined.Bolt, MaterialTheme.colorScheme.primary, stringResource(R.string.category_activation), onClick = { onNavigate(Screen.Activation) })
            RowDivider()
            CategoryRow(Icons.Outlined.Translate, MaterialTheme.colorScheme.secondary, stringResource(R.string.category_language), onClick = { onNavigate(Screen.Language) })
            RowDivider()
            CategoryRow(Icons.Outlined.Refresh, MaterialTheme.colorScheme.tertiary, stringResource(R.string.category_updates), onClick = { onNavigate(Screen.Updates) })
            RowDivider()
            CategoryRow(Icons.Outlined.Info, MaterialTheme.colorScheme.onSurfaceVariant, stringResource(R.string.category_about), onClick = { onNavigate(Screen.About) })
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun statusText(active: Boolean): String =
    if (active) stringResource(R.string.status_ready) else stringResource(R.string.status_missing)
