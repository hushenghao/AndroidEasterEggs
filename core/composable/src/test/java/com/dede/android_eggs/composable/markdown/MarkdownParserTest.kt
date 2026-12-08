package com.dede.android_eggs.composable.markdown

import org.junit.Assert.assertEquals
import org.junit.Test

class MarkdownParserTest {

    @Test
    fun `empty and blank input returns empty list`() {
        assertEquals(emptyList<MarkdownBlock>(), MarkdownParser.parse(""))
        assertEquals(emptyList<MarkdownBlock>(), MarkdownParser.parse("   \n\t\r\n  "))
    }

    @Test
    fun `normalizes CRLF and CR line endings`() {
        val md = "# Title\r\n\r\nLine 1\rLine 2\r\n"
        val blocks = MarkdownParser.parse(md)
        assertEquals(
            listOf(
                MarkdownBlock.Heading(1, listOf(MarkdownInline.Text("Title"))),
                MarkdownBlock.Paragraph(listOf(MarkdownInline.Text("Line 1 Line 2"))),
            ),
            blocks,
        )
    }

    @Test
    fun `parses headings 1 to 6 and strips optional trailing hashes`() {
        val md = """
            # H1
            ## H2 ##
            ### H3 ### 
            #### H4#
            ##### H5
            ###### H6
            ####### NotHeading
            #NoSpace
        """.trimIndent()

        val blocks = MarkdownParser.parse(md)
        assertEquals(
            listOf(
                MarkdownBlock.Heading(1, listOf(MarkdownInline.Text("H1"))),
                MarkdownBlock.Heading(2, listOf(MarkdownInline.Text("H2"))),
                MarkdownBlock.Heading(3, listOf(MarkdownInline.Text("H3"))),
                MarkdownBlock.Heading(4, listOf(MarkdownInline.Text("H4#"))),
                MarkdownBlock.Heading(5, listOf(MarkdownInline.Text("H5"))),
                MarkdownBlock.Heading(6, listOf(MarkdownInline.Text("H6"))),
                MarkdownBlock.Paragraph(
                    listOf(MarkdownInline.Text("####### NotHeading #NoSpace"))
                ),
            ),
            blocks,
        )
    }

    @Test
    fun `parses fenced code blocks with language, without language, and unclosed`() {
        val md = """
            ```kotlin
            val x = **not bold**
            #123
            ```

            ```
            plain code
            ```

            ```sh
            echo "unclosed"
        """.trimIndent()

        val blocks = MarkdownParser.parse(md) { id -> "https://example.com/issues/$id" }
        assertEquals(
            listOf(
                MarkdownBlock.CodeBlock(
                    code = "val x = **not bold**\n#123",
                    language = "kotlin",
                ),
                MarkdownBlock.CodeBlock(
                    code = "plain code",
                    language = null,
                ),
                MarkdownBlock.CodeBlock(
                    code = "echo \"unclosed\"",
                    language = "sh",
                ),
            ),
            blocks,
        )
    }

    @Test
    fun `parses horizontal rules`() {
        val md = """
            ---
            ***
            ___
            * * *
            -----
            --
        """.trimIndent()

        val blocks = MarkdownParser.parse(md)
        assertEquals(
            listOf(
                MarkdownBlock.HorizontalRule,
                MarkdownBlock.HorizontalRule,
                MarkdownBlock.HorizontalRule,
                MarkdownBlock.HorizontalRule,
                MarkdownBlock.HorizontalRule,
                MarkdownBlock.Paragraph(listOf(MarkdownInline.Text("--"))),
            ),
            blocks,
        )
    }

    @Test
    fun `merges consecutive block quote lines`() {
        val md = """
            > First line
            > Second **bold** line

            > Separate quote
        """.trimIndent()

        val blocks = MarkdownParser.parse(md)
        assertEquals(
            listOf(
                MarkdownBlock.BlockQuote(
                    listOf(
                        MarkdownInline.Text("First line Second "),
                        MarkdownInline.Bold(listOf(MarkdownInline.Text("bold"))),
                        MarkdownInline.Text(" line"),
                    )
                ),
                MarkdownBlock.BlockQuote(
                    listOf(MarkdownInline.Text("Separate quote"))
                ),
            ),
            blocks,
        )
    }

