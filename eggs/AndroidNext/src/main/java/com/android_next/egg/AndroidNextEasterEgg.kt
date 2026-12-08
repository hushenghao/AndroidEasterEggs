package com.android_next.egg

import android.content.Context
import android.view.View
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.dede.android_eggs.navigation.OverlayManager
import com.dede.basic.provider.AndroidVersion
import com.dede.basic.provider.BaseEasterEgg
import com.dede.basic.provider.EasterEgg
import com.dede.basic.provider.SnapshotProvider
import com.dede.basic.provider.TimelineEvent
import com.dede.basic.requireDrawable
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import java.time.Month
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AndroidNextEasterEgg {

    // Beta 1 shipped on 2026-12-03, Platform Stability is targeted for 2027-02,
    // and the final release window is 2027 Q2 (June is the last month of Q2).
    internal const val RELEASE_YEAR = 2027
    internal val BETA_RELEASE_MONTH = Month.DECEMBER
    internal val PLATFORM_STABILITY_MONTH = Month.FEBRUARY
    internal val RELEASE_MONTH = Month.JUNE

    private const val TIMELINE_EVENT = "Wow, Android 18."

    @StringRes
    private val NICKNAME_RES: Int = R.string.nickname_android_next

    @DrawableRes
    private val LOGO_RES: Int = R.drawable.android_18_platlogo

    @DrawableRes
    private val PLATLOGO_RES: Int = R.drawable.img_android_18

    @Provides
    @IntoSet
    @Singleton
    fun provideEasterEgg(overlayManager: OverlayManager): BaseEasterEgg {
        return object : EasterEgg(
            iconRes = LOGO_RES,
            nameRes = NICKNAME_RES,
            nicknameRes = NICKNAME_RES,
            version = AndroidVersion.DAIFUKU,
        ) {
            override fun onEasterEggAction(context: Context): Boolean {
                overlayManager.show(AndroidNextTimelineRoute)
                return true
            }

            override fun provideSnapshotProvider(): SnapshotProvider {
                return object : SnapshotProvider() {
                    override fun create(context: Context): View {
                        return ImageView(context).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            setImageDrawable(context.requireDrawable(PLATLOGO_RES))
                        }
                    }

                    override val includeBackground: Boolean = true
                }
            }

        }
    }

    @Provides
    @IntoSet
    @Singleton
    fun provideTimelineEvents(): List<TimelineEvent> {
        return listOf(
            TimelineEvent(
                year = RELEASE_YEAR,
                month = RELEASE_MONTH,
                version = AndroidVersion.NEXT,
                event = TIMELINE_EVENT,
            )
        )
    }
}
