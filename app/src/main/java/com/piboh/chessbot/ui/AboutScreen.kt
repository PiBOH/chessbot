package com.piboh.chessbot.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.piboh.chessbot.BuildConfig
import com.piboh.chessbot.R

@Composable
fun AboutScreen(
    onOpenRepository: () -> Unit,
    onOpenLicense: () -> Unit,
    onOpenDocs: () -> Unit,
    onBack: () -> Unit,
) {
    ScreenScaffold(stringResource(R.string.about_title), onBack) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = null,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(26.dp))
                    // Undocumented on purpose: the guide lives behind the logo.
                    .clickable(onClick = onOpenDocs),
            )
            Spacer(Modifier.height(14.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Spacer(Modifier.height(22.dp))
        }

        SettingsCard {
            ActionRow(
                title = stringResource(R.string.about_version),
                value = BuildConfig.VERSION_NAME,
                onClick = {},
            )
            RowDivider()
            ActionRow(
                title = stringResource(R.string.about_author),
                value = "PiBOH",
                onClick = onOpenRepository,
            )
            RowDivider()
            ActionRow(
                title = stringResource(R.string.about_license),
                value = "MIT",
                onClick = onOpenLicense,
            )
            RowDivider()
            ActionRow(
                title = stringResource(R.string.about_repository),
                description = "github.com/PiBOH/chessbot",
                onClick = onOpenRepository,
            )
        }

        SectionLabel(stringResource(R.string.about_local))
        Text(
            stringResource(R.string.about_local_desc),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(start = 6.dp, end = 6.dp),
        )
    }
}