    @Test
    fun `parses bullet lists with indent levels`() {
        val md = """
            - Item 1
            * Item 2
              + Nested 1
                - Nested 2
        """.trimIndent()

        val blocks = MarkdownParser.parse(md)
        assertEquals(
            listOf(
                MarkdownBlock.BulletList(
                    listOf(
                        BulletListItem(listOf(MarkdownInline.Text("Item 1")), indentLevel = 0),
                        BulletListItem(listOf(MarkdownInline.Text("Item 2")), indentLevel = 0),
                        BulletListItem(listOf(MarkdownInline.Text("Nested 1")), indentLevel = 1),
                        BulletListItem(listOf(MarkdownInline.Text("Nested 2")), indentLevel = 2),
                    )
                )
            ),
            blocks,
        )
    }

    @Test
    fun `parses ordered lists with numbers and indent levels`() {
        val md = """
            1. First
            2. Second
              10. Nested tenth
        """.trimIndent()

        val blocks = MarkdownParser.parse(md)
        assertEquals(
            listOf(
                MarkdownBlock.OrderedList(
                    listOf(
                        OrderedListItem(1, listOf(MarkdownInline.Text("First")), indentLevel = 0),
                        OrderedListItem(2, listOf(MarkdownInline.Text("Second")), indentLevel = 0),
                        OrderedListItem(10, listOf(MarkdownInline.Text("Nested tenth")), indentLevel = 1),
                    )
                )
            ),
            blocks,
        )
    }

    @Test
    fun `paragraph merges plain lines and breaks on block start`() {
        val md = """
            First line
            second line
            # Heading breaks paragraph
            - Bullet breaks paragraph
        """.trimIndent()

        val blocks = MarkdownParser.parse(md)
        assertEquals(
            listOf(
                MarkdownBlock.Paragraph(listOf(MarkdownInline.Text("First line second line"))),
                MarkdownBlock.Heading(1, listOf(MarkdownInline.Text("Heading breaks paragraph"))),
                MarkdownBlock.BulletList(
                    listOf(BulletListItem(listOf(MarkdownInline.Text("Bullet breaks paragraph"))))
                ),
            ),
            blocks,
        )
    }

