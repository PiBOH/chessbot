package com.piboh.chessbot.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp

/**
 * Renders the guides that ship with the app. Covers what the `docs/` files actually use — headings,
 * paragraphs, bullet and numbered lists, fenced code, quotes, rules, tables — plus the inline
 * Markdown (`**bold**`, `*italic*`, `` `code` ``, `[link](url)`, `~~strike~~`) and the handful of HTML
 * tags that may end up in a translated page (`<b>`, `<i>`, `<code>`, `<a href>`, `<img>`, `<br>`, and
 * anchors such as `<a id="x"></a>`, which are dropped).
 */
@Composable
fun MarkdownBody(markdown: String, modifier: Modifier = Modifier) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }
    val colors = MarkdownColors(
        primary = MaterialTheme.colorScheme.primary,
        onVariant = MaterialTheme.colorScheme.onSurfaceVariant,
        codeBackground = MaterialTheme.colorScheme.surfaceContainerHighest,
        quoteColor = MaterialTheme.colorScheme.outline,
        link = MaterialTheme.colorScheme.primary,
    )
    SelectionContainer {
        Column(modifier) {
            blocks.forEach { block -> BlockView(block, colors) }
        }
    }
}

private data class MarkdownColors(
    val primary: Color,
    val onVariant: Color,
    val codeBackground: Color,
    val quoteColor: Color,
    val link: Color,
)

internal sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class Bullet(val depth: Int, val text: String, val ordered: Boolean = false, val number: Int = 0) : MdBlock
    data class Code(val language: String, val lines: List<String>) : MdBlock
    data class Quote(val text: String) : MdBlock
    data object Rule : MdBlock
    data class Table(val header: List<String>?, val rows: List<List<String>>) : MdBlock
    data object Gap : MdBlock
}

@Composable
private fun BlockView(block: MdBlock, colors: MarkdownColors) {
    when (block) {
        is MdBlock.Heading -> Text(
            remember(block.text, colors) { inline(block.text, colors) },
            style = when (block.level) {
                1 -> MaterialTheme.typography.headlineSmall
                2 -> MaterialTheme.typography.titleLarge
                else -> MaterialTheme.typography.titleMedium
            },
            color = if (block.level >= 2) colors.primary else Color.Unspecified,
            modifier = Modifier.padding(top = if (block.level == 1) 0.dp else 18.dp, bottom = 6.dp),
        )

        is MdBlock.Paragraph -> Text(
            remember(block.text, colors) { inline(block.text, colors) },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        )

        is MdBlock.Bullet -> Row(
            Modifier
                .fillMaxWidth()
                .padding(start = (block.depth * 16).dp, top = 2.dp, bottom = 2.dp),
        ) {
            Text(
                if (block.ordered) "${block.number}." else "•",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onVariant,
                modifier = Modifier.width(20.dp),
            )
            Text(
                remember(block.text, colors) { inline(block.text, colors) },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
        }

        is MdBlock.Code -> Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(colors.codeBackground)
                .padding(12.dp)
                .horizontalScroll(rememberScrollState()),
        ) {
            if (block.language.isNotBlank()) {
                Text(
                    block.language,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            block.lines.forEach {
                Text(it, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            }
        }

        is MdBlock.Quote -> Row(
            Modifier.fillMaxWidth().padding(vertical = 6.dp),
        ) {
            Column(
                Modifier
                    .width(3.dp)
                    .height(20.dp)
                    .background(colors.quoteColor),
            ) {}
            Spacer(Modifier.width(10.dp))
            Text(
                remember(block.text, colors) { inline(block.text, colors) },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onVariant,
                modifier = Modifier.weight(1f),
            )
        }

        MdBlock.Rule -> Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        ) {}

        is MdBlock.Table -> Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .horizontalScroll(rememberScrollState()),
        ) {
            block.header?.let { header ->
                Row(Modifier.background(colors.codeBackground)) {
                    header.forEach { cell ->
                        Text(
                            remember(cell, colors) { inline(cell, colors) },
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.width(150.dp).padding(8.dp),
                        )
                    }
                }
            }
            block.rows.forEach { row ->
                Row {
                    row.forEach { cell ->
                        Text(
                            remember(cell, colors) { inline(cell, colors) },
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.width(150.dp).padding(8.dp),
                        )
                    }
                }
            }
        }

        MdBlock.Gap -> Spacer(Modifier.height(10.dp))
    }
}

private val orderedPattern = Regex("^(\\s*)(\\d+)[.)]\\s+(.*)$")
private val bulletPattern = Regex("^(\\s*)[-*+]\\s+(.*)$")
private val headingPattern = Regex("^(#{1,6})\\s+(.*)$")
private val rulePattern = Regex("^\\s*([-*_])\\s*\\1\\s*\\1[\\s\\-*_]*$")
private val tableDividerPattern = Regex("^\\s*\\|?[\\s:|-]+\\|[\\s:|-]*$")

/** Turns the Markdown/HTML source into blocks; tolerant of anything it does not understand. */
internal fun parseMarkdown(source: String): List<MdBlock> {
    val out = mutableListOf<MdBlock>()
    val text = source.replace("\r\n", "\n")
    val lines = text.lines()
    var i = 0
    val paragraph = StringBuilder()

    fun flush() {
        val value = paragraph.toString().trim()
        if (value.isNotEmpty()) out += MdBlock.Paragraph(preprocessHtml(value).replace("\n", " "))
        paragraph.setLength(0)
    }

    while (i < lines.size) {
        val raw = lines[i]
        val line = raw.trimEnd()

        if (line.trimStart().startsWith("```")) {
            flush()
            val language = line.trim().removePrefix("```").trim()
            val body = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trimStart().startsWith("```")) {
                body += lines[i].trimEnd()
                i++
            }
            i++ // closing fence
            body.dropLastWhile { it.isBlank() }.let { out += MdBlock.Code(language, it) }
            continue
        }

        if (line.isBlank()) {
            flush()
            out += MdBlock.Gap
            i++
            continue
        }

        if (rulePattern.matches(line)) {
            flush()
            out += MdBlock.Rule
            i++
            continue
        }

        val heading = headingPattern.matchEntire(line.trim())
        if (heading != null) {
            flush()
            out += MdBlock.Heading(heading.groupValues[1].length, preprocessHtml(heading.groupValues[2].trim()))
            i++
            continue
        }

        if (line.trimStart().startsWith(">")) {
            flush()
            val quote = StringBuilder()
            while (i < lines.size && lines[i].trimStart().startsWith(">")) {
                quote.append(lines[i].trimStart().removePrefix(">").trim()).append(' ')
                i++
            }
            out += MdBlock.Quote(preprocessHtml(quote.toString().trim()))
            continue
        }

        // A table starts with a pipe row followed by the |---| divider.
        if (line.contains("|") && i + 1 < lines.size && tableDividerPattern.matches(lines[i + 1])) {
            flush()
            val header = splitRow(line)
            i += 2
            val rows = mutableListOf<List<String>>()
            while (i < lines.size && lines[i].contains("|") && lines[i].isNotBlank()) {
                rows += splitRow(lines[i])
                i++
            }
            out += MdBlock.Table(header, rows)
            continue
        }

        val ordered = orderedPattern.matchEntire(line)
        if (ordered != null) {
            flush()
            val depth = ordered.groupValues[1].length / 2
            out += MdBlock.Bullet(
                depth,
                preprocessHtml(ordered.groupValues[3].trim()),
                ordered = true,
                number = ordered.groupValues[2].toInt(),
            )
            i++
            continue
        }

        val bullet = bulletPattern.matchEntire(line)
        if (bullet != null) {
            flush()
            val depth = bullet.groupValues[1].length / 2
            out += MdBlock.Bullet(depth, preprocessHtml(bullet.groupValues[2].trim()))
            i++
            continue
        }

        if (paragraph.isNotEmpty()) paragraph.append(' ')
        paragraph.append(line.trim())
        i++
    }
    flush()
    return out
}

private fun splitRow(line: String): List<String> =
    line.trim().trim('|').split('|').map { it.trim() }

/**
 * Converts the HTML that can appear in a translated page into the equivalent Markdown tokens, and
 * drops everything else, so no raw tag reaches the screen.
 */
