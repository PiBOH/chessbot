package com.piboh.chessbot.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.piboh.chessbot.R

/** The adb guide, kept out of the menus: it opens when the logo on the About screen is tapped. */
@Composable
fun DocsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val guide = remember {
        val language = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            .substringBefore('-')
            .ifEmpty { context.resources.configuration.locales[0].language }
        val id = context.resources.getIdentifier("adb_$language", "raw", context.packageName)
            .takeIf { it != 0 } ?: R.raw.adb_en
        context.resources.openRawResource(id).bufferedReader().use { it.readText() }
    }
    ScreenScaffold(stringResource(R.string.docs_title), onBack) {
        MarkdownBody(guide)
    }
}
