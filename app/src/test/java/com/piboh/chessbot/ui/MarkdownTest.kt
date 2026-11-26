package com.piboh.chessbot.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownTest {

    @Test
    fun readsHeadingsListsAndCode() {
        val blocks = parseMarkdown(
            """
            # Title
            Some **bold** text.

            ## Section
            - first
            - second
            1. one
            2. two

            ```bash
            adb devices
            ```
            """.trimIndent(),
        )
        assertTrue(blocks.any { it is MdBlock.Heading && it.level == 1 && it.text == "Title" })
        assertTrue(blocks.any { it is MdBlock.Heading && it.level == 2 })
        assertEquals(4, blocks.count { it is MdBlock.Bullet })
        val code = blocks.filterIsInstance<MdBlock.Code>().single()
        assertEquals("bash", code.language)
        assertEquals(listOf("adb devices"), code.lines)
    }

    @Test
    fun readsATableAndQuotes() {
        val blocks = parseMarkdown(
            """
            | A | B |
            | --- | --- |
            | 1 | 2 |

            > quoted line
            """.trimIndent(),
        )
        val table = blocks.filterIsInstance<MdBlock.Table>().single()
        assertEquals(listOf("A", "B"), table.header)
        assertEquals(listOf(listOf("1", "2")), table.rows)
        assertEquals("quoted line", blocks.filterIsInstance<MdBlock.Quote>().single().text)
    }

    @Test
    fun htmlInTheSourceBecomesMarkdown() {
        // Anchors, breaks and inline HTML can appear in a translated page.
        val html = "<a id=\"need\"></a>Text<br>more <b>bold</b> <a href=\"https://x.y\">link</a>"
        val converted = preprocessHtml(html)
        assertTrue(converted.contains("Text"))
        assertTrue(converted.contains("**bold**"))
        assertTrue(converted.contains("[link](https://x.y)"))
        assertTrue(converted.contains("\n"))
        assertTrue("no raw tag may survive", !converted.contains("<"))
    }

    @Test
    fun aBrokenDocumentStillParses() {
        // An unclosed fence swallows the rest instead of failing: the page still shows its code.
        val blocks = parseMarkdown("Text\n```\nunclosed code\nstill code\n")
        assertTrue(blocks.any { it is MdBlock.Paragraph })
        assertEquals(listOf("unclosed code", "still code"), blocks.filterIsInstance<MdBlock.Code>().single().lines)
    }

    @Test
    fun headingsInsideCodeAreNotHeadings() {
        val blocks = parseMarkdown("```\n# not a title\n```\n")
        assertTrue(blocks.none { it is MdBlock.Heading })
    }
}
