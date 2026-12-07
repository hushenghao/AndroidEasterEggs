package com.dede.basic.provider

import android.Manifest
import android.os.Build
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EggPrivacySpecTest {

    @Test
    fun `none spec is empty`() {
        assertTrue(EggPrivacySpec.NONE.isEmpty)
        assertEquals(EggPrivacySpec.ConsentPolicy.NONE, EggPrivacySpec.NONE.consentPolicy)
        assertTrue(EggPrivacySpec.NONE.runtimePermissions.isEmpty())
    }

    @Test
    fun `isEmpty reflects consentPolicy and runtimePermissions`() {
        assertFalse(EggPrivacySpec(consentPolicy = EggPrivacySpec.ConsentPolicy.PROMPT).isEmpty)
        assertFalse(EggPrivacySpec(consentPolicy = EggPrivacySpec.ConsentPolicy.REQUIRED).isEmpty)
        assertFalse(
            EggPrivacySpec(
                consentPolicy = EggPrivacySpec.ConsentPolicy.NONE,
                runtimePermissions = listOf(EggPrivacySpec.PermissionSpec.POST_NOTIFICATIONS),
            ).isEmpty
        )
    }

    @Test
    fun `post notifications applies on api 33 and above only`() {
        val spec = EggPrivacySpec(
            consentPolicy = EggPrivacySpec.ConsentPolicy.NONE,
            runtimePermissions = listOf(EggPrivacySpec.PermissionSpec.POST_NOTIFICATIONS),
        )
        assertFalse(spec.isEmpty)
        assertArrayEquals(emptyArray<String>(), spec.applicablePermissions(sdkInt = Build.VERSION_CODES.S_V2))
        assertArrayEquals(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            spec.applicablePermissions(sdkInt = Build.VERSION_CODES.TIRAMISU),
        )
    }

    @Test
    fun `legacy storage permission applies on api 28 and below only`() {
        val spec = EggPrivacySpec(
            consentPolicy = EggPrivacySpec.ConsentPolicy.NONE,
            runtimePermissions = listOf(EggPrivacySpec.PermissionSpec.WRITE_EXTERNAL_STORAGE_LEGACY),
        )
        assertArrayEquals(
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            spec.applicablePermissions(sdkInt = Build.VERSION_CODES.P),
        )
        assertArrayEquals(
            emptyArray<String>(),
            spec.applicablePermissions(sdkInt = Build.VERSION_CODES.Q),
        )
    }

    @Test
    fun `launchOnly filters out permissions not marked requestOnLaunch`() {
        val onLaunchPermission = EggPrivacySpec.PermissionSpec(
            permission = Manifest.permission.POST_NOTIFICATIONS,
            minSdk = Build.VERSION_CODES.TIRAMISU,
            requestOnLaunch = true,
        )
        val deferredPermission = EggPrivacySpec.PermissionSpec.WRITE_EXTERNAL_STORAGE_LEGACY
        val spec = EggPrivacySpec(
            consentPolicy = EggPrivacySpec.ConsentPolicy.REQUIRED,
            runtimePermissions = listOf(onLaunchPermission, deferredPermission),
        )

        assertArrayEquals(
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            spec.applicablePermissions(sdkInt = Build.VERSION_CODES.TIRAMISU, launchOnly = true),
        )
        assertArrayEquals(
            emptyArray<String>(),
            spec.applicablePermissions(sdkInt = Build.VERSION_CODES.P, launchOnly = true),
        )
    }

    @Test
    fun `default easter egg providePrivacySpec returns NONE`() {
        val egg = EasterEgg(
            iconRes = 0,
            nameRes = 0,
            nicknameRes = 0,
            version = AndroidVersion.TIRAMISU,
        )
        assertEquals(EggPrivacySpec.NONE, egg.providePrivacySpec())
    }
}
