package com.android_t.egg

import com.dede.basic.provider.AndroidVersion

import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi
import com.android_t.egg.neko.NekoControlsService
import com.android_t.egg.widget.PaintChipsActivity
import com.android_t.egg.widget.PaintChipsWidget
import com.dede.basic.provider.BaseEasterEgg
import com.dede.basic.provider.ComponentProvider
import com.dede.basic.provider.EasterEgg
import com.dede.basic.provider.EasterEggGroup
import com.dede.basic.provider.EasterEggProvider
import com.dede.basic.provider.EggPrivacySpec
import com.dede.basic.provider.SnapshotProvider
import com.dede.basic.provider.TimelineEvent
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import java.time.Month
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AndroidTEasterEgg : EasterEggProvider, ComponentProvider {

    @Provides
    @IntoSet
    @Singleton
    override fun provideEasterEgg(): BaseEasterEgg {
        return EasterEggGroup(
            object : EasterEgg(
                iconRes = R.drawable.t_android_logo,
                nameRes = R.string.t_egg_name,
                nicknameRes = R.string.t_android_nickname,
                version = AndroidVersion.TIRAMISU,
                actionClass = PlatLogoActivity::class.java
            ) {
                override fun provideSnapshotProvider(): SnapshotProvider {
                    return com.android_t.egg.SnapshotProvider()
                }

                override fun providePrivacySpec(): EggPrivacySpec {
                    return EggPrivacySpec(
                        consentPolicy = EggPrivacySpec.ConsentPolicy.NONE,
                        runtimePermissions = listOf(
                            EggPrivacySpec.PermissionSpec.POST_NOTIFICATIONS,
                            EggPrivacySpec.PermissionSpec.WRITE_EXTERNAL_STORAGE_LEGACY,
                        ),
                    )
                }
            },
            object : EasterEgg(
                iconRes = R.drawable.t_android_logo_beta,
                nameRes = R.string.t_egg_name,
                nicknameRes = R.string.t_android_nickname_beta,
                version = AndroidVersion.T_BETA,
                actionClass = com.android_t.egg.beta.PlatLogoActivity::class.java,
            ) {
                override fun provideSnapshotProvider(): SnapshotProvider {
                    return com.android_t.egg.beta.SnapshotProvider()
                }
            }
        )
    }

    @Provides
    @IntoSet
    @Singleton
    override fun provideTimelineEvents(): List<TimelineEvent> {
        return listOf(
            // Release date source: Android Developers Blog, "The Beta for Android 13 is out now: Android 13 Beta 1" (2022-04-26).
            // https://android-developers.googleblog.com/2022/04/android-13-beta-1-blog.html
            TimelineEvent(
                2022, Month.APRIL,
                AndroidVersion.T_BETA,
                "T Beta.\nBeta released in April 2022."
            ),
            TimelineEvent(
                2022, Month.SEPTEMBER,
                AndroidVersion.TIRAMISU,
                "Tiramisu."
            )
        )
    }

    @Provides
    @IntoSet
    @Singleton
    override fun provideComponent(): ComponentProvider.Component {
        return object : ComponentProvider.Component(
            iconRes = R.drawable.t_ic_fullcat_icon,
            nameRes = R.string.t_egg_name,
            nicknameRes = R.string.t_android_nickname,
            version = AndroidVersion.TIRAMISU
        ) {
            @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.R)
            override fun isSupported(): Boolean {
                return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
            }

            @RequiresApi(Build.VERSION_CODES.R)
            override fun isEnabled(context: Context): Boolean {
                val cn = ComponentName(context, NekoControlsService::class.java)
                return cn.isEnabled(context)
            }

            @RequiresApi(Build.VERSION_CODES.R)
            override fun setEnabled(context: Context, enable: Boolean) {
                val cns = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.R) {
                    arrayOf(
                        ComponentName(context, NekoControlsService::class.java),
                        ComponentName(context, PaintChipsActivity::class.java),
                        ComponentName(context, PaintChipsWidget::class.java)
                    )
                } else {
                    arrayOf(
                        ComponentName(context, NekoControlsService::class.java)
                    )
                }
                for (cn in cns) {
                    cn.setEnable(context, enable)
                }
            }
        }
    }
}