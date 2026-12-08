package com.dede.android_eggs.composable.markdown

sealed interface MarkdownBlock {
    data class Heading(val level: Int, val inlines: List<MarkdownInline>) : MarkdownBlock
    data class Paragraph(val inlines: List<MarkdownInline>) : MarkdownBlock
    data class BulletList(val items: List<BulletListItem>) : MarkdownBlock
    data class OrderedList(val items: List<OrderedListItem>) : MarkdownBlock
    data class BlockQuote(val inlines: List<MarkdownInline>) : MarkdownBlock
    data class CodeBlock(val code: String, val language: String? = null) : MarkdownBlock
    data object HorizontalRule : MarkdownBlock
}

data class BulletListItem(
    val inlines: List<MarkdownInline>,
    val indentLevel: Int = 0,
)

data class OrderedListItem(
    val number: Int,
    val inlines: List<MarkdownInline>,
    val indentLevel: Int = 0,
)

sealed interface MarkdownInline {
    data class Text(val text: String) : MarkdownInline
    data class Bold(val children: List<MarkdownInline>) : MarkdownInline
    data class Italic(val children: List<MarkdownInline>) : MarkdownInline
    data class BoldItalic(val children: List<MarkdownInline>) : MarkdownInline
    data class Strikethrough(val children: List<MarkdownInline>) : MarkdownInline
    data class InlineCode(val code: String) : MarkdownInline
    data class Link(val label: List<MarkdownInline>, val url: String) : MarkdownInline
}

object MarkdownParser {

    private const val ESCAPABLE_CHARS = "*_[]`\\#~()!>+.-"
    private const val MAX_INLINE_DEPTH = 8

    /**
     * Parses Markdown text into a list of block elements.
     *
     * @param markdown Raw Markdown input (LF or CRLF).
     * @param issueUrlProvider Optional mapper turning bare GitHub issue references
     *   (e.g. "#123") into a URL; skipped when already inside an explicit Markdown link
     *   such as "[#123](https://...)" or inline code.
     */
    fun parse(
        markdown: String,
        issueUrlProvider: ((issueId: String) -> String)? = null,
    ): List<MarkdownBlock> {
        val normalized = markdown.replace("\r\n", "\n").replace('\r', '\n')
        if (normalized.isBlank()) {
            return emptyList()
        }

        val lines = normalized.split('\n')
        val blocks = mutableListOf<MarkdownBlock>()
        var index = 0

        while (index < lines.size) {
            val line = lines[index]
            if (line.isBlank()) {
                index++
                continue
            }

            val fence = matchFenceStart(line)
            if (fence != null) {
                val codeLines = mutableListOf<String>()
                index++
                while (index < lines.size && !isFenceEnd(lines[index], fence.fenceLength)) {
                    codeLines.add(lines[index])
                    index++
                }
                if (index < lines.size) {
                    index++
                }
                blocks.add(MarkdownBlock.CodeBlock(codeLines.joinToString("\n"), fence.language))
                continue
            }

            if (isHorizontalRule(line)) {
                blocks.add(MarkdownBlock.HorizontalRule)
                index++
                continue
            }

            val heading = matchHeading(line)
            if (heading != null) {
                blocks.add(
                    MarkdownBlock.Heading(
                        level = heading.level,
                        inlines = parseInlines(heading.content, issueUrlProvider),
                    )
                )
                index++
                continue
            }

            if (isBlockQuoteLine(line)) {
                val quoteLines = mutableListOf<String>()
                while (index < lines.size && isBlockQuoteLine(lines[index])) {
                    val content = stripBlockQuotePrefix(lines[index])
                    if (content.isNotBlank()) {
                        quoteLines.add(content.trim())
                    }
                    index++
                }
                if (quoteLines.isNotEmpty()) {
                    blocks.add(
                        MarkdownBlock.BlockQuote(
                            inlines = parseInlines(quoteLines.joinToString(" "), issueUrlProvider),
                        )
                    )
                }
                continue
            }

            if (matchBulletItem(line) != null) {
                val items = mutableListOf<BulletListItem>()
                while (index < lines.size) {
                    val match = matchBulletItem(lines[index]) ?: break
                    items.add(
                        BulletListItem(
                            inlines = parseInlines(match.content, issueUrlProvider),
                            indentLevel = match.indentLevel,
                        )
                    )
                    index++
                }
                blocks.add(MarkdownBlock.BulletList(items))
                continue
            }

            if (matchOrderedItem(line) != null) {
                val items = mutableListOf<OrderedListItem>()
                while (index < lines.size) {
                    val match = matchOrderedItem(lines[index]) ?: break
                    items.add(
                        OrderedListItem(
                            number = match.number,
                            inlines = parseInlines(match.content, issueUrlProvider),
                            indentLevel = match.indentLevel,
                        )
                    )
                    index++
                }
                blocks.add(MarkdownBlock.OrderedList(items))
                continue
            }

            val paragraphLines = mutableListOf<String>()
            while (index < lines.size) {
                val current = lines[index]
                if (current.isBlank() || isBlockStart(current)) {
                    break
                }
                paragraphLines.add(current.trim())
                index++
            }
            if (paragraphLines.isNotEmpty()) {
                blocks.add(
                    MarkdownBlock.Paragraph(
                        inlines = parseInlines(paragraphLines.joinToString(" "), issueUrlProvider),
                    )
                )
            }
        }

        return blocks
    }

