package com.dede.android_eggs.cat_editor.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.dede.android_eggs.cat_editor.model.CatPartColors

internal data class DecodedCatShare(
    val seed: Long,
    val colors: List<Color>? = null,
)

/**
 * Encodes and decodes cat editor share links:
 * - Encoded output uses HTTPS links so they are clickable on GitHub Discussions and chat apps:
 *   `https://hushenghao.github.io/AndroidEasterEggs/cat/?seed=<seed>[&colors=<base64url>]`
 * - Decoder accepts both HTTPS web preview links and legacy custom-scheme deep links:
 *   `egg://easter_egg/cat_editor/<seed>[?colors=<base64url>]`
 */
internal object CatShareCode {

    const val WEB_LINK_PREFIX = "https://hushenghao.github.io/AndroidEasterEggs/cat/"
    const val LEGACY_LINK_PREFIX = "egg://easter_egg/cat_editor/"
    const val SEED_QUERY_KEY = "seed"
    const val COLORS_QUERY_KEY = "colors"
    const val EXPECTED_COLOR_COUNT = CatPartColors.COLOR_SIZE

    private const val BYTES_PER_COLOR = 4
    private const val EXPECTED_BYTE_COUNT = EXPECTED_COLOR_COUNT * BYTES_PER_COLOR
    private const val BASE64_URL_ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    private val BASE64_URL_DECODE_TABLE = IntArray(128) { -1 }.apply {
        for (i in BASE64_URL_ALPHABET.indices) {
            this[BASE64_URL_ALPHABET[i].code] = i
        }
    }

    fun encode(seed: Long, colors: List<Color>? = null): String {
        val baseUrl = "$WEB_LINK_PREFIX?$SEED_QUERY_KEY=$seed"
        if (colors == null || colors.size != EXPECTED_COLOR_COUNT) {
            return baseUrl
        }
        val defaultColors = CatPartColors.colors(seed)
        val hasCustomColor = colors.indices.any { index ->
            colors[index].toArgb() != defaultColors[index].toArgb()
        }
        if (!hasCustomColor) {
            return baseUrl
        }
        return "$baseUrl&$COLORS_QUERY_KEY=${encodeColors(colors)}"
    }

    fun encodeColors(colors: List<Color>): String {
        require(colors.size == EXPECTED_COLOR_COUNT) {
            "Expected $EXPECTED_COLOR_COUNT colors, got ${colors.size}"
        }
        val bytes = ByteArray(EXPECTED_BYTE_COUNT)
        var offset = 0
        for (color in colors) {
            val argb = color.toArgb()
            bytes[offset++] = (argb ushr 24).toByte()
            bytes[offset++] = (argb ushr 16).toByte()
            bytes[offset++] = (argb ushr 8).toByte()
            bytes[offset++] = argb.toByte()
        }
        return encodeBase64Url(bytes)
    }

    fun decodeColors(encoded: String?): List<Color>? {
        if (encoded.isNullOrBlank()) {
            return null
        }
        val bytes = decodeBase64Url(encoded.trim()) ?: return null
        if (bytes.size != EXPECTED_BYTE_COUNT) {
            return null
        }
        return List(EXPECTED_COLOR_COUNT) { index ->
            val offset = index * BYTES_PER_COLOR
            val argb = ((bytes[offset].toInt() and 0xFF) shl 24) or
                ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
                ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
                (bytes[offset + 3].toInt() and 0xFF)
            Color(argb)
        }
    }

