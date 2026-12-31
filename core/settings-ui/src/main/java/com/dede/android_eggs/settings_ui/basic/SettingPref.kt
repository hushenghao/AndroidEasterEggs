package com.dede.android_eggs.settings_ui.basic

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun SettingPref(
    modifier: Modifier = Modifier,
    colors: CardColors? = null,
    leadingIcon: ImageVector,
    title: String,
    desc: String? = null,
    trailingContent: ImageVector,
    onClick: () -> Unit = {},
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    SettingPref(
        modifier = modifier,
        colors = colors,
        leadingIcon = leadingIcon,
        title = title,
        desc = desc,
        trailingContent = {
            Icon(
                modifier = Modifier.padding(end = 12.dp),
                imageVector = trailingContent,
                contentDescription = null,
            )
        },
        onClick = onClick,
        shape = shape,
        content = content,
    )
}

@Composable
fun SettingPref(
    modifier: Modifier = Modifier,
    colors: CardColors? = null,
    leadingIcon: ImageVector,
    title: String,
    desc: String? = null,
    trailingContent: @Composable () -> Unit = {},
    onClick: () -> Unit = {},
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    SettingPref(
        modifier = modifier,
        colors = colors,
        leadingIcon = {
            SettingPrefIcon(
                icon = leadingIcon,
                contentDescription = null,
                modifier = Modifier.padding(start = 12.dp),
            )
        },
        title = title,
        desc = desc,
        trailingContent = trailingContent,
        onClick = onClick,
        shape = shape,
        content = content
    )
}

@Composable
fun SettingPref(
    modifier: Modifier = Modifier,
    colors: CardColors? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    title: String,
    desc: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit = {},
    interactive: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    SettingPref(
        modifier = modifier,
        colors = colors,
        leadingIcon = leadingIcon,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
        },
        desc = {
            if (desc != null) {
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        trailingContent = trailingContent,
        onClick = onClick,
        interactive = interactive,
        shape = shape,
        content = content
    )
}

@Composable
fun SettingPref(
    modifier: Modifier = Modifier,
    colors: CardColors? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    title: @Composable () -> Unit = {},
    desc: @Composable () -> Unit = {},
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit = {},
    interactive: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    SettingPrefCard(
        modifier = modifier,
        colors = colors,
        leadingIcon = leadingIcon,
        title = title,
        desc = desc,
        trailingContent = trailingContent,
        shape = shape,
        rowModifier = if (interactive) {
            Modifier.clickable(onClick = onClick)
        } else {
            Modifier
        },
        content = content,
    )
}

@Composable
internal fun SettingPref(
    leadingIcon: ImageVector,
    title: String,
    desc: String? = null,
    trailingContent: @Composable () -> Unit,
    rowModifier: Modifier,
    modifier: Modifier = Modifier,
    colors: CardColors? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    SettingPrefCard(
        modifier = modifier,
        colors = colors,
        leadingIcon = {
            SettingPrefIcon(
                icon = leadingIcon,
                contentDescription = null,
                modifier = Modifier.padding(start = 12.dp),
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
        },
        desc = {
            if (desc != null) {
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        trailingContent = trailingContent,
        shape = shape,
        rowModifier = rowModifier,
        content = content,
    )
}

@Composable
internal fun SettingPrefCard(
    modifier: Modifier = Modifier,
    colors: CardColors? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    title: @Composable () -> Unit = {},
    desc: @Composable () -> Unit = {},
    trailingContent: (@Composable () -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    rowModifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val cardColors = colors ?: CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp),
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
    Card(
        shape = shape,
        colors = cardColors,
        modifier = Modifier
            .clip(shape)
            .animateContentSize()
            .then(modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .defaultMinSize(minHeight = 60.dp)
                // clip before clickable/toggleable bounds the ripple to the card shape;
                // the expanded content() below stays outside the click target
                .clip(shape)
                .then(rowModifier),
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                title()

                desc()
            }
            if (trailingContent != null) {
                trailingContent()
            }
        }

        content()
    }
}
