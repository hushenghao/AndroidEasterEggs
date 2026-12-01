package com.android_k.egg;

import com.dede.basic.provider.AndroidVersion;

import static com.dede.basic.provider.TimelineEvent.timelineEvent;

import android.content.ComponentName;
import android.content.Context;

import androidx.annotation.NonNull;

import com.dede.basic.provider.BaseEasterEgg;
import com.dede.basic.provider.ComponentProvider.Component;
import com.dede.basic.provider.EasterEgg;
import com.dede.basic.provider.EasterEggGroup;
import com.dede.basic.provider.SnapshotProvider;
import com.dede.basic.provider.TimelineEvent;

import java.util.List;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoSet;

@Module
@InstallIn(SingletonComponent.class)
public class AndroidKitKatEasterEgg {

    @NonNull
    @IntoSet
    @Provides
    @Singleton
    public static BaseEasterEgg provideEasterEgg() {
        return new EasterEggGroup(
                new EasterEgg(
                        R.drawable.k_android_logo,
                        R.string.k_dessert_case,
                        R.string.k_android_nickname,
                        AndroidVersion.KITKAT,
                        PlatLogoActivity.class,
                        List.of(AndroidVersion.KITKAT_WATCH)
                ) {
                    @Override
                    public SnapshotProvider provideSnapshotProvider() {
                        return new com.android_k.egg.SnapshotProvider();
                    }
                },
                new EasterEgg(
                        R.drawable.k_platlogo_preview,
                        R.string.k_key_lime_pie,
                        R.string.k_preview_nickname,
                        AndroidVersion.KITKAT_PREVIEW,
                        com.android_k.egg.preview.PlatLogoActivity.class
                ) {
                    @Override
                    public com.android_k.egg.preview.SnapshotProvider provideSnapshotProvider() {
                        return new com.android_k.egg.preview.SnapshotProvider();
                    }
                }
        );
    }

    @NonNull
    @IntoSet
    @Provides
    @Singleton
    public static Component provideComponent() {
        return new Component(
                R.drawable.k_platlogo,
                R.string.k_dessert_case,
                R.string.k_android_nickname,
                AndroidVersion.KITKAT, List.of(AndroidVersion.KITKAT_WATCH)
        ) {
            @Override
            public boolean isSupported() {
                return true;
            }

            @Override
            public boolean isEnabled(@NonNull Context context) {
                ComponentName cn = new ComponentName(context, DessertCaseDream.class);
                return Component.isEnabled(cn, context);
            }

            @Override
            public void setEnabled(@NonNull Context context, boolean enable) {
                ComponentName cn = new ComponentName(context, DessertCaseDream.class);
                Component.setEnable(cn, context, enable);
            }
        };
    }

    @IntoSet
    @Provides
    @Singleton
    @NonNull
    public static List<TimelineEvent> provideTimelineEvents() {
        TimelineEvent e2 = timelineEvent(
                AndroidVersion.KITKAT,
                "K.\nReleased publicly as Android 4.4 in October 2013."
        );
        e2.setAndroidLogo(R.drawable.k_android_logo_2014_2015);
        return List.of(
                timelineEvent(
                        AndroidVersion.KITKAT_WATCH,
                        "K for watches.\nReleased publicly as Android 4.4W in June 2014."
                ),
                // Release date source: AOSP commit 06c0e408 "OK, now it's a release." (2013-08-08).
                // https://android.googlesource.com/platform/frameworks/base/+/06c0e408
                timelineEvent(
                        AndroidVersion.KITKAT_PREVIEW,
                        "K Preview.\nKey Lime Pie preview build in August 2013."
                ),
                e2
        );
    }
}
