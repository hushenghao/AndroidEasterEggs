@file:OptIn(ExperimentalMaterial3Api::class)

package com.dede.android_eggs.cat_editor.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.cat_editor.Cat
import com.dede.android_eggs.cat_editor.R
import com.dede.android_eggs.cat_editor.editor.rememberCatPainter
import com.dede.android_eggs.cat_editor.model.CatParts
import com.dede.android_eggs.color_picker.ColorPickerUtilities.blendColor
import com.dede.android_eggs.color_picker.ColorPickerUtilities.toColorOrNull
import com.dede.android_eggs.composable.ScrollableModalBottomSheet
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.basic.copy
import com.dede.android_eggs.resources.R as StringR

private data class ShareActionItem(
    val icon: ImageVector,
    val title: String,
    val emphasized: Boolean = false,
    val dismissOnClick: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * Unified modal bottom sheet combining cat preview, quick share/save/community tiles,
 * copy/print utility actions, and an inline SVG code view with fixed sheet height.
 */
@Composable
internal fun CatShareSheet(
    visible: Boolean,
    cat: Cat,
    catName: String,
    onDismiss: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onPostToCommunityClick: () -> Unit,
    onCopyShareLinkClick: () -> Unit,
    onCopySeedClick: () -> Unit,
    onPrintClick: () -> Unit,
) {
    if (!visible) {
        return
    }

    var showSvg by remember(cat) { mutableStateOf(false) }
    var shareContentHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    val shareScrollState = rememberScrollState()
    val svgVerticalScrollState = rememberScrollState()

    val primaryActions = listOf(
        ShareActionItem(
            icon = Icons.Rounded.Share,
            title = stringResource(StringR.string.label_share),
            emphasized = true,
            onClick = onShareClick,
        ),
        ShareActionItem(
            icon = Icons.Rounded.Save,
            title = stringResource(StringR.string.cat_editor_action_save),
            onClick = onSaveClick,
        ),
        ShareActionItem(
            icon = Icons.Rounded.Forum,
            title = stringResource(StringR.string.cat_editor_action_post_community),
            onClick = onPostToCommunityClick,
        ),
    )
    val utilityActions = listOf(
        ShareActionItem(
            icon = Icons.Rounded.Link,
            title = stringResource(StringR.string.cat_editor_action_copy_share_link),
            onClick = onCopyShareLinkClick,
        ),
        ShareActionItem(
            icon = Icons.Rounded.ContentCopy,
            title = stringResource(StringR.string.cat_editor_action_copy_seed),
            onClick = onCopySeedClick,
        ),
        ShareActionItem(
            icon = Icons.Rounded.Code,
            title = stringResource(StringR.string.cat_editor_action_export_svg),
            dismissOnClick = false,
            onClick = { showSvg = true },
        ),
        ShareActionItem(
            icon = Icons.Rounded.Print,
            title = stringResource(StringR.string.cat_editor_action_print),
            onClick = onPrintClick,
        ),
    )

    ScrollableModalBottomSheet(
        onDismissRequest = onDismiss,
        scrollState = if (showSvg) svgVerticalScrollState else shareScrollState,
    ) {
        val fixedHeightModifier = if (shareContentHeightPx > 0) {
            Modifier.height(with(density) { shareContentHeightPx.toDp() })
        } else {
            Modifier
        }

        AnimatedContent(
            targetState = showSvg,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(tween(220)) { it / 4 } + fadeIn(tween(200)))
                        .togetherWith(
                            slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(150))
                        )
                } else {
                    (slideInHorizontally(tween(220)) { -it / 4 } + fadeIn(tween(200)))
                        .togetherWith(
                            slideOutHorizontally(tween(220)) { it / 4 } + fadeOut(tween(150))
                        )
                }
            },
            label = "CatShareSheetContent",
        ) { isSvgView ->
            if (isSvgView) {
                ShareSheetSvgView(
                    cat = cat,
                    catName = catName,
                    verticalScrollState = svgVerticalScrollState,
                    onBackClick = { showSvg = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(fixedHeightModifier),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { size ->
                            if (size.height > 0) {
                                shareContentHeightPx = size.height
                            }
                        }
                        .verticalScroll(shareScrollState)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ShareSheetHeader(cat = cat, catName = catName)
                    QuickActionRow(items = primaryActions, onDismiss = onDismiss)
                    ShareActionGroup(items = utilityActions, onDismiss = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun ShareSheetSvgView(
    cat: Cat,
    catName: String,
    verticalScrollState: androidx.compose.foundation.ScrollState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val horizontalScrollState = rememberScrollState()
    val svg = remember(cat) { CatParts.toSvg(cat.colors, cat.isMirrorMode) }
    val svgFileName = "$catName.svg"
    val highlightedText = buildXmlAnnotatedString(
        xml = svg,
        highlightColor = colorScheme.primary,
        attributeNameColor = blendColor(
            colorScheme.tertiary,
            colorScheme.surface,
            0.3f,
        ),
        attributeColor = colorScheme.tertiary,
    )

    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shapes.extraLarge,
            color = colorScheme.surfaceContainerHigh,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(StringR.string.label_back),
                        tint = colorScheme.onSurface,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(IconShapePrefUtil.getIconShape())
                        .background(colorScheme.primaryContainer.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = rememberCatPainter(cat),
                        contentDescription = catName,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = svgFileName,
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { context.copy(svg) }) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(android.R.string.copy),
                        tint = colorScheme.primary,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(shapes.extraLarge)
                .background(colorScheme.surfaceContainerLow)
                .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f), shapes.extraLarge),
        ) {
            Text(
                style = typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                text = highlightedText,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(verticalScrollState)
                    .horizontalScroll(horizontalScrollState)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun ShareSheetHeader(
    cat: Cat,
    catName: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.extraLarge,
        color = colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(IconShapePrefUtil.getIconShape())
                    .background(colorScheme.primaryContainer.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = rememberCatPainter(cat),
                    contentDescription = catName,
                    modifier = Modifier.size(56.dp),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = catName,
                    style = typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colorScheme.secondaryContainer)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(R.string.label_cat_seed, cat.seed),
                        style = typography.labelMedium,
                        color = colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionRow(
    items: List<ShareActionItem>,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.forEach { item ->
            QuickActionTile(
                modifier = Modifier.weight(1f),
                item = item,
                onClick = {
                    if (item.dismissOnClick) {
                        onDismiss()
                    }
                    item.onClick()
                },
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    modifier: Modifier = Modifier,
    item: ShareActionItem,
    onClick: () -> Unit,
) {
    val containerColor: Color
    val contentColor: Color
    val badgeColor: Color
    if (item.emphasized) {
        containerColor = colorScheme.primaryContainer
        contentColor = colorScheme.onPrimaryContainer
        badgeColor = colorScheme.primary.copy(alpha = 0.14f)
    } else {
        containerColor = colorScheme.surfaceContainerLow
        contentColor = colorScheme.onSurface
        badgeColor = colorScheme.secondaryContainer
    }

    Surface(
        modifier = modifier,
        shape = shapes.extraLarge,
        color = containerColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shapes.extraLarge)
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(IconShapePrefUtil.getIconShape())
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = if (item.emphasized) contentColor else colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = item.title,
                style = typography.labelMedium,
                fontWeight = if (item.emphasized) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ShareActionGroup(
    items: List<ShareActionItem>,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.extraLarge,
        color = colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 68.dp, end = 16.dp),
                        color = colorScheme.outlineVariant.copy(alpha = 0.45f),
                    )
                }
                ShareActionRow(
                    icon = item.icon,
                    title = item.title,
                    onClick = {
                        if (item.dismissOnClick) {
                            onDismiss()
                        }
                        item.onClick()
                    },
                )
            }
        }
    }
}

@Composable
private fun ShareActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(IconShapePrefUtil.getIconShape())
                .background(colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun buildXmlAnnotatedString(
    xml: String,
    highlightColor: Color,
    attributeNameColor: Color,
    attributeColor: Color,
    xmlTags: Set<String> = setOf("svg", "path"),
    colorRenderChar: Char = '■', // fill='#FF0000' will be rendered as fill='■#FF0000'
    transparentColorRenderChar: Char = '□'
): AnnotatedString {
    // https://stackoverflow.com/questions/27834463/android-java-regex-named-groups/27834803#27834803
    val colorAttributeRegex =
        Regex("([\\w_-]+)=[\"'](#\\w{3,8})[\"']")
    var offset = 0
    val xmlBuilder = StringBuilder(xml)
    colorAttributeRegex.findAll(xml).forEach {
        val gColor = it.groups[2]// color
        val gName = it.groups[1]// name
        if (gColor == null || gName == null) {
            return@forEach
        }
        val color = gColor.value.toColorOrNull()
        if (color != null) {
            // fill='#FFFF0000' will be rendered as fill='■#FFFF0000'
            // fill='#00FF0000' will be rendered as fill='□#00FF0000'
            val char = if (color.alpha == 0f) transparentColorRenderChar else colorRenderChar
            val index = gName.range.last + 1 + offset + 2// length of "='"
            xmlBuilder.insert(index, char)
            offset += 1 // for the added character
        }
    }

    val modifiedXml = xmlBuilder.toString()

    val tagsRegexValue = xmlTags.joinToString(prefix = "(", separator = "|", postfix = ")")
    val tagStartRegex = Regex("<$tagsRegexValue?")
    val tagEndRegex = Regex("/?$tagsRegexValue?>")
    val attributeRegex =
        Regex("([\\w_-]+)(=[\"']($colorRenderChar?)([^'\"]*)['\"])")

    fun AnnotatedString.Builder.addStyle(style: SpanStyle, range: IntRange) {
        addStyle(style, start = range.first, end = range.last + 1)
    }

    return buildAnnotatedString {
        append(modifiedXml)

        val tagStyle = SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold)
        tagStartRegex.findAll(modifiedXml).forEach {
            addStyle(tagStyle, it.range)
        }
        tagEndRegex.findAll(modifiedXml).forEach {
            addStyle(tagStyle, it.range)
        }

        val attrNameStyle = SpanStyle(color = attributeNameColor)
        val attrSignStyle = SpanStyle(color = attributeColor)
        val attrValueStyle = SpanStyle(fontWeight = FontWeight.Medium)
        attributeRegex.findAll(modifiedXml).forEach {
            val gName = it.groups[1]// name
            if (gName != null) {
                addStyle(attrNameStyle, gName.range)
            }
            val gAttrSign = it.groups[2]// attrSign
            if (gAttrSign != null) {
                addStyle(attrSignStyle, gAttrSign.range)
            }
            val gValue = it.groups[4]// value
            if (gValue != null) {
                addStyle(attrValueStyle, gValue.range)

                val gColorRenderChar = it.groups[3]// colorRenderChar
                if (gColorRenderChar != null) {
                    val color = gValue.value.toColorOrNull()
                    if (color != null) {
                        addStyle(SpanStyle(color = color), gColorRenderChar.range)
                    }
                }
            }
        }
    }
}
