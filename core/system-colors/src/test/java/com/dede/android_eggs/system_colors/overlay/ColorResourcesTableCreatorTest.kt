package com.dede.android_eggs.system_colors.overlay

import org.junit.Assert.assertEquals
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ColorResourcesTableCreatorTest {

    @Test
    fun createTable_writesValidHeaderConfigAndColorEntries() {
        val entries = listOf(
            ColorResourceEntry(0x7F040002, "system_accent1_400", 0xFF112233.toInt()),
            ColorResourceEntry(0x7F040005, "system_accent3_500", 0xFF445566.toInt()),
        )
        val sdkVersion = 34
        val bytes = ColorResourcesTableCreator.create(
            packageName = "com.dede.android_eggs",
            colorEntries = entries,
            sdkVersion = sdkVersion,
        )

        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

        // ResTable_header
        assertEquals(0x0002.toShort(), buf.getShort(0)) // RES_TABLE_TYPE
        assertEquals(12.toShort(), buf.getShort(2)) // headerSize
        assertEquals(bytes.size, buf.getInt(4)) // total size
        assertEquals(1, buf.getInt(8)) // packageCount

        // Global empty ResStringPool_header at offset 12
        assertEquals(0x0001.toShort(), buf.getShort(12)) // RES_STRING_POOL_TYPE
        assertEquals(28.toShort(), buf.getShort(14))
        assertEquals(28, buf.getInt(16))
        assertEquals(0, buf.getInt(20)) // stringCount
        assertEquals(0, buf.getInt(24)) // styleCount

        // ResTable_package at offset 40
        val pkgStart = 40
        assertEquals(0x0200.toShort(), buf.getShort(pkgStart)) // RES_TABLE_PACKAGE_TYPE
        assertEquals(288.toShort(), buf.getShort(pkgStart + 2))
        val pkgSize = buf.getInt(pkgStart + 4)
        assertEquals(bytes.size - pkgStart, pkgSize)
        assertEquals(0x7F, buf.getInt(pkgStart + 8)) // packageId

        val typeStringsOffset = buf.getInt(pkgStart + 268)
        val keyStringsOffset = buf.getInt(pkgStart + 276)
        assertEquals(288, typeStringsOffset)

        val typePoolSize = buf.getInt(pkgStart + typeStringsOffset + 4)
        assertEquals(typeStringsOffset + typePoolSize, keyStringsOffset)
        val keyPoolSize = buf.getInt(pkgStart + keyStringsOffset + 4)

        // ResTable_typeSpec follows keyStringPool
        val typeSpecStart = pkgStart + keyStringsOffset + keyPoolSize
        assertEquals(0x0202.toShort(), buf.getShort(typeSpecStart))
        assertEquals(16.toShort(), buf.getShort(typeSpecStart + 2))
        val typeSpecSize = buf.getInt(typeSpecStart + 4)
        assertEquals(0x04, buf.get(typeSpecStart + 8).toInt() and 0xFF) // typeId
        val entryCount = buf.getInt(typeSpecStart + 12)
        assertEquals(6, entryCount) // maxEntryId (5) + 1
        assertEquals(16 + entryCount * 4, typeSpecSize)
        assertEquals(0, buf.getInt(typeSpecStart + 16 + 0 * 4))
        assertEquals(0x40000000, buf.getInt(typeSpecStart + 16 + 2 * 4))
        assertEquals(0x40000000, buf.getInt(typeSpecStart + 16 + 5 * 4))

        // ResTable_type follows ResTable_typeSpec
        val typeStart = typeSpecStart + typeSpecSize
        assertEquals(0x0201.toShort(), buf.getShort(typeStart))
        assertEquals(84.toShort(), buf.getShort(typeStart + 2))
        assertEquals(entryCount, buf.getInt(typeStart + 12))
        val entriesStart = buf.getInt(typeStart + 16)
        assertEquals(84 + entryCount * 4, entriesStart)

        // ResTable_config at typeStart + 20
        assertEquals(64, buf.getInt(typeStart + 20))
        assertEquals(sdkVersion.toShort(), buf.getShort(typeStart + 20 + 24))

        // Offsets table at typeStart + 84
        assertEquals(-1, buf.getInt(typeStart + 84 + 0 * 4))
        val offsetEntry2 = buf.getInt(typeStart + 84 + 2 * 4)
        val offsetEntry5 = buf.getInt(typeStart + 84 + 5 * 4)
        assertEquals(0, offsetEntry2)
        assertEquals(16, offsetEntry5)

        // Check actual Res_value colors
        val dataStart = typeStart + entriesStart
        assertEquals(0x1C.toByte(), buf.get(dataStart + offsetEntry2 + 11))
        assertEquals(0xFF112233.toInt(), buf.getInt(dataStart + offsetEntry2 + 12))
        assertEquals(0x1C.toByte(), buf.get(dataStart + offsetEntry5 + 11))
        assertEquals(0xFF445566.toInt(), buf.getInt(dataStart + offsetEntry5 + 12))
    }

    @Test
    fun createTable_skipsZeroAndFrameworkIds() {
        val bytes = ColorResourcesTableCreator.create(
            packageName = "com.dede.android_eggs",
            colorEntries = listOf(
                ColorResourceEntry(0, "invalid", 0xFF000000.toInt()),
                ColorResourceEntry(0x01060000, "android_sys", 0xFFFFFFFF.toInt()),
                ColorResourceEntry(0x7F040000, "system_accent1_0", 0xFFFFFFFF.toInt()),
            ),
            sdkVersion = 30,
        )
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(1, buf.getInt(8)) // only 0x7F package
    }
}
