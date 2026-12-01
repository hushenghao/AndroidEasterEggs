package com.dede.android_eggs.system_colors.overlay

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal data class ColorResourceEntry(
    val resId: Int,
    val name: String,
    val color: Int,
)

/**
 * Builds a minimal little-endian `resources.arsc` table in memory for
 * `ResourcesProvider.loadFromTable(...)` on API 30+, overriding `@color/system_*`
 * entries at runtime without reflection.
 */
internal object ColorResourcesTableCreator {

    private const val RES_STRING_POOL_TYPE: Short = 0x0001
    private const val RES_TABLE_TYPE: Short = 0x0002
    private const val RES_TABLE_PACKAGE_TYPE: Short = 0x0200
    private const val RES_TABLE_TYPE_TYPE: Short = 0x0201
    private const val RES_TABLE_TYPE_SPEC_TYPE: Short = 0x0202

    private const val TABLE_HEADER_SIZE: Short = 12
    private const val STRING_POOL_HEADER_SIZE: Short = 28
    private const val PACKAGE_HEADER_SIZE: Short = 288
    private const val TYPE_SPEC_HEADER_SIZE: Short = 16
    private const val TYPE_HEADER_SIZE: Short = 84
    private const val CONFIG_SIZE: Int = 64
    private const val CONFIG_SDK_VERSION_OFFSET: Int = 24

    private const val PACKAGE_NAME_CHAR_COUNT = 128
    private const val STRING_POOL_UTF8_FLAG = 1 shl 8
    private const val SPEC_PUBLIC = 0x40000000
    private const val ENTRY_FLAG_PUBLIC: Short = 0x0002
    private const val TYPE_INT_COLOR_ARGB8: Byte = 0x1C
    private const val NO_ENTRY = -1
    private const val ENTRY_BYTE_SIZE = 16

