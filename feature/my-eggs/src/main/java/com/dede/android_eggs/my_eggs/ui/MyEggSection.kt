package com.dede.android_eggs.my_eggs.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dede.android_eggs.egg_stats.EggStatsSummary
import com.dede.android_eggs.icon_shape.IconShapePrefUtil
import com.dede.android_eggs.my_eggs.data.decodeSampledImage
import com.dede.android_eggs.my_eggs.data.myEggImageFile
import com.dede.android_eggs.my_eggs.model.MyEgg
import com.dede.android_eggs.my_eggs.model.MyEggPresetIcons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.dede.android_eggs.resources.R as StringsR

private const val CARD_IMAGE_EDGE = 160

@Composable
fun MyEggCard(
    egg: MyEgg,
    playCount: Int,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = shapes.extraLarge,
    containerColor: Color = colorScheme.surfaceColorAtElevation(2.dp),
) {
    val context = LocalContext.current
    val iconShape = IconShapePrefUtil.getIconShape()
    val presetIcon = MyEggPresetIcons.resolve(egg.imageSource)
    val bitmap by produceState<Bitmap?>(initialValue = null, egg.id, egg.imageSource) {
        if (presetIcon == null) {
            value = withContext(Dispatchers.IO) {
                decodeSampledImage(myEggImageFile(context, egg), CARD_IMAGE_EDGE)
            }
        }
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = shape,
        modifier = modifier.fillMaxWidth(),
        onClick = onOpen,
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(iconShape)
                    .background(colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                if (presetIcon != null) {
                    Icon(
                        imageVector = presetIcon.imageVector,
                        contentDescription = null,
                        tint = presetIcon.tint,
                        modifier = Modifier.size(34.dp),
                    )
                } else {
                    val image = bitmap
                    if (image != null) {
                        Image(
                            bitmap = image.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                Text(
                    text = egg.name,
                    style = typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (egg.message.isNotBlank() || playCount > 0) {
                    val playLabel = "${stringResource(StringsR.string.egg_stats_play_count)}: $playCount"
                    val subtitle = when {
                        egg.message.isNotBlank() && playCount > 0 -> "${egg.message} · $playLabel"
                        egg.message.isNotBlank() -> egg.message
                        else -> playLabel
                    }
                    Text(
                        text = subtitle,
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(StringsR.string.my_eggs_edit),
                    tint = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
