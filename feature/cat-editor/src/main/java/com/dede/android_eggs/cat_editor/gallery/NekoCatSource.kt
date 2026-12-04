package com.dede.android_eggs.cat_editor.gallery

/**
 * Supported Neko Easter egg preference sources for the read-only cat gallery.
 */
internal enum class NekoCatSource(
    val prefFileName: String,
    val versionLabel: String,
    val sortOrder: Int,
) {
    TIRAMISU("T_mPrefs", "Android 13", 0),
    S("S_mPrefs", "Android 12", 1),
    R("R_mPrefs", "Android 11", 2),
    NOUGAT("N_mPrefs", "Android 7", 3),
}
