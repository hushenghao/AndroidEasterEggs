package com.dede.android_eggs.cat_editor.ui

import com.dede.android_eggs.cat_editor.R
import com.dede.android_eggs.cat_editor.util.CatShareCode
import com.dede.android_eggs.cat_editor.util.Utilities

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.CapturedAnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.intl.LocaleList
import com.dede.android_eggs.ui.composes.icons.rounded.Cat
import com.dede.android_eggs.resources.R as StringR

/**
 * A dialog for inputting a cat seed or pasting a cat share link.
 */
@Composable
fun CatSeedInputDialog(
    modifier: Modifier = Modifier,
    visible: Boolean,
    onConfirm: (seed: Long, colors: List<Color>?) -> Unit,
    onDismiss: () -> Unit = {},
) {
    if (!visible) {
        return
    }

    var inputSeedText by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf(false) }

    fun dismiss() {
        inputSeedText = ""
        inputError = false
        onDismiss()
    }

    fun done() {
        if (inputSeedText.isBlank()) {
            inputError = true
            return
        }

        val share = CatShareCode.decode(inputSeedText)
        if (share != null) {
            onConfirm(share.seed, share.colors)
        } else {
            val seed = Utilities.string2Seed(inputSeedText)
            onConfirm(seed, null)
        }
        dismiss()
    }

    AlertDialog(
        onDismissRequest = {
            dismiss()
        },
        modifier = modifier,
        title = {
            Text(text = stringResource(StringR.string.cat_editor))
        },
        text = {
            val focusRequester = remember { FocusRequester() }
            val keyboardController = LocalSoftwareKeyboardController.current
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
                keyboardController?.show()
            }

            TextField(
                modifier = Modifier.focusRequester(focusRequester),
                value = inputSeedText,
                onValueChange = {
                    inputSeedText = it
                    inputError = false
                },
                placeholder = {
                    Text(text = "XXX")
                },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Cat, contentDescription = null)
                },
                trailingIcon = {
                    AnimatedVisibility(
                        visible = inputSeedText.isNotEmpty(),
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut(),
                    ) {
                        IconButton(onClick = { inputSeedText = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = null
                            )
                        }
                    }
                },
                isError = inputError,
                supportingText = {
                    CapturedAnimatedVisibility(
                        visible = inputSeedText.isNotEmpty(),
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically(),
                    ) {
                        val previewSeed = CatShareCode.decode(inputSeedText)?.seed
                            ?: Utilities.string2Seed(inputSeedText)
                        Text(
                            text = stringResource(
                                R.string.label_cat_seed,
                                previewSeed
                            )
                        )
                    }
                },
                label = {
                    Text(text = stringResource(StringR.string.cat_editor_input_seed))
                },
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                    showKeyboardOnFocus = true,
                    hintLocales = LocaleList("en"),
                    capitalization = KeyboardCapitalization.None,
                ),
                keyboardActions = KeyboardActions {
                    done()
                }
            )
        },
        dismissButton = {
            TextButton(onClick = {
                dismiss()
            }) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                done()
            }) {
                Text(text = stringResource(android.R.string.ok))
            }
        },
    )
}