    private data class FenceMatch(val fenceLength: Int, val language: String?)
    private data class HeadingMatch(val level: Int, val content: String)
    private data class BulletMatch(val indentLevel: Int, val content: String)
    private data class OrderedMatch(val number: Int, val indentLevel: Int, val content: String)

    private fun isBlockStart(line: String): Boolean {
        return matchFenceStart(line) != null ||
            isHorizontalRule(line) ||
            matchHeading(line) != null ||
            isBlockQuoteLine(line) ||
            matchBulletItem(line) != null ||
            matchOrderedItem(line) != null
    }

    private fun matchFenceStart(line: String): FenceMatch? {
        val leadingSpaces = countLeadingSpaces(line)
        if (leadingSpaces > 3) {
            return null
        }
        val trimmed = line.substring(leadingSpaces)
        if (!trimmed.startsWith("```")) {
            return null
        }
        val fenceLength = trimmed.takeWhile { it == '`' }.length
        val language = trimmed.substring(fenceLength).trim().ifEmpty { null }
        return FenceMatch(fenceLength, language)
    }

    private fun isFenceEnd(line: String, minFenceLength: Int): Boolean {
        val leadingSpaces = countLeadingSpaces(line)
        if (leadingSpaces > 3) {
            return false
        }
        val trimmed = line.substring(leadingSpaces)
        val backticks = trimmed.takeWhile { it == '`' }.length
        return backticks >= minFenceLength && trimmed.substring(backticks).isBlank()
    }

    private fun isHorizontalRule(line: String): Boolean {
        val leadingSpaces = countLeadingSpaces(line)
        if (leadingSpaces > 3) {
            return false
        }
        val compact = line.filter { it != ' ' && it != '\t' }
        if (compact.length < 3) {
            return false
        }
        val first = compact[0]
        return (first == '-' || first == '*' || first == '_') && compact.all { it == first }
    }

    private fun matchHeading(line: String): HeadingMatch? {
        val leadingSpaces = countLeadingSpaces(line)
        if (leadingSpaces > 3) {
            return null
        }
        val trimmed = line.substring(leadingSpaces)
        val level = trimmed.takeWhile { it == '#' }.length
        if (level !in 1..6) {
            return null
        }
        if (trimmed.length <= level || (trimmed[level] != ' ' && trimmed[level] != '\t')) {
            return null
        }
        var content = trimmed.substring(level + 1).trim()
        if (content.endsWith('#')) {
            val withoutTrailingHashes = content.trimEnd('#')
            if (withoutTrailingHashes.isEmpty()) {
                content = ""
            } else if (withoutTrailingHashes.last().isWhitespace()) {
                content = withoutTrailingHashes.trim()
            }
        }
        return HeadingMatch(level, content)
    }

    private fun isBlockQuoteLine(line: String): Boolean {
        val leadingSpaces = countLeadingSpaces(line)
        return leadingSpaces <= 3 && line.length > leadingSpaces && line[leadingSpaces] == '>'
    }

    private fun stripBlockQuotePrefix(line: String): String {
        val leadingSpaces = countLeadingSpaces(line)
        val afterMarker = line.substring(leadingSpaces + 1)
        return if (afterMarker.startsWith(' ')) {
            afterMarker.substring(1)
        } else {
            afterMarker
        }
    }

