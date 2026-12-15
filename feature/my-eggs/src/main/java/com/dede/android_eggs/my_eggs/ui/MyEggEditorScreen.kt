@file:OptIn(ExperimentalLayoutApi::class)

package com.dede.android_eggs.my_eggs.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.dropUnlessResumed
import com.dede.android_eggs.color_picker.Checkerboard
import com.dede.android_eggs.color_picker.ColorPickerDialog
import com.dede.android_eggs.color_picker.ColorPickerUtilities
import com.dede.android_eggs.composable.appbar.HazeScaffold
import com.dede.android_eggs.composable.egg_stage.EggBackgroundMode
import com.dede.android_eggs.composable.egg_stage.EggImageCropMode
import com.dede.android_eggs.composable.egg_stage.EggLogoStage
import com.dede.android_eggs.composable.egg_stage.EggRevealEffect
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.my_eggs.data.decodeSampledImage
import com.dede.android_eggs.my_eggs.model.MyEggPresetIcons
import com.dede.android_eggs.navigation.LocalNavigator
import com.dede.basic.toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.dede.android_eggs.resources.R as StringsR

private const val MAX_NAME_LENGTH = 40
private const val MAX_MESSAGE_LENGTH = 80
private const val PREVIEW_EDGE = 1024
private const val DEFAULT_SOLID_COLOR = 0xFF1F2937.toInt()

