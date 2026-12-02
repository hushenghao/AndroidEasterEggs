package com.dede.android_eggs.my_eggs.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.dede.android_eggs.ui.composes.icons.rounded.Cat
import com.dede.android_eggs.ui.composes.icons.rounded.Shapes
import java.util.Locale

data class MyEggPresetIcon(
    val key: String,
    val imageVector: ImageVector,
    val tint: Color,
) {
    val source: String
        get() = MyEgg.presetSource(key)

    val displayName: String
        get() = formatPresetKey(key)
}

private val CAMEL_CASE_BOUNDARY_REGEX = Regex("(?<=[a-z0-9])(?=[A-Z])|[_-]+")

private fun formatPresetKey(key: String): String {
    return key.split(CAMEL_CASE_BOUNDARY_REGEX)
        .filter { it.isNotEmpty() }
        .joinToString(" ") { word ->
            word.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase(Locale.ROOT) else ch.toString()
            }
        }
}

object MyEggPresetIcons {

    val all: List<MyEggPresetIcon> = listOf(
        MyEggPresetIcon("android", Icons.Rounded.Android, Color(0xFF3DDC84)),
        MyEggPresetIcon("cat", Icons.Rounded.Cat, Color(0xFFFF7043)),
        MyEggPresetIcon("egg", Icons.Rounded.Egg, Color(0xFFFFA726)),
        MyEggPresetIcon("shapes", Icons.Rounded.Shapes, Color(0xFF26A69A)),
        MyEggPresetIcon("star", Icons.Rounded.Star, Color(0xFFFFB300)),
        MyEggPresetIcon("heart", Icons.Rounded.Favorite, Color(0xFFE91E63)),
        MyEggPresetIcon("rocket", Icons.Rounded.RocketLaunch, Color(0xFF3F51B5)),
        MyEggPresetIcon("sparkle", Icons.Rounded.AutoAwesome, Color(0xFF9C27B0)),
        MyEggPresetIcon("smile", Icons.Rounded.SentimentSatisfied, Color(0xFF009688)),
        MyEggPresetIcon("cake", Icons.Rounded.Cake, Color(0xFFF06292)),
        MyEggPresetIcon("cookie", Icons.Rounded.Cookie, Color(0xFF8D6E63)),
        MyEggPresetIcon("iceCream", Icons.Rounded.Icecream, Color(0xFFEC407A)),
        MyEggPresetIcon("pets", Icons.Rounded.Pets, Color(0xFFAB47BC)),
        MyEggPresetIcon("celebration", Icons.Rounded.Celebration, Color(0xFFFF5722)),
        MyEggPresetIcon("bolt", Icons.Rounded.Bolt, Color(0xFFFFC107)),
        MyEggPresetIcon("musicNote", Icons.Rounded.MusicNote, Color(0xFF29B6F6)),
    )

    private val byKey: Map<String, MyEggPresetIcon> = all.associateBy { it.key }

    fun resolve(imageSource: String): MyEggPresetIcon? {
        if (!imageSource.startsWith(MyEgg.PRESET_PREFIX)) {
            return null
        }
        val key = imageSource.removePrefix(MyEgg.PRESET_PREFIX)
        return byKey[key]
    }
}
