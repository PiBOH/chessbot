package com.piboh.chessbot.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.piboh.chessbot.R
import com.piboh.chessbot.core.AppGraph
import com.piboh.chessbot.data.Settings
import com.piboh.chessbot.engine.EngineConfig
import kotlinx.coroutines.launch

@Composable
fun EngineScreen(settings: Settings, onUpdate: (Settings) -> Unit, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var downloadState by remember { mutableIntStateOf(0) }

    ScreenScaffold(stringResource(R.string.settings_engine), onBack) {
        GlassGroup {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ChoiceChip(
                    text = stringResource(R.string.settings_engine_builtin),
                    selected = settings.engineMode == EngineConfig.MODE_BUILTIN,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdate(settings.copy(engineMode = EngineConfig.MODE_BUILTIN)) },
                )
                ChoiceChip(
                    text = stringResource(R.string.settings_engine_uci),
                    selected = settings.engineMode == EngineConfig.MODE_UCI,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdate(settings.copy(engineMode = EngineConfig.MODE_UCI)) },
                )
                ChoiceChip(
                    text = stringResource(R.string.engine_api),
                    selected = settings.engineMode == EngineConfig.MODE_API,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdate(settings.copy(engineMode = EngineConfig.MODE_API)) },
                )
            }
        }

        if (settings.engineMode == EngineConfig.MODE_UCI) {
            SectionLabel(stringResource(R.string.engine_binary_url))
            GlassGroup {
                Column(Modifier.padding(16.dp)) {
                    EngineField(
                        value = settings.binaryUrl,
                        label = stringResource(R.string.engine_binary_url),
                        onChange = { onUpdate(settings.copy(binaryUrl = it)) },
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.engine_binary_download),
                        color = Accent,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.clickable {
                            if (downloadState == 1) return@clickable
                            downloadState = 1
                            scope.launch {
                                downloadState = if (AppGraph.engine.downloadBinary(settings.binaryUrl)) 2 else 3
                            }
                        },
                    )
                    if (downloadState != 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(
                                when (downloadState) {
                                    2 -> R.string.engine_binary_ready
                                    3 -> R.string.engine_binary_failed
                                    else -> R.string.engine_binary_working
                                },
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (downloadState == 3) ColorWarning else TextSecondary,
                        )
                    }
                }
            }
        }

        if (settings.engineMode == EngineConfig.MODE_API) {
            SectionLabel(stringResource(R.string.engine_api))
            GlassGroup {
                Column(Modifier.padding(16.dp)) {
                    EngineField(
                        value = settings.apiUrl,
                        label = stringResource(R.string.engine_api_url),
                        onChange = { onUpdate(settings.copy(apiUrl = it)) },
                    )
                    Spacer(Modifier.height(10.dp))
                    EngineField(
                        value = settings.apiModel,
                        label = stringResource(R.string.engine_api_model),
                        onChange = { onUpdate(settings.copy(apiModel = it)) },
                    )
                    Spacer(Modifier.height(10.dp))
                    EngineField(
                        value = settings.apiKey,
                        label = stringResource(R.string.engine_api_key),
                        onChange = { onUpdate(settings.copy(apiKey = it)) },
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.engine_api_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun EngineField(value: String, label: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}
