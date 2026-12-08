package com.dede.android_eggs.composable.markdown

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Renders parsed Markdown content using Material 3 typography and surfaces.
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    linkColor: Color = MaterialTheme.colorScheme.primary,
    onLinkClick: ((String) -> Unit)? = null,
    issueUrlProvider: ((String) -> String)? = null,
) {
    val blocks = remember(markdown, issueUrlProvider) {
        MarkdownParser.parse(markdown, issueUrlProvider)
    }
    val uriHandler = LocalUriHandler.current
    val effectiveOnLinkClick = onLinkClick ?: uriHandler::openUri
    val codeBackground = MaterialTheme.colorScheme.surfaceContainerHighest

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (block in blocks) {
            when (block) {
                is MarkdownBlock.Heading -> {
                    val headingStyle = headingTextStyle(block.level)
                    val annotated = remember(block.inlines, linkColor, codeBackground, effectiveOnLinkClick) {
                        buildMarkdownAnnotatedString(
                            inlines = block.inlines,
                            linkColor = linkColor,
                            codeBackground = codeBackground,
                            onLinkClick = effectiveOnLinkClick,
                        )
                    }
                    Text(
                        text = annotated,
                        style = headingStyle,
                        color = color,
                    )
                }

                is MarkdownBlock.Paragraph -> {
                    val annotated = remember(block.inlines, linkColor, codeBackground, effectiveOnLinkClick) {
                        buildMarkdownAnnotatedString(
                            inlines = block.inlines,
                            linkColor = linkColor,
                            codeBackground = codeBackground,
                            onLinkClick = effectiveOnLinkClick,
                        )
                    }
                    Text(
                        text = annotated,
                        style = style,
                        color = color,
                    )
                }

                is MarkdownBlock.BulletList -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (item in block.items) {
                            val marker = when (item.indentLevel % 3) {
                                0 -> "•"
                                1 -> "◦"
                                else -> "▪"
                            }
                            MarkdownListItemRow(
                                marker = marker,
                                indentLevel = item.indentLevel,
                                inlines = item.inlines,
                                style = style,
                                color = color,
                                linkColor = linkColor,
                                codeBackground = codeBackground,
                                onLinkClick = effectiveOnLinkClick,
                            )
                        }
                    }
                }

                is MarkdownBlock.OrderedList -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (item in block.items) {
                            MarkdownListItemRow(
                                marker = "${item.number}.",
                                indentLevel = item.indentLevel,
                                inlines = item.inlines,
                                style = style,
                                color = color,
                                linkColor = linkColor,
                                codeBackground = codeBackground,
                                onLinkClick = effectiveOnLinkClick,
                            )
                        }
                    }
                }

                is MarkdownBlock.BlockQuote -> {
                    if (block.inlines.isEmpty()) {
                        continue
                    }
                    val annotated = remember(block.inlines, linkColor, codeBackground, effectiveOnLinkClick) {
                        buildMarkdownAnnotatedString(
                            inlines = block.inlines,
                            linkColor = linkColor,
                            codeBackground = codeBackground,
                            onLinkClick = effectiveOnLinkClick,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(1.5.dp),
                                ),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = annotated,
                            style = style,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                is MarkdownBlock.CodeBlock -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = codeBackground,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = block.code,
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(12.dp),
                            style = style.copy(fontFamily = FontFamily.Monospace),
                            color = color,
                        )
                    }
                }

                is MarkdownBlock.HorizontalRule -> {
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun MarkdownListItemRow(
    marker: String,
    indentLevel: Int,
    inlines: List<MarkdownInline>,
    style: TextStyle,
    color: Color,
    linkColor: Color,
    codeBackground: Color,
    onLinkClick: (String) -> Unit,
) {
    val annotated = remember(inlines, linkColor, codeBackground, onLinkClick) {
        buildMarkdownAnnotatedString(
            inlines = inlines,
            linkColor = linkColor,
            codeBackground = codeBackground,
            onLinkClick = onLinkClick,
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (indentLevel * 12).dp),
    ) {
        Text(
            text = marker,
            modifier = Modifier.padding(end = 6.dp),
            style = style,
            color = color,
        )
        Text(
            text = annotated,
            modifier = Modifier.weight(1f),
            style = style,
            color = color,
        )
    }
}

@Composable
private fun headingTextStyle(level: Int): TextStyle {
    val typography = MaterialTheme.typography
    return when (level) {
        1 -> typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        2 -> typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        3 -> typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
        4 -> typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
        5 -> typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        else -> typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
    }
}

private fun buildMarkdownAnnotatedString(
    inlines: List<MarkdownInline>,
    linkColor: Color,
    codeBackground: Color,
    onLinkClick: (String) -> Unit,
): AnnotatedString = buildAnnotatedString {
    appendInlines(
        inlines = inlines,
        linkColor = linkColor,
        codeBackground = codeBackground,
        onLinkClick = onLinkClick,
    )
}

private fun AnnotatedString.Builder.appendInlines(
    inlines: List<MarkdownInline>,
    linkColor: Color,
    codeBackground: Color,
    onLinkClick: (String) -> Unit,
) {
    for (inline in inlines) {
        when (inline) {
            is MarkdownInline.Text -> append(inline.text)
            is MarkdownInline.Bold -> {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    appendInlines(inline.children, linkColor, codeBackground, onLinkClick)
                }
            }

            is MarkdownInline.Italic -> {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    appendInlines(inline.children, linkColor, codeBackground, onLinkClick)
                }
            }

            is MarkdownInline.BoldItalic -> {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                    ),
                ) {
                    appendInlines(inline.children, linkColor, codeBackground, onLinkClick)
                }
            }

            is MarkdownInline.Strikethrough -> {
                withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                    appendInlines(inline.children, linkColor, codeBackground, onLinkClick)
                }
            }

            is MarkdownInline.InlineCode -> {
                withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = codeBackground,
                    ),
                ) {
                    append(inline.code)
                }
            }

            is MarkdownInline.Link -> {
                withLink(
                    LinkAnnotation.Url(
                        url = inline.url,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = linkColor,
                                textDecoration = TextDecoration.Underline,
                            ),
                        ),
                        linkInteractionListener = {
                            if (inline.url.startsWith("http://", ignoreCase = true) ||
                                inline.url.startsWith("https://", ignoreCase = true)
                            ) {
                                onLinkClick(inline.url)
                            }
                        },
                    ),
                ) {
                    appendInlines(inline.label, linkColor, codeBackground, onLinkClick)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MarkdownTextPreview() {
    val sampleChangelog = """
        ## What's Changed
        ### Features
        * Add **Markdown** rendering for release notes in `UpgradeDialog` (#412)
        * Support *italic*, ***bold italic***, and ~~strikethrough~~ text
          * Nested bullet item with [link](https://github.com/hushenghao/AndroidEasterEggs)

        ### Fixes
        1. Fix dialog scroll clipping on long changelogs (#415)
        2. Avoid double-linking [#416](https://github.com/hushenghao/AndroidEasterEggs/issues/416)

        > Note: Bare URLs like https://github.com/hushenghao/AndroidEasterEggs are also clickable.

        ---

        ```kotlin
        MarkdownText(markdown = version.changelog)
        ```
    """.trimIndent()

    MaterialTheme {
        MarkdownText(
            markdown = sampleChangelog,
            modifier = Modifier.padding(16.dp),
            issueUrlProvider = { id -> "https://github.com/hushenghao/AndroidEasterEggs/issues/$id" },
        )
    }
}
