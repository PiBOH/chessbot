package com.piboh.chessbot.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.piboh.chessbot.R
import com.piboh.chessbot.data.Settings
import com.piboh.chessbot.engine.chess.BLACK
import com.piboh.chessbot.engine.chess.WHITE
import kotlin.math.roundToInt

@Composable
fun OverlaySettingsScreen(settings: Settings, onUpdate: (Settings) -> Unit, onBack: () -> Unit) {
    ScreenScaffold(stringResource(R.string.overlay_title), onBack) {
        SettingsCard {
            ToggleRow(
                title = stringResource(R.string.overlay_auto_move),
                description = stringResource(R.string.overlay_auto_move_desc),
                checked = settings.autoMove,
                onCheckedChange = { onUpdate(settings.copy(autoMove = it)) },
            )
            RowDivider()
            ToggleRow(
                title = stringResource(R.string.overlay_arrow),
                description = stringResource(R.string.overlay_arrow_desc),
                checked = settings.showArrow,
                onCheckedChange = { onUpdate(settings.copy(showArrow = it)) },
            )
            RowDivider()
            ToggleRow(
                title = stringResource(R.string.overlay_thoughts),
                description = stringResource(R.string.overlay_thoughts_desc),
                checked = settings.showThoughts,
                onCheckedChange = { onUpdate(settings.copy(showThoughts = it)) },
            )
        }
    }
}

@Composable
fun GameSettingsScreen(
    settings: Settings,
    engineLabel: String,
    permissions: PermissionSnapshot,
    onUpdate: (Settings) -> Unit,
    onEnableAccessibility: () -> Unit,
    onEnableOverlay: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onBack: () -> Unit,
) {
    ScreenScaffold(stringResource(R.string.settings_title), onBack) {
        SectionLabel(stringResource(R.string.settings_player_color))
        SettingsCard {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ChoiceChip(
                    text = stringResource(R.string.settings_white),
                    selected = settings.playerColor == WHITE,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdate(settings.copy(playerColor = WHITE)) },
                )
                ChoiceChip(
                    text = stringResource(R.string.settings_black),
                    selected = settings.playerColor == BLACK,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdate(settings.copy(playerColor = BLACK)) },
                )
            }
        }

        SectionLabel(stringResource(R.string.settings_depth))
        SettingsCard {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.settings_depth), style = MaterialTheme.typography.titleMedium)
                    Text("${settings.depth}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = settings.depth.toFloat(),
                    onValueChange = { onUpdate(settings.copy(depth = it.roundToInt())) },
                    valueRange = 4f..24f,
                    steps = 19,
                    colors = SliderDefaults.colors(),
                )
                Text(
                    stringResource(R.string.settings_depth_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        SectionLabel(stringResource(R.string.settings_engine))
        SettingsCard {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (engineLabel == "uci") stringResource(R.string.settings_engine_uci)
                        else stringResource(R.string.settings_engine_builtin),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        stringResource(R.string.settings_engine_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        SectionLabel(stringResource(R.string.settings_permissions))
        SettingsCard {
            ActionRow(
                title = stringResource(R.string.settings_open_accessibility),
                description = stringResource(R.string.settings_accessibility_help),
                value = if (permissions.accessibility) stringResource(R.string.status_ready) else stringResource(R.string.status_missing),
                onClick = onEnableAccessibility,
            )
            RowDivider()
            ActionRow(
                title = stringResource(R.string.settings_open_overlay),
                value = if (permissions.overlay) stringResource(R.string.status_ready) else stringResource(R.string.status_missing),
                onClick = onEnableOverlay,
            )
            RowDivider()
            // Android only offers "allow restricted settings" on the app info page of a sideloaded app.
            ActionRow(
                title = stringResource(R.string.settings_open_app_info),
                description = stringResource(R.string.settings_app_info_help),
                onClick = onOpenAppInfo,
            )
        }
    }
}

@Composable
fun ActivationScreen(onOpenAssistant: () -> Unit, onBack: () -> Unit) {
    ScreenScaffold(stringResource(R.string.activation_title), onBack) {
        SettingsCard {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.activation_debounce), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.activation_debounce_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            RowDivider()
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.activation_assistant), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.activation_assistant_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.activation_open),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onOpenAssistant),
                )
            }
            RowDivider()
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.activation_test), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.activation_test_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
fun LanguageScreen(onBack: () -> Unit) {
    val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    ScreenScaffold(stringResource(R.string.language_title), onBack) {
        SettingsCard {
            LanguageRow(stringResource(R.string.language_system), current.isEmpty()) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
            }
            for ((tag, name) in Languages.all) {
                RowDivider()
                LanguageRow(name, current.startsWith(tag)) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                }
            }
        }
        Text(
            stringResource(R.string.language_note),
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary,
            textAlign = TextAlign.Start,
            modifier = Modifier.padding(start = 6.dp, top = 12.dp),
        )
    }
}

@Composable
private fun LanguageRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
}


