package com.piboh.chessbot.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.piboh.chessbot.R

@Composable
fun LicenseScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val license = remember {
        context.resources.openRawResource(R.raw.license).bufferedReader().use { it.readText() }
    }
    ScreenScaffold(stringResource(R.string.about_license), onBack) {
        SettingsCard {
            Text(
                text = license.trim(),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}
