package com.dede.android_eggs.color_picker

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.selectAll
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.color_picker.ColorPickerUtilities.toColorOrNull
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.basic.copy

private const val MAX_HEX_DIGITS = 8
private val HEX_COLOR_LENGTHS = setOf(3, 4, 6, MAX_HEX_DIGITS)

/**
 * Caps user input at the longest color code: [MAX_HEX_DIGITS] digits plus an optional leading
 * "#". Overflow from a paste is trimmed instead of rejected, and programmatic text updates
 * (mirroring the palette color) bypass this transformation.
 */
private val HEX_INPUT_TRANSFORMATION = InputTransformation.maxLengthTrim(MAX_HEX_DIGITS + 1)

/**
 * Current color preview with the editable hex text and the shuffle / copy actions.
 */
@Composable
fun ColorPickerHeader(
    modifier: Modifier = Modifier,
    color: Color,
    withAlphaPalette: Boolean,
    onShuffle: () -> Unit,
    onColorChanged: (Color) -> Unit = {},
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.clip(IconShapePrefUtil.getIconShape()),
            contentAlignment = Alignment.Center,
        ) {
            Checkerboard(
                modifier = Modifier
                    .size(48.dp)
                    .drawWithContent {
                        drawContent()
                        drawRect(color)
                    },
            )
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = ColorPickerUtilities.getHighlightColor(color),
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
            ),
        ) {
            Row(
                modifier = Modifier
                    .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HexColorField(
                    modifier = Modifier.weight(1f),
                    color = color,
                    withAlphaPalette = withAlphaPalette,
                    onColorChanged = onColorChanged,
                )

                FilledTonalIconButton(
                    shape = IconShapePrefUtil.getIconShape(),
                    onClick = {
                        // Leave the editing state so the shuffled color replaces the typed text.
                        focusManager.clearFocus()
                        onShuffle()
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                    )
                }

                FilledTonalIconButton(
                    shape = IconShapePrefUtil.getIconShape(),
                    onClick = {
                        context.copy(ColorPickerUtilities.getHexColor(color, withAlphaPalette))
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(android.R.string.copy),
                    )
                }
            }
        }
    }
}

/**
 * Inline editable hex value. Typing applies every complete color code immediately and the
 * palette stays in sync; incomplete input ("", "#", "#FF") is neither applied nor flagged,
 * while malformed input is shown as an error until the field loses focus.
 */
@Composable
private fun HexColorField(
    modifier: Modifier = Modifier,
    color: Color,
    withAlphaPalette: Boolean,
    onColorChanged: (Color) -> Unit,
) {
    val hexColor = ColorPickerUtilities.getHexColor(color, withAlphaPalette)

    val fieldState = rememberTextFieldState(
        initialText = hexColor,
        initialSelection = TextRange(0, hexColor.length),
    )
    var isEditing by remember { mutableStateOf(false) }
    // Alpha to keep for 3/6-digit input. A 4-digit value is also the prefix of an 8-digit
    // one and carries its own alpha, so anchoring at the start of the edit keeps the
    // originally selected alpha while the 4-digit intermediate is applied.
    var editingAlpha by remember { mutableFloatStateOf(color.alpha) }

    val isError by remember(fieldState) {
        computedStateOf { !fieldState.text.toString().isHexInputPrefix() }
    }

    val performColorChanged by rememberUpdatedState(onColorChanged)

    // The palette, the sliders and the shuffle button are the other color sources; mirror
    // their value into the text once the user stops editing.
    LaunchedEffect(hexColor, isEditing) {
        if (!isEditing) {
            fieldState.setTextAndPlaceCursorAtEnd(hexColor)
        }
    }

    // Apply every complete color code as it is typed. Programmatic text updates also pass
    // through here and simply re-apply the current color.
    LaunchedEffect(fieldState, withAlphaPalette) {
        snapshotFlow { fieldState.text.toString() }
            .collect { text ->
                val parsedColor = text.parsePickerColorOrNull(withAlphaPalette, editingAlpha)
                if (parsedColor != null) {
                    performColorChanged(parsedColor)
                }
            }
    }

    // The tap that focuses the field places the cursor after onFocusChanged fires, so
    // re-select the whole value on the next frame and let typing replace it.
    LaunchedEffect(isEditing) {
        if (isEditing) {
            withFrameNanos { }
            fieldState.edit { selectAll() }
        }
    }

    val focusManager = LocalFocusManager.current

    Column(modifier = modifier) {
        BasicTextField(
            state = fieldState,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        if (!isEditing) {
                            isEditing = true
                            editingAlpha = color.alpha
                        }
                    } else if (isEditing) {
                        isEditing = false
                    }
                },
            inputTransformation = HEX_INPUT_TRANSFORMATION,
            textStyle = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Monospace,
                color = if (isError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            ),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = KeyboardActionHandler {
                focusManager.clearFocus()
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        )

        if (isError) {
            Text(
                text = stringResource(
                    if (withAlphaPalette) {
                        R.string.color_picker_hex_hint_alpha
                    } else {
                        R.string.color_picker_hex_hint
                    },
                ),
                modifier = Modifier.padding(top = 2.dp),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

/**
 * Parses a user-typed hex color. With the alpha palette a 3/6-digit value keeps
 * [shortInputAlpha] instead of resetting it to opaque; without the palette any typed
 * alpha is dropped.
 */
private fun String.parsePickerColorOrNull(withAlpha: Boolean, shortInputAlpha: Float): Color? {
    val digits = removePrefix("#")
    if (digits.length !in HEX_COLOR_LENGTHS || digits.any { !it.isHexDigit() }) {
        return null
    }
    val parsedColor = "#$digits".toColorOrNull() ?: return null
    val carriesAlpha = digits.length == 4 || digits.length == 8
    return when {
        !withAlpha -> parsedColor.copy(alpha = 1f)
        carriesAlpha -> parsedColor
        else -> parsedColor.copy(alpha = shortInputAlpha)
    }
}

/**
 * Incomplete-but-plausible input, e.g. "" or "#FF": not applied, but not an error yet.
 */
private fun String.isHexInputPrefix(): Boolean {
    val digits = removePrefix("#")
    return digits.length <= MAX_HEX_DIGITS && digits.all { it.isHexDigit() }
}

private fun Char.isHexDigit(): Boolean {
    return this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
}