    @Test
    fun `parses emphasis, strikethrough, and word-internal underscores`() {
        val md = "***both*** **bold** __also bold__ *italic* _also italic_ ~~strike~~ foo_bar_baz (_ok_)"
        val blocks = MarkdownParser.parse(md)
        val paragraph = blocks.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.BoldItalic(listOf(MarkdownInline.Text("both"))),
                MarkdownInline.Text(" "),
                MarkdownInline.Bold(listOf(MarkdownInline.Text("bold"))),
                MarkdownInline.Text(" "),
                MarkdownInline.Bold(listOf(MarkdownInline.Text("also bold"))),
                MarkdownInline.Text(" "),
                MarkdownInline.Italic(listOf(MarkdownInline.Text("italic"))),
                MarkdownInline.Text(" "),
                MarkdownInline.Italic(listOf(MarkdownInline.Text("also italic"))),
                MarkdownInline.Text(" "),
                MarkdownInline.Strikethrough(listOf(MarkdownInline.Text("strike"))),
                MarkdownInline.Text(" foo_bar_baz ("),
                MarkdownInline.Italic(listOf(MarkdownInline.Text("ok"))),
                MarkdownInline.Text(")"),
            ),
            paragraph.inlines,
        )
    }

    @Test
    fun `handles unclosed emphasis and backslash escapes`() {
        val md = """\*not italic\* \_not\_ \[not link\] \`not code\` \\ \#123 \~\~not strike\~\~ *unclosed **also unclosed"""
        val blocks = MarkdownParser.parse(md) { id -> "https://example.com/$id" }
        val paragraph = blocks.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Text(
                    "*not italic* _not_ [not link] `not code` \\ #123 ~~not strike~~ *unclosed **also unclosed"
                )
            ),
            paragraph.inlines,
        )
    }

    @Test
    fun `parses inline code without nested inline parsing`() {
        val md = "Use `**not bold** and #123` or ``code with ` tick`` or `unclosed"
        val blocks = MarkdownParser.parse(md) { id -> "https://example.com/$id" }
        val paragraph = blocks.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Text("Use "),
                MarkdownInline.InlineCode("**not bold** and #123"),
                MarkdownInline.Text(" or "),
                MarkdownInline.InlineCode("code with ` tick"),
                MarkdownInline.Text(" or `unclosed"),
            ),
            paragraph.inlines,
        )
    }

    @Test
    fun `parses markdown links and skips issueUrlProvider inside explicit links`() {
        val md = "[**Bold** `code` #1012](https://github.com/hushenghao/AndroidEasterEggs/issues/1012) and [wiki](https://en.wikipedia.org/wiki/Foo_(bar))"
        val blocks = MarkdownParser.parse(md) { id -> "https://should-not-be-used/$id" }
        val paragraph = blocks.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Link(
                    label = listOf(
                        MarkdownInline.Bold(listOf(MarkdownInline.Text("Bold"))),
                        MarkdownInline.Text(" "),
                        MarkdownInline.InlineCode("code"),
                        MarkdownInline.Text(" #1012"),
                    ),
                    url = "https://github.com/hushenghao/AndroidEasterEggs/issues/1012",
                ),
                MarkdownInline.Text(" and "),
                MarkdownInline.Link(
                    label = listOf(MarkdownInline.Text("wiki")),
                    url = "https://en.wikipedia.org/wiki/Foo_(bar)",
                ),
            ),
            paragraph.inlines,
        )
    }

    @Test
    fun `auto-links bare urls and trims trailing punctuation`() {
        val md = "Visit https://example.com/path, or (http://example.org/test_(1)). [https://a.b/c]."
        val blocks = MarkdownParser.parse(md)
        val paragraph = blocks.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Text("Visit "),
                MarkdownInline.Link(
                    label = listOf(MarkdownInline.Text("https://example.com/path")),
                    url = "https://example.com/path",
                ),
                MarkdownInline.Text(", or ("),
                MarkdownInline.Link(
                    label = listOf(MarkdownInline.Text("http://example.org/test_(1)")),
                    url = "http://example.org/test_(1)",
                ),
                MarkdownInline.Text("). ["),
                MarkdownInline.Link(
                    label = listOf(MarkdownInline.Text("https://a.b/c")),
                    url = "https://a.b/c",
                ),
                MarkdownInline.Text("]."),
            ),
            paragraph.inlines,
        )
    }

    @Test
    fun `auto-links bare issue references only when valid and provider is present`() {
        val md = "Fix #123 and (#456). Skip foo#789, &#123;, #12ab, `#999`, [#100](https://x.com/100)."
        val withoutProvider = MarkdownParser.parse(md)
        val withoutParagraph = withoutProvider.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Text("Fix #123 and (#456). Skip foo#789, &#123;, #12ab, "),
                MarkdownInline.InlineCode("#999"),
                MarkdownInline.Text(", "),
                MarkdownInline.Link(listOf(MarkdownInline.Text("#100")), "https://x.com/100"),
                MarkdownInline.Text("."),
            ),
            withoutParagraph.inlines,
        )

        val withProvider = MarkdownParser.parse(md) { id -> "https://github.com/org/repo/issues/$id" }
        val withParagraph = withProvider.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Text("Fix "),
                MarkdownInline.Link(
                    label = listOf(MarkdownInline.Text("#123")),
                    url = "https://github.com/org/repo/issues/123",
                ),
                MarkdownInline.Text(" and ("),
                MarkdownInline.Link(
                    label = listOf(MarkdownInline.Text("#456")),
                    url = "https://github.com/org/repo/issues/456",
                ),
                MarkdownInline.Text("). Skip foo#789, &#123;, #12ab, "),
                MarkdownInline.InlineCode("#999"),
                MarkdownInline.Text(", "),
                MarkdownInline.Link(listOf(MarkdownInline.Text("#100")), "https://x.com/100"),
                MarkdownInline.Text("."),
            ),
            withParagraph.inlines,
        )
    }

    @Test
    fun `parses realistic changelog snippet`() {
        val md = """
            ### v5.8.0 (2026-12-08)

            - Add custom egg maker with icons, effects, and backgrounds [#1012](https://github.com/hushenghao/AndroidEasterEggs/issues/1012)
            - Fix `#1053` hex input in color picker #1053
        """.trimIndent()

        val blocks = MarkdownParser.parse(md) { id ->
            "https://github.com/hushenghao/AndroidEasterEggs/issues/$id"
        }

        assertEquals(
            listOf(
                MarkdownBlock.Heading(3, listOf(MarkdownInline.Text("v5.8.0 (2026-12-08)"))),
                MarkdownBlock.BulletList(
                    listOf(
                        BulletListItem(
                            inlines = listOf(
                                MarkdownInline.Text(
                                    "Add custom egg maker with icons, effects, and backgrounds "
                                ),
                                MarkdownInline.Link(
                                    label = listOf(MarkdownInline.Text("#1012")),
                                    url = "https://github.com/hushenghao/AndroidEasterEggs/issues/1012",
                                ),
                            ),
                            indentLevel = 0,
                        ),
                        BulletListItem(
                            inlines = listOf(
                                MarkdownInline.Text("Fix "),
                                MarkdownInline.InlineCode("#1053"),
                                MarkdownInline.Text(" hex input in color picker "),
                                MarkdownInline.Link(
                                    label = listOf(MarkdownInline.Text("#1053")),
                                    url = "https://github.com/hushenghao/AndroidEasterEggs/issues/1053",
                                ),
                            ),
                            indentLevel = 0,
                        ),
                    )
                ),
            ),
            blocks,
        )
    }

    @Test
    fun `falls back to parsed label for non-http links`() {
        val md = "[note](#section) [doc](docs/a.md) [xss](javascript:alert(1)) [**bold**](#sec)"
        val blocks = MarkdownParser.parse(md)
        val paragraph = blocks.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Text("note"),
                MarkdownInline.Text(" "),
                MarkdownInline.Text("doc"),
                MarkdownInline.Text(" "),
                MarkdownInline.Text("xss"),
                MarkdownInline.Text(" "),
                MarkdownInline.Bold(listOf(MarkdownInline.Text("bold"))),
            ),
            paragraph.inlines,
        )
    }

    @Test
    fun `parses image syntax and nested badge links`() {
        val md = "![alt](https://example.com/img.png) ![](https://example.com/empty.png)[![badge](https://img.shields.io/badge)](https://example.com)"
        val blocks = MarkdownParser.parse(md)
        val paragraph = blocks.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Text("alt "),
                MarkdownInline.Link(
                    label = listOf(MarkdownInline.Text("badge")),
                    url = "https://example.com",
                ),
            ),
            paragraph.inlines,
        )
    }

    @Test
    fun `skips empty blockquotes`() {
        val md = """
            >
            >   
            >
        """.trimIndent()
        assertEquals(emptyList<MarkdownBlock>(), MarkdownParser.parse(md))
    }

    @Test
    fun `parses compound emphasis closing boundary`() {
        val md = "**bold *italic***"
        val blocks = MarkdownParser.parse(md)
        val paragraph = blocks.single() as MarkdownBlock.Paragraph
        assertEquals(
            listOf(
                MarkdownInline.Bold(
                    listOf(
                        MarkdownInline.Text("bold "),
                        MarkdownInline.Italic(listOf(MarkdownInline.Text("italic"))),
                    )
                )
            ),
            paragraph.inlines,
        )
    }

    @Test
    fun `caps inline recursion depth safely`() {
        val md = "**a ".repeat(12) + "core" + "**".repeat(12)
        val blocks = MarkdownParser.parse(md)
        val paragraph = blocks.single() as MarkdownBlock.Paragraph

        var current: List<MarkdownInline> = paragraph.inlines
        var depth = 0
        while (true) {
            val bold = current.filterIsInstance<MarkdownInline.Bold>().firstOrNull() ?: break
            depth++
            current = bold.children
        }
        assertEquals(8, depth)
    }
}