@Composable
internal fun MyEggEditorScreen(
    eggId: String? = null,
    viewModel: MyEggViewModel = hiltViewModel(),
) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val nameRequiredMessage = stringResource(StringsR.string.my_eggs_name_required)
    val imageRequiredMessage = stringResource(StringsR.string.my_eggs_image_required)
    val imageFailedMessage = stringResource(StringsR.string.my_eggs_image_failed)

    var loadedExisting by rememberSaveable(eggId) { mutableStateOf(eggId == null) }
    var nameCustomized by rememberSaveable(eggId) { mutableStateOf(eggId != null) }
    var name by rememberSaveable(eggId) {
        mutableStateOf(
            if (eggId == null) MyEggPresetIcons.all.first().displayName else ""
        )
    }
    var message by rememberSaveable(eggId) { mutableStateOf("") }
    var pickedUriString by rememberSaveable(eggId) { mutableStateOf<String?>(null) }
    var presetSource by rememberSaveable(eggId) {
        mutableStateOf<String?>(if (eggId == null) MyEggPresetIcons.all.first().source else null)
    }
    var existingImageFileName by rememberSaveable(eggId) { mutableStateOf<String?>(null) }
    var effectName by rememberSaveable(eggId) { mutableStateOf(EggRevealEffect.BOUNCE_ZOOM.name) }
    var backgroundModeName by rememberSaveable(eggId) { mutableStateOf(EggBackgroundMode.WALLPAPER.name) }
    var solidColorInt by rememberSaveable(eggId) { mutableIntStateOf(DEFAULT_SOLID_COLOR) }
    var cropModeName by rememberSaveable(eggId) { mutableStateOf(EggImageCropMode.FIT.name) }

    var saving by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(eggId) {
        if (eggId != null && !loadedExisting) {
            val existing = viewModel.getById(eggId)
            if (existing == null) {
                navigator.goBack()
                return@LaunchedEffect
            }
            name = existing.name
            message = existing.message
            if (existing.isPresetImage) {
                presetSource = existing.imageSource
                existingImageFileName = null
            } else {
                presetSource = null
                existingImageFileName = existing.imageSource
            }
            effectName = existing.effect.name
            backgroundModeName = existing.backgroundMode.name
            solidColorInt = existing.backgroundColor ?: DEFAULT_SOLID_COLOR
            cropModeName = existing.cropMode.name
            loadedExisting = true
        }
    }

    val effect = EggRevealEffect.valueOf(effectName)
    val backgroundMode = EggBackgroundMode.valueOf(backgroundModeName)
    val cropMode = EggImageCropMode.valueOf(cropModeName)

    val presetListState = rememberLazyListState()
    LaunchedEffect(loadedExisting) {
        if (loadedExisting && pickedUriString == null && presetSource != null) {
            val index = MyEggPresetIcons.all.indexOfFirst { it.source == presetSource }
            if (index > 0) {
                presetListState.scrollToItem(index)
            }
        }
    }

    val pickedBitmap by produceState<Bitmap?>(initialValue = null, pickedUriString, existingImageFileName) {
        val uriStr = pickedUriString
        val fileName = existingImageFileName
        value = when {
            uriStr != null -> withContext(Dispatchers.IO) {
                decodeSampledImage(context.contentResolver, uriStr.toUri(), PREVIEW_EDGE)
            }
            fileName != null -> withContext(Dispatchers.IO) {
                decodeSampledImage(viewModel.imageFile(fileName), PREVIEW_EDGE)
            }
            else -> null
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedUriString = uri.toString()
            presetSource = null
            existingImageFileName = null
        }
    }

    val isEditMode = eggId != null
    val titleRes = if (isEditMode) {
        StringsR.string.my_eggs_editor_edit_title
    } else {
        StringsR.string.my_eggs_editor_create_title
    }

    val onSave: () -> Unit = {
        if (!saving) {
            val trimmedName = name.trim()
            if (trimmedName.isEmpty()) {
                scope.launch { snackbarHostState.showSnackbar(nameRequiredMessage) }
            } else {
                val hasImage = pickedUriString != null || presetSource != null || existingImageFileName != null
                if (!hasImage) {
                    scope.launch { snackbarHostState.showSnackbar(imageRequiredMessage) }
                } else {
                    saving = true
                    scope.launch {
                        val saved = runCatching {
                            viewModel.save(
                                eggId = eggId,
                                name = trimmedName,
                                message = message,
                                pickedImageUri = pickedUriString?.toUri(),
                                presetSource = presetSource,
                                effect = effect,
                                backgroundMode = backgroundMode,
                                backgroundColor = if (backgroundMode == EggBackgroundMode.SOLID_COLOR) solidColorInt else null,
                                cropMode = cropMode,
                            )
                        }
                        saving = false
                        if (saved.isSuccess) {
                            navigator.goBack()
                        } else {
                            snackbarHostState.showSnackbar(imageFailedMessage)
                        }
                    }
                }
            }
        }
    }

    HazeScaffold(
        title = stringResource(titleRes),
        onBackClick = dropUnlessResumed(block = navigator::goBack),
        actions = {
            if (isEditMode) {
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(StringsR.string.my_eggs_delete),
                    )
                }
            }
        },
        floatingActionButton = {
            if (loadedExisting) {
                ExtendedFloatingActionButton(
                    onClick = onSave,
                    modifier = Modifier.imePadding(),
                    icon = {
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                            )
                        }
                    },
                    text = {
                        Text(stringResource(StringsR.string.my_eggs_save))
                    },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { contentPadding ->
        if (!loadedExisting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@HazeScaffold
        }

        val layoutDirection = LocalLayoutDirection.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = contentPadding.calculateStartPadding(layoutDirection),
                    end = contentPadding.calculateEndPadding(layoutDirection),
                )
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    top = contentPadding.calculateTopPadding() + 12.dp,
                    end = 16.dp,
                    bottom = contentPadding.calculateBottomPadding() + 88.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PreviewStageCard(
                presetSource = presetSource,
                bitmap = pickedBitmap,
                effect = effect,
                backgroundMode = backgroundMode,
                solidColorInt = solidColorInt,
                cropMode = cropMode,
                previewMessage = message,
                name = name,
            )

            // Image source: Gallery button + Preset icons row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(StringsR.string.my_eggs_preset_icons),
                        style = typography.labelLarge,
                        color = colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = {
                            pickImageLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(StringsR.string.my_eggs_pick_image))
                    }
                }
                val iconShape = IconShapePrefUtil.getIconShape()
                LazyRow(
                    state = presetListState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = MyEggPresetIcons.all,
                        key = { it.key },
                    ) { preset ->
                        val selected = presetSource == preset.source && pickedUriString == null
                        Surface(
                            shape = iconShape,
                            color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh,
                            border = if (selected) BorderStroke(2.dp, colorScheme.primary) else null,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(iconShape)
                                .clickable {
                                    presetSource = preset.source
                                    pickedUriString = null
                                    existingImageFileName = null
                                    if (!nameCustomized || name.isBlank()) {
                                        name = preset.displayName
                                        nameCustomized = false
                                    }
                                },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Icon(
                                    imageVector = preset.imageVector,
                                    contentDescription = preset.displayName,
                                    tint = preset.tint,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { input ->
                    if (input.length <= MAX_NAME_LENGTH) {
                        name = input
                        nameCustomized = input.isNotBlank()
                    }
                },
                label = { Text(stringResource(StringsR.string.my_eggs_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = message,
                onValueChange = { input ->
                    if (input.length <= MAX_MESSAGE_LENGTH) {
                        message = input
                    }
                },
                label = { Text(stringResource(StringsR.string.my_eggs_message_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // Tap effect selector
            OptionSection(title = stringResource(StringsR.string.my_eggs_effect_label)) {
                val options = listOf(
                    EggRevealEffect.TOAST to StringsR.string.my_eggs_effect_toast,
                    EggRevealEffect.BOUNCE_ZOOM to StringsR.string.my_eggs_effect_bounce,
                    EggRevealEffect.CONFETTI to StringsR.string.my_eggs_effect_confetti,
                    EggRevealEffect.RIPPLE_PULSE to StringsR.string.my_eggs_effect_ripple,
                )
                for ((option, labelRes) in options) {
                    FilterChip(
                        selected = effect == option,
                        onClick = { effectName = option.name },
                        label = { Text(stringResource(labelRes)) },
                    )
                }
            }

            // Background style selector
            OptionSection(title = stringResource(StringsR.string.my_eggs_background_label)) {
                val options = listOf(
                    EggBackgroundMode.WALLPAPER to StringsR.string.my_eggs_background_wallpaper,
                    EggBackgroundMode.THEME to StringsR.string.my_eggs_background_theme,
                    EggBackgroundMode.SOLID_COLOR to StringsR.string.my_eggs_background_solid,
                )
                for ((option, labelRes) in options) {
                    FilterChip(
                        selected = backgroundMode == option,
                        onClick = { backgroundModeName = option.name },
                        label = { Text(stringResource(labelRes)) },
                    )
                }
            }

            if (backgroundMode == EggBackgroundMode.SOLID_COLOR) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.medium)
                        .clickable { showColorPicker = true }
                        .padding(vertical = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(solidColorInt))
                            .border(1.dp, colorScheme.outline, CircleShape),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(StringsR.string.my_eggs_pick_color),
                        style = typography.bodyMedium,
                    )
                }
            }

            // Image crop mode selector
            OptionSection(title = stringResource(StringsR.string.my_eggs_crop_label)) {
                val options = listOf(
                    EggImageCropMode.FIT to StringsR.string.my_eggs_crop_fit,
                    EggImageCropMode.ICON_SHAPE to StringsR.string.my_eggs_crop_icon_shape,
                )
                for ((option, labelRes) in options) {
                    FilterChip(
                        selected = cropMode == option,
                        onClick = { cropModeName = option.name },
                        label = { Text(stringResource(labelRes)) },
                    )
                }
            }
        }
    }

    ColorPickerDialog(
        visible = showColorPicker,
        initialColor = Color(solidColorInt),
        isColorStrawEnabled = remember(context) { ColorPickerUtilities.isEyeDropperSupported(context) },
        onColorSelected = { color ->
            solidColorInt = color.toArgb()
        },
        onDismiss = { showColorPicker = false },
    )

    if (showDeleteDialog && eggId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(StringsR.string.my_eggs_delete_title)) },
            text = { Text(stringResource(StringsR.string.my_eggs_delete_message, name.ifBlank { "" })) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        scope.launch {
                            viewModel.delete(eggId)
                            navigator.goBack()
                        }
                    },
                ) {
                    Text(stringResource(StringsR.string.my_eggs_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(StringsR.string.my_eggs_cancel))
                }
            },
        )
    }
}

