package com.piboh.chessbot.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.piboh.chessbot.R
import com.piboh.chessbot.update.UpdateInfo
import com.piboh.chessbot.update.UpdateState
import java.io.File

@Composable
fun UpdatesScreen(
    state: UpdateState,
    onCheck: () -> Unit,
    onDownload: (UpdateInfo) -> Unit,
    onInstall: (File) -> Unit,
    onBack: () -> Unit,
) {
    ScreenScaffold(stringResource(R.string.updates_title), onBack) {
        SettingsCard {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                when (state) {
                    is UpdateState.Available -> {
                        Text(
                            stringResource(R.string.updates_available, state.info.version),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        if (state.info.notes.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                state.info.notes.take(600),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }

                    is UpdateState.Downloading -> {
                        Text(
                            stringResource(R.string.updates_downloading, state.percent),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { state.percent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    is UpdateState.Ready -> Text(
                        stringResource(R.string.updates_available, ""),
                        style = MaterialTheme.typography.titleMedium,
                    )

                    UpdateState.Checking -> Text(
                        stringResource(R.string.updates_checking),
                        style = MaterialTheme.typography.titleMedium,
                    )

                    UpdateState.UpToDate -> Text(
                        stringResource(R.string.updates_current),
                        style = MaterialTheme.typography.titleMedium,
                    )

                    UpdateState.Failed -> Text(
                        stringResource(R.string.updates_error),
                        style = MaterialTheme.typography.titleMedium,
                        color = ColorWarning,
                    )

                    UpdateState.Idle -> Text(
                        stringResource(R.string.updates_check),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                val action = when (state) {
                    is UpdateState.Available -> stringResource(R.string.updates_download) to { onDownload(state.info) }
                    is UpdateState.Ready -> stringResource(R.string.updates_install) to { onInstall(state.apk) }
                    UpdateState.Checking, is UpdateState.Downloading -> null
                    else -> stringResource(R.string.updates_check) to onCheck
                }
                if (action != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = action.first,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.clickable(onClick = action.second),
                    )
                }
            }
        }
    }
}