internal fun preprocessHtml(input: String): String {
    var text = input
    text = Regex("<a\\b[^>]*href=[\"']([^\"']+)[\"'][^>]*>(.*?)</a>", RegexOption.IGNORE_CASE)
        .replace(text) { "[" + it.groupValues[2] + "](" + it.groupValues[1] + ")" }
    text = Regex("<img\\b[^>]*src=[\"']([^\"']+)[\"'][^>]*alt=[\"']([^\"']*)[\"'][^>]*>", RegexOption.IGNORE_CASE)
        .replace(text) { "![" + it.groupValues[2] + "](" + it.groupValues[1] + ")" }
    text = Regex("</?(b|strong)>", RegexOption.IGNORE_CASE).replace(text) { "**" }
    text = Regex("</?(i|em)>", RegexOption.IGNORE_CASE).replace(text) { "_" }
    text = Regex("</?(code|kbd)>", RegexOption.IGNORE_CASE).replace(text) { "`" }
    text = Regex("(?i)<br\\s*/?>").replace(text) { "\n" }
    // Any remaining tag (anchors with an id, spans, divs, comments) is formatting-free noise.
    text = Regex("<!--.*?-->").replace(text) { "" }
    text = Regex("<[^>]+>").replace(text) { "" }
    return text
}

private fun inline(source: String, colors: MarkdownColors): AnnotatedString = buildAnnotatedString {
    var i = 0
    var bold = false
    var italic = false
    val code = SpanStyle(
        fontFamily = FontFamily.Monospace,
        background = colors.codeBackground,
    )
    val linkStyle = SpanStyle(color = colors.link, textDecoration = TextDecoration.Underline)

    fun toggleBold() {
        bold = !bold
        if (bold) pushStyle(SpanStyle(fontWeight = FontWeight.Bold)) else pop()
    }

    fun toggleItalic() {
        italic = !italic
        if (italic) pushStyle(SpanStyle(fontStyle = FontStyle.Italic)) else pop()
    }

    while (i < source.length) {
        when {
            source.startsWith("**", i) || source.startsWith("__", i) -> {
                toggleBold()
                i += 2
            }

            source.startsWith("~~", i) -> {
                val close = source.indexOf("~~", i + 2)
                if (close > 0) {
                    withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                        append(source.substring(i + 2, close))
                    }
                    i = close + 2
                } else {
                    append("~~")
                    i += 2
                }
            }

            source[i] == '*' || source[i] == '_' -> {
                toggleItalic()
                i++
            }

            source[i] == '`' -> {
                val close = source.indexOf('`', i + 1)
                if (close > 0) {
                    withStyle(code) { append(source.substring(i + 1, close)) }
                    i = close + 1
                } else {
                    append('`')
                    i++
                }
            }

            source.startsWith("![", i) -> {
                val end = source.indexOf(')', i)
                val label = source.indexOf(']', i)
                if (end > 0 && label in (i + 2) until end) {
                    append(source.substring(i + 2, label)) // the image cannot load: keep its alt text
                    i = end + 1
                } else {
                    append("![")
                    i += 2
                }
            }

            source[i] == '[' -> {
                val label = source.indexOf(']', i)
                val urlEnd = if (label > 0) source.indexOf(')', label + 1) else -1
                if (label > 0 && urlEnd > 0 && source.getOrNull(label + 1) == '(') {
                    val labelText = source.substring(i + 1, label)
                    val url = source.substring(label + 2, urlEnd).substringBefore(' ')
                    if (url.isNotBlank()) {
                        withLink(
                            LinkAnnotation.Url(
                                url = url,
                                styles = TextLinkStyles(style = linkStyle),
                            ),
                        ) { append(labelText) }
                    } else {
                        append(labelText)
                    }
                    i = urlEnd + 1
                } else {
                    append('[')
                    i++
                }
            }

            else -> {
                append(source[i])
                i++
            }
        }
    }
}

private inline fun AnnotatedString.Builder.withStyle(style: SpanStyle, block: AnnotatedString.Builder.() -> Unit) {
    pushStyle(style)
    block()
    pop()
}