    private fun matchBulletItem(line: String): BulletMatch? {
        val leadingSpaces = countLeadingSpaces(line)
        if (line.length <= leadingSpaces + 1) {
            return null
        }
        val marker = line[leadingSpaces]
        if (marker != '-' && marker != '*' && marker != '+') {
            return null
        }
        val next = line[leadingSpaces + 1]
        if (next != ' ' && next != '\t') {
            return null
        }
        return BulletMatch(
            indentLevel = leadingSpaces / 2,
            content = line.substring(leadingSpaces + 2).trim(),
        )
    }

    private fun matchOrderedItem(line: String): OrderedMatch? {
        val leadingSpaces = countLeadingSpaces(line)
        var pos = leadingSpaces
        while (pos < line.length && line[pos].isDigit()) {
            pos++
        }
        if (pos == leadingSpaces || pos + 1 >= line.length) {
            return null
        }
        if (line[pos] != '.' || (line[pos + 1] != ' ' && line[pos + 1] != '\t')) {
            return null
        }
        val number = line.substring(leadingSpaces, pos).toIntOrNull() ?: return null
        return OrderedMatch(
            number = number,
            indentLevel = leadingSpaces / 2,
            content = line.substring(pos + 2).trim(),
        )
    }

    private fun countLeadingSpaces(line: String): Int {
        var count = 0
        while (count < line.length && line[count] == ' ') {
            count++
        }
        return count
    }

    private fun parseInlines(
        text: String,
        issueUrlProvider: ((issueId: String) -> String)?,
        insideLink: Boolean = false,
        depth: Int = 0,
    ): List<MarkdownInline> {
        if (text.isEmpty()) {
            return emptyList()
        }
        if (depth >= MAX_INLINE_DEPTH) {
            return listOf(MarkdownInline.Text(text))
        }

        val result = mutableListOf<MarkdownInline>()
        val textBuffer = StringBuilder()
        var index = 0

        fun flushText() {
            if (textBuffer.isNotEmpty()) {
                result.add(MarkdownInline.Text(textBuffer.toString()))
                textBuffer.clear()
            }
        }

        while (index < text.length) {
            val ch = text[index]

            // Backslash escape
            if (ch == '\\' && index + 1 < text.length && text[index + 1] in ESCAPABLE_CHARS) {
                textBuffer.append(text[index + 1])
                index += 2
                continue
            }

            // Inline code
            if (ch == '`') {
                val tickCount = countRepeated(text, index, '`')
                val closeIndex = findClosingBackticks(text, index + tickCount, tickCount)
                if (closeIndex != -1) {
                    flushText()
                    val code = text.substring(index + tickCount, closeIndex)
                    result.add(MarkdownInline.InlineCode(code))
                    index = closeIndex + tickCount
                    continue
                }
                textBuffer.append(text, index, index + tickCount)
                index += tickCount
                continue
            }

            // Image syntax ![alt](url)
            if (ch == '!' && index + 1 < text.length && text[index + 1] == '[') {
                val linkMatch = matchMarkdownLink(text, index + 1)
                if (linkMatch != null) {
                    if (linkMatch.label.isNotBlank()) {
                        textBuffer.append(linkMatch.label)
                    }
                    index = linkMatch.nextIndex
                    continue
                }
            }

            // Markdown link [label](url)
            if (ch == '[' && !insideLink) {
                val linkMatch = matchMarkdownLink(text, index)
                if (linkMatch != null) {
                    flushText()
                    if (isSupportedUrl(linkMatch.url)) {
                        val labelInlines = parseInlines(
                            text = linkMatch.label,
                            issueUrlProvider = null,
                            insideLink = true,
                            depth = depth + 1,
                        )
                        result.add(MarkdownInline.Link(labelInlines, linkMatch.url))
                    } else {
                        result.addAll(
                            parseInlines(
                                text = linkMatch.label,
                                issueUrlProvider = issueUrlProvider,
                                insideLink = insideLink,
                                depth = depth + 1,
                            )
                        )
                    }
                    index = linkMatch.nextIndex
                    continue
                }
            }

            // Strikethrough ~~...~~
            if (ch == '~' && index + 1 < text.length && text[index + 1] == '~') {
                if (index + 2 < text.length && !text[index + 2].isWhitespace()) {
                    val closeIndex = findClosingDelimiter(text, index + 2, "~~", wordBoundary = false)
                    if (closeIndex != -1 && closeIndex > index + 2) {
                        flushText()
                        val inner = text.substring(index + 2, closeIndex)
                        result.add(
                            MarkdownInline.Strikethrough(
                                parseInlines(inner, issueUrlProvider, insideLink, depth + 1),
                            )
                        )
                        index = closeIndex + 2
                        continue
                    }
                }
            }

            // Asterisk emphasis: ***, **, *
            if (ch == '*') {
                val starMatch = matchEmphasis(text, index, '*', issueUrlProvider, insideLink, depth)
                if (starMatch != null) {
                    flushText()
                    result.add(starMatch.inline)
                    index = starMatch.nextIndex
                    continue
                }
            }

            // Underscore emphasis: __, _
            if (ch == '_') {
                val prevAlnum = index > 0 && text[index - 1].isLetterOrDigit()
                if (!prevAlnum) {
                    val underMatch = matchEmphasis(text, index, '_', issueUrlProvider, insideLink, depth)
                    if (underMatch != null) {
                        flushText()
                        result.add(underMatch.inline)
                        index = underMatch.nextIndex
                        continue
                    }
                }
            }

            // Auto-link bare http:// or https:// URLs
            if (!insideLink && (ch == 'h') && isUrlStart(text, index)) {
                val urlEnd = findUrlEnd(text, index)
                val url = trimUrlTrailingPunctuation(text.substring(index, urlEnd))
                if (url.length > "http://".length) {
                    flushText()
                    result.add(MarkdownInline.Link(listOf(MarkdownInline.Text(url)), url))
                    index += url.length
                    continue
                }
            }

            // Bare GitHub issue reference #123
            if (!insideLink && issueUrlProvider != null && ch == '#') {
                val prev = if (index > 0) text[index - 1] else null
                val validPrev = prev == null || (!prev.isLetterOrDigit() && prev != '&')
                if (validPrev && index + 1 < text.length && text[index + 1].isDigit()) {
                    var digitEnd = index + 1
                    while (digitEnd < text.length && text[digitEnd].isDigit()) {
                        digitEnd++
                    }
                    val followedByLetter = digitEnd < text.length && text[digitEnd].isLetter()
                    if (!followedByLetter) {
                        val issueId = text.substring(index + 1, digitEnd)
                        val url = issueUrlProvider(issueId)
                        flushText()
                        result.add(
                            MarkdownInline.Link(
                                label = listOf(MarkdownInline.Text("#$issueId")),
                                url = url,
                            )
                        )
                        index = digitEnd
                        continue
                    }
                }
            }

            textBuffer.append(ch)
            index++
        }

        flushText()
        return result
    }