    fun decode(input: String): DecodedCatShare? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return null
        }
        return when {
            trimmed.startsWith(LEGACY_LINK_PREFIX, ignoreCase = true) -> decodeLegacyLink(trimmed)
            trimmed.startsWith(WEB_LINK_PREFIX, ignoreCase = true) -> decodeWebLink(trimmed)
            else -> null
        }
    }

    private fun decodeLegacyLink(trimmed: String): DecodedCatShare? {
        val remainder = trimmed.substring(LEGACY_LINK_PREFIX.length)
        val queryStart = remainder.indexOf('?')
        val seedPart = (if (queryStart >= 0) remainder.substring(0, queryStart) else remainder)
            .substringBefore('/')
            .trim()
        val seed = seedPart.toLongOrNull() ?: return null
        val params = if (queryStart >= 0) parseQuery(remainder.substring(queryStart + 1)) else emptyMap()
        return DecodedCatShare(seed = seed, colors = decodeColors(params[COLORS_QUERY_KEY]))
    }

    private fun decodeWebLink(trimmed: String): DecodedCatShare? {
        val remainder = trimmed.substring(WEB_LINK_PREFIX.length)
        val queryStart = remainder.indexOf('?')
        if (queryStart < 0) {
            return null
        }
        val params = parseQuery(remainder.substring(queryStart + 1))
        val seed = params[SEED_QUERY_KEY]?.toLongOrNull() ?: return null
        return DecodedCatShare(seed = seed, colors = decodeColors(params[COLORS_QUERY_KEY]))
    }

    private fun parseQuery(rawQuery: String): Map<String, String> {
        val query = rawQuery.substringBefore('#')
        val result = LinkedHashMap<String, String>()
        for (entry in query.split('&')) {
            val eqIndex = entry.indexOf('=')
            if (eqIndex > 0) {
                val key = entry.substring(0, eqIndex).trim()
                val value = entry.substring(eqIndex + 1).trim()
                if (key.isNotEmpty() && key !in result) {
                    result[key] = value
                }
            }
        }
        return result
    }

    private fun encodeBase64Url(input: ByteArray): String {
        val outputLength = (input.size * 4 + 2) / 3
        val sb = StringBuilder(outputLength)
        var i = 0
        while (i < input.size) {
            val b0 = input[i++].toInt() and 0xFF
            val hasB1 = i < input.size
            val b1 = if (hasB1) input[i++].toInt() and 0xFF else 0
            val hasB2 = i < input.size
            val b2 = if (hasB2) input[i++].toInt() and 0xFF else 0

            sb.append(BASE64_URL_ALPHABET[b0 ushr 2])
            sb.append(BASE64_URL_ALPHABET[((b0 and 0x03) shl 4) or (b1 ushr 4)])
            if (hasB1) {
                sb.append(BASE64_URL_ALPHABET[((b1 and 0x0F) shl 2) or (b2 ushr 6)])
            }
            if (hasB2) {
                sb.append(BASE64_URL_ALPHABET[b2 and 0x3F])
            }
        }
        return sb.toString()
    }

    private fun decodeBase64Url(input: String): ByteArray? {
        val sanitized = input.trimEnd('=')
        if (sanitized.isEmpty()) {
            return null
        }
        val remainder = sanitized.length % 4
        if (remainder == 1) {
            return null
        }
        val outputLength = (sanitized.length * 3) / 4
        val output = ByteArray(outputLength)
        var inIndex = 0
        var outIndex = 0
        while (inIndex < sanitized.length) {
            val c0 = decodeChar(sanitized[inIndex++]) ?: return null
            val c1 = decodeChar(sanitized[inIndex++]) ?: return null
            val hasC2 = inIndex < sanitized.length
            val c2 = if (hasC2) decodeChar(sanitized[inIndex++]) ?: return null else 0
            val hasC3 = inIndex < sanitized.length
            val c3 = if (hasC3) decodeChar(sanitized[inIndex++]) ?: return null else 0

            val triple = (c0 shl 18) or (c1 shl 12) or (c2 shl 6) or c3
            output[outIndex++] = ((triple ushr 16) and 0xFF).toByte()
            if (hasC2 && outIndex < output.size) {
                output[outIndex++] = ((triple ushr 8) and 0xFF).toByte()
            }
            if (hasC3 && outIndex < output.size) {
                output[outIndex++] = (triple and 0xFF).toByte()
            }
        }
        return output
    }

    private fun decodeChar(ch: Char): Int? {
        val code = ch.code
        if (code >= BASE64_URL_DECODE_TABLE.size) {
            return null
        }
        val value = BASE64_URL_DECODE_TABLE[code]
        return if (value >= 0) value else null
    }
}