@Composable
private fun OptionSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = typography.labelLarge,
            color = colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun PreviewStageCard(
    presetSource: String?,
    bitmap: Bitmap?,
    effect: EggRevealEffect,
    backgroundMode: EggBackgroundMode,
    solidColorInt: Int,
    cropMode: EggImageCropMode,
    previewMessage: String,
    name: String,
) {
    val context = LocalContext.current
    val cropShape = if (cropMode == EggImageCropMode.ICON_SHAPE) {
        IconShapePrefUtil.getIconShape()
    } else {
        null
    }
    val stageBackgroundColor = when (backgroundMode) {
        EggBackgroundMode.WALLPAPER -> Color.Transparent
        EggBackgroundMode.THEME -> colorScheme.background
        EggBackgroundMode.SOLID_COLOR -> Color(solidColorInt)
    }

    Card(
        shape = shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (backgroundMode == EggBackgroundMode.WALLPAPER) {
                Checkerboard(modifier = Modifier.fillMaxSize(), step = 10.dp)
            }
            val presetIcon = presetSource?.let(MyEggPresetIcons::resolve)
            val painter = when {
                presetIcon != null -> rememberVectorPainter(presetIcon.imageVector)
                bitmap != null -> BitmapPainter(bitmap.asImageBitmap())
                else -> null
            }
            if (painter != null) {
                EggLogoStage(
                    painter = painter,
                    contentDescription = name.ifBlank { null },
                    modifier = Modifier.fillMaxSize(),
                    effect = effect,
                    backgroundColor = stageBackgroundColor,
                    cropShape = cropShape,
                    cropBackgroundColor = if (presetIcon != null && cropShape != null) {
                        colorScheme.surfaceVariant
                    } else {
                        Color.Unspecified
                    },
                    colorFilter = presetIcon?.let { ColorFilter.tint(it.tint) },
                    onClick = {
                        if (previewMessage.isNotBlank()) {
                            context.toast(previewMessage)
                        }
                    },
                )
            }
            Text(
                text = stringResource(StringsR.string.my_eggs_preview_hint),
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
            )
        }
    }
}