    private data class LinkMatch(val label: String, val url: String, val nextIndex: Int)
    private data class EmphasisMatch(val inline: MarkdownInline, val nextIndex: Int)

    private fun matchMarkdownLink(text: String, start: Int): LinkMatch? {
        var pos = start + 1
        var bracketDepth = 1
        while (pos < text.length && bracketDepth > 0) {
            val c = text[pos]
            if (c == '\\' && pos + 1 < text.length) {
                pos += 2
                continue
            }
            if (c == '[') {
                bracketDepth++
            } else if (c == ']') {
                bracketDepth--
                if (bracketDepth == 0) {
                    break
                }
            }
            pos++
        }
        if (bracketDepth != 0 || pos + 1 >= text.length || text[pos + 1] != '(') {
            return null
        }

        val label = text.substring(start + 1, pos)
        val urlStart = pos + 2
        var urlPos = urlStart
        var parenDepth = 1
        while (urlPos < text.length && parenDepth > 0) {
            val c = text[urlPos]
            if (c == '\\' && urlPos + 1 < text.length) {
                urlPos += 2
                continue
            }
            if (c == '(') {
                parenDepth++
            } else if (c == ')') {
                parenDepth--
                if (parenDepth == 0) {
                    break
                }
            }
            urlPos++
        }
        if (parenDepth != 0) {
            return null
        }

        val url = text.substring(urlStart, urlPos).trim()
        if (url.isEmpty()) {
            return null
        }
        return LinkMatch(label = label, url = url, nextIndex = urlPos + 1)
    }