    fun create(
        packageName: String,
        colorEntries: List<ColorResourceEntry>,
        sdkVersion: Int,
    ): ByteArray {
        val packageGroups = colorEntries
            .filter {
                val packageId = (it.resId ushr 24) and 0xFF
                it.resId != 0 && packageId != 0 && packageId != 0x01
            }
            .groupBy { (it.resId ushr 24) and 0xFF }
            .toSortedMap()

        val globalStringPool = buildStringPool(emptyList())
        val packageChunks = packageGroups.map { (packageId, entries) ->
            buildPackageChunk(
                packageId = packageId,
                packageName = packageName,
                entries = entries,
                sdkVersion = sdkVersion,
            )
        }

        val totalSize = TABLE_HEADER_SIZE + globalStringPool.size + packageChunks.sumOf { it.size }
        val buffer = ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN)
        writeChunkHeader(buffer, RES_TABLE_TYPE, TABLE_HEADER_SIZE, totalSize)
        buffer.putInt(packageChunks.size)
        buffer.put(globalStringPool)
        for (chunk in packageChunks) {
            buffer.put(chunk)
        }
        return buffer.array()
    }

    private fun buildPackageChunk(
        packageId: Int,
        packageName: String,
        entries: List<ColorResourceEntry>,
        sdkVersion: Int,
    ): ByteArray {
        val typeGroups = entries
            .groupBy { (it.resId ushr 16) and 0xFF }
            .toSortedMap()

        val maxTypeId = typeGroups.keys.maxOrNull() ?: 1
        val typeNames = List(maxTypeId) { index ->
            val typeId = index + 1
            if (typeGroups.containsKey(typeId)) "color" else "?"
        }
        val typeStringPool = buildStringPool(typeNames)

        // Sort all entries across types so key indices are deterministic.
        val sortedEntries = entries.sortedBy { it.resId }
        val keyNames = sortedEntries.map { it.name }
        val keyIndexByResId = HashMap<Int, Int>(sortedEntries.size)
        sortedEntries.forEachIndexed { index, entry ->
            keyIndexByResId[entry.resId] = index
        }
        val keyStringPool = buildStringPool(keyNames)

        val typeChunks = ArrayList<ByteArray>(typeGroups.size * 2)
        for ((typeId, typeEntries) in typeGroups) {
            val sortedTypeEntries = typeEntries
                .distinctBy { it.resId and 0xFFFF }
                .sortedBy { it.resId and 0xFFFF }
            typeChunks += buildTypeSpecChunk(typeId, sortedTypeEntries)
            typeChunks += buildTypeChunk(typeId, sortedTypeEntries, keyIndexByResId, sdkVersion)
        }

        val typeStringsOffset = PACKAGE_HEADER_SIZE.toInt()
        val keyStringsOffset = typeStringsOffset + typeStringPool.size
        val totalSize = keyStringsOffset + keyStringPool.size + typeChunks.sumOf { it.size }

        val buffer = ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN)
        writeChunkHeader(buffer, RES_TABLE_PACKAGE_TYPE, PACKAGE_HEADER_SIZE, totalSize)
        buffer.putInt(packageId)

        val nameBytes = ByteArray(PACKAGE_NAME_CHAR_COUNT * 2)
        val charCount = packageName.length.coerceAtMost(PACKAGE_NAME_CHAR_COUNT - 1)
        val nameBuffer = ByteBuffer.wrap(nameBytes).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until charCount) {
            nameBuffer.putShort(packageName[i].code.toShort())
        }
        buffer.put(nameBytes)

        buffer.putInt(typeStringsOffset)
        buffer.putInt(0) // lastPublicType
        buffer.putInt(keyStringsOffset)
        buffer.putInt(0) // lastPublicKey
        buffer.putInt(0) // typeIdOffset

        buffer.put(typeStringPool)
        buffer.put(keyStringPool)
        for (chunk in typeChunks) {
            buffer.put(chunk)
        }
        return buffer.array()
    }

    private fun buildTypeSpecChunk(
        typeId: Int,
        sortedEntries: List<ColorResourceEntry>,
    ): ByteArray {
        val maxEntryId = sortedEntries.lastOrNull()?.let { it.resId and 0xFFFF } ?: 0
        val entryCount = maxEntryId + 1
        val flags = IntArray(entryCount)
        for (entry in sortedEntries) {
            flags[entry.resId and 0xFFFF] = SPEC_PUBLIC
        }

        val totalSize = TYPE_SPEC_HEADER_SIZE + entryCount * 4
        val buffer = ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN)
        writeChunkHeader(buffer, RES_TABLE_TYPE_SPEC_TYPE, TYPE_SPEC_HEADER_SIZE, totalSize)
        buffer.put(typeId.toByte())
        buffer.put(0.toByte()) // res0
        buffer.putShort(0) // res1
        buffer.putInt(entryCount)
        for (flag in flags) {
            buffer.putInt(flag)
        }
        return buffer.array()
    }

    private fun buildTypeChunk(
        typeId: Int,
        sortedEntries: List<ColorResourceEntry>,
        keyIndexByResId: Map<Int, Int>,
        sdkVersion: Int,
    ): ByteArray {
        val maxEntryId = sortedEntries.lastOrNull()?.let { it.resId and 0xFFFF } ?: 0
        val entryCount = maxEntryId + 1
        val entriesStart = TYPE_HEADER_SIZE + entryCount * 4
        val totalSize = entriesStart + sortedEntries.size * ENTRY_BYTE_SIZE

        val offsets = IntArray(entryCount) { NO_ENTRY }
        sortedEntries.forEachIndexed { index, entry ->
            offsets[entry.resId and 0xFFFF] = index * ENTRY_BYTE_SIZE
        }

        val buffer = ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN)
        writeChunkHeader(buffer, RES_TABLE_TYPE_TYPE, TYPE_HEADER_SIZE, totalSize)
        buffer.put(typeId.toByte())
        buffer.put(0.toByte()) // flags
        buffer.putShort(0) // reserved
        buffer.putInt(entryCount)
        buffer.putInt(entriesStart)

        val config = ByteArray(CONFIG_SIZE)
        val configBuffer = ByteBuffer.wrap(config).order(ByteOrder.LITTLE_ENDIAN)
        configBuffer.putInt(0, CONFIG_SIZE)
        configBuffer.putShort(CONFIG_SDK_VERSION_OFFSET, sdkVersion.toShort())
        buffer.put(config)

        for (offset in offsets) {
            buffer.putInt(offset)
        }

        for (entry in sortedEntries) {
            val keyIndex = keyIndexByResId.getValue(entry.resId)
            // ResTable_entry (8 bytes)
            buffer.putShort(8) // size
            buffer.putShort(ENTRY_FLAG_PUBLIC)
            buffer.putInt(keyIndex)
            // Res_value (8 bytes)
            buffer.putShort(8) // size
            buffer.put(0.toByte()) // res0
            buffer.put(TYPE_INT_COLOR_ARGB8)
            buffer.putInt(entry.color)
        }

        return buffer.array()
    }

    private fun buildStringPool(strings: List<String>): ByteArray {
        if (strings.isEmpty()) {
            val buffer = ByteBuffer.allocate(STRING_POOL_HEADER_SIZE.toInt())
                .order(ByteOrder.LITTLE_ENDIAN)
            writeChunkHeader(
                buffer,
                RES_STRING_POOL_TYPE,
                STRING_POOL_HEADER_SIZE,
                STRING_POOL_HEADER_SIZE.toInt(),
            )
            buffer.putInt(0) // stringCount
            buffer.putInt(0) // styleCount
            buffer.putInt(0) // flags
            buffer.putInt(STRING_POOL_HEADER_SIZE.toInt()) // stringsStart
            buffer.putInt(0) // stylesStart
            return buffer.array()
        }

        val offsets = IntArray(strings.size)
        val encoded = ByteArrayOutputStream()
        for (i in strings.indices) {
            offsets[i] = encoded.size()
            val str = strings[i]
            val utf8 = str.toByteArray(Charsets.UTF_8)
            writeUtf8Length(encoded, str.length)
            writeUtf8Length(encoded, utf8.size)
            encoded.write(utf8)
            encoded.write(0)
        }
        while (encoded.size() % 4 != 0) {
            encoded.write(0)
        }
        val stringBytes = encoded.toByteArray()
        val stringsStart = STRING_POOL_HEADER_SIZE + offsets.size * 4
        val totalSize = stringsStart + stringBytes.size

        val buffer = ByteBuffer.allocate(totalSize).order(ByteOrder.LITTLE_ENDIAN)
        writeChunkHeader(buffer, RES_STRING_POOL_TYPE, STRING_POOL_HEADER_SIZE, totalSize)
        buffer.putInt(strings.size)
        buffer.putInt(0) // styleCount
        buffer.putInt(STRING_POOL_UTF8_FLAG)
        buffer.putInt(stringsStart)
        buffer.putInt(0) // stylesStart
        for (offset in offsets) {
            buffer.putInt(offset)
        }
        buffer.put(stringBytes)
        return buffer.array()
    }

    private fun writeUtf8Length(out: ByteArrayOutputStream, length: Int) {
        if (length > 0x7F) {
            out.write(0x80 or ((length ushr 8) and 0x7F))
            out.write(length and 0xFF)
        } else {
            out.write(length)
        }
    }

    private fun writeChunkHeader(
        buffer: ByteBuffer,
        type: Short,
        headerSize: Short,
        size: Int,
    ) {
        buffer.putShort(type)
        buffer.putShort(headerSize)
        buffer.putInt(size)
    }
}
