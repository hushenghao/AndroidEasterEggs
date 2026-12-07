package com.dede.basic.provider

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build

/**
 * Declarative privacy contract for an [EasterEgg], consumed by the launcher and privacy audits
 * to determine launch-time consent behavior and runtime permission metadata.
 */
data class EggPrivacySpec @JvmOverloads constructor(
    val consentPolicy: ConsentPolicy = ConsentPolicy.NONE,
    val runtimePermissions: List<PermissionSpec> = emptyList(),
) {
    /**
     * Controls how privacy policy consent is handled before launching an [EasterEgg].
     */
    enum class ConsentPolicy {
        /** Do not prompt or block at launch; in-egg checks still gate sensitive actions. */
        NONE,

        /** Prompt with the welcome/privacy dialog if not yet agreed, but proceed either way. */
        PROMPT,

        /** Require privacy policy agreement before launching the egg. */
        REQUIRED,
    }

    /**
     * Runtime permission metadata scoped by SDK range and request timing.
     *
     * When [requestOnLaunch] is `false`, the entry is metadata-only and the permission is requested
     * later at the actual feature trigger or via an `ActivityAction`. When `true`, the launcher
     * requests it right after starting the egg if privacy consent has been granted.
     */
    data class PermissionSpec @JvmOverloads constructor(
        val permission: String,
        val minSdk: Int = Build.VERSION_CODES.BASE,
        val maxSdk: Int = Int.MAX_VALUE,
        val requestOnLaunch: Boolean = false,
    ) {
        fun isApplicable(sdkInt: Int = Build.VERSION.SDK_INT): Boolean {
            return sdkInt in minSdk..maxSdk
        }

        companion object {
            @SuppressLint("InlinedApi")
            @JvmField
            val POST_NOTIFICATIONS = PermissionSpec(
                permission = Manifest.permission.POST_NOTIFICATIONS,
                minSdk = Build.VERSION_CODES.TIRAMISU,
                requestOnLaunch = false,
            )

            @JvmField
            val WRITE_EXTERNAL_STORAGE_LEGACY = PermissionSpec(
                permission = Manifest.permission.WRITE_EXTERNAL_STORAGE,
                maxSdk = Build.VERSION_CODES.P,
                requestOnLaunch = false,
            )
        }
    }

    /**
     * Returns permissions applicable to [sdkInt], optionally filtered to those with
     * [PermissionSpec.requestOnLaunch] enabled.
     */
    fun applicablePermissions(
        sdkInt: Int = Build.VERSION.SDK_INT,
        launchOnly: Boolean = false,
    ): Array<String> {
        return runtimePermissions
            .filter { it.isApplicable(sdkInt) && (!launchOnly || it.requestOnLaunch) }
            .map { it.permission }
            .toTypedArray()
    }

    val isEmpty: Boolean
        get() = consentPolicy == ConsentPolicy.NONE && runtimePermissions.isEmpty()

    companion object {
        @JvmField
        val NONE = EggPrivacySpec()
    }
}