    private fun matchEmphasis(
        text: String,
        start: Int,
        marker: Char,
        issueUrlProvider: ((issueId: String) -> String)?,
        insideLink: Boolean,
        depth: Int,
    ): EmphasisMatch? {
        val runLength = countRepeated(text, start, marker)
        val maxTry = if (marker == '*') minOf(runLength, 3) else minOf(runLength, 2)
        val wordBoundary = marker == '_'

        for (len in maxTry downTo 1) {
            val openEnd = start + len
            if (openEnd >= text.length || text[openEnd].isWhitespace()) {
                continue
            }
            val delimiter = marker.toString().repeat(len)
            val closeIndex = findClosingDelimiter(text, openEnd, delimiter, wordBoundary)
            if (closeIndex != -1 && closeIndex > openEnd) {
                val inner = text.substring(openEnd, closeIndex)
                val children = parseInlines(inner, issueUrlProvider, insideLink, depth + 1)
                val inline = when (len) {
                    3 -> MarkdownInline.BoldItalic(children)
                    2 -> MarkdownInline.Bold(children)
                    else -> MarkdownInline.Italic(children)
                }
                return EmphasisMatch(inline = inline, nextIndex = closeIndex + len)
            }
        }
        return null
    }

    private fun findClosingDelimiter(
        text: String,
        start: Int,
        delimiter: String,
        wordBoundary: Boolean,
    ): Int {
        var pos = start
        val delimChar = delimiter[0]
        val delimLen = delimiter.length
        while (pos <= text.length - delimLen) {
            val c = text[pos]
            if (c == '\\' && pos + 1 < text.length) {
                pos += 2
                continue
            }
            if (c == '`') {
                val ticks = countRepeated(text, pos, '`')
                val closeTicks = findClosingBackticks(text, pos + ticks, ticks)
                if (closeTicks != -1) {
                    pos = closeTicks + ticks
                    continue
                }
            }
            if (c == '[') {
                val link = matchMarkdownLink(text, pos)
                if (link != null) {
                    pos = link.nextIndex
                    continue
                }
            }
            if (c == delimChar) {
                val runLen = countRepeated(text, pos, delimChar)
                val prevNotSpace = pos > start && !text[pos - 1].isWhitespace()
                val afterPos = pos + runLen
                val nextAlnum = wordBoundary && afterPos < text.length && text[afterPos].isLetterOrDigit()
                if (prevNotSpace && !nextAlnum && runLen >= delimLen) {
                    return pos + (runLen - delimLen)
                }
                pos += runLen
                continue
            }
            pos++
        }
        return -1
    }

    private fun findClosingBackticks(text: String, start: Int, tickCount: Int): Int {
        var pos = start
        while (pos < text.length) {
            if (text[pos] == '`') {
                val count = countRepeated(text, pos, '`')
                if (count == tickCount) {
                    return pos
                }
                pos += count
            } else {
                pos++
            }
        }
        return -1
    }

    private fun countRepeated(text: String, start: Int, target: Char): Int {
        var pos = start
        while (pos < text.length && text[pos] == target) {
            pos++
        }
        return pos - start
    }

    private fun isSupportedUrl(url: String): Boolean {
        return url.startsWith("http://", ignoreCase = true) ||
            url.startsWith("https://", ignoreCase = true)
    }

    private fun isUrlStart(text: String, index: Int): Boolean {
        val prevValid = index == 0 || !text[index - 1].isLetterOrDigit()
        return prevValid && (text.startsWith("https://", index) || text.startsWith("http://", index))
    }

    private fun findUrlEnd(text: String, start: Int): Int {
        var pos = start
        while (pos < text.length) {
            val c = text[pos]
            if (c.isWhitespace() || c == '<' || c == '>' || c == '"' || c == '\'' || c == '[') {
                break
            }
            pos++
        }
        return pos
    }

    private fun trimUrlTrailingPunctuation(rawUrl: String): String {
        var url = rawUrl
        while (url.isNotEmpty()) {
            val last = url.last()
            val shouldTrim = when (last) {
                '.', ',', ']', ';', ':', '!', '?' -> true
                ')' -> url.count { it == ')' } > url.count { it == '(' }
                else -> false
            }
            if (!shouldTrim) {
                break
            }
            url = url.dropLast(1)
        }
        return url
    }
}
