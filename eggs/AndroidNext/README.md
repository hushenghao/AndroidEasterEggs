# AndroidNext (`:eggs:AndroidNext`)

Preview Easter egg module for the upcoming Android release (currently **Android 18 / Daifuku**). It is always included in `settings.gradle.kts`, and `:app` depends on it when `eggs.androidNext.enable=true` in `gradle.properties`.

## Module Structure

| Component | Package / File | Responsibility |
|---|---|---|
| Egg registration | `AndroidNextEasterEgg.kt` | Hilt DI bindings (`BaseEasterEgg`, `TimelineEvent`), target `VERSION`, and milestone months (`BETA_RELEASE_MONTH`, `PLATFORM_STABILITY_MONTH`, `RELEASE_MONTH`). |
| Snapshot preview | `StarfieldSnapshotProvider.kt`, `PlatLogoSnapshotProvider.kt` | Renders the Easter egg card preview (starfield backdrop + platlogo). |
| Timeline sheet | `AndroidNextTimelineDialog.kt` | Modal bottom sheet (`AndroidNextTimelineRoute`) with version header card, release status chip, schedule timeline, and release notes link. |
| Schedule models | `schedule/ScheduleModels.kt` | Colors (`ScheduleColors`), dimensions (`ScheduleDimens`), animation timing (`ScheduleTiming`), `@Immutable` `ScheduleLabels`, and `MilestoneRenderInfo`. |
| Schedule geometry & layout | `schedule/ScheduleGeometry.kt` | Builds and caches serpentine `Path` / `PathMeasure` tracks, `TextMeasurer` fitting layouts, bubble positions, and hit-test targets. |
| Schedule canvas drawer | `schedule/ScheduleCanvasDrawer.kt` | Pure `DrawScope` rendering layered into track segments, detail lines, track shimmer, and milestone nodes/bubbles. |
| Schedule artist | `schedule/AndroidScheduleArtist.kt` | Composable entry point, animation state ownership, tap interaction, expandable `MilestoneDetailCard`, and `@Preview` coverage. |

## Schedule Renderer Design Notes

- **Caching and zero-recomposition animations**:
  - Static `Path`, `PathMeasure`, `TextLayoutResult`, and `BubbleLayout` instances are built inside `remember` keys (`ScheduleGeometry` and `ScheduleMeasuredLayout`), avoiding per-frame allocations.
  - Entry growth and shimmer reuse a single `Path` instance via `PathMeasure.getSegment(...)`.
  - Animation `State<Float>` objects (`shimmerPhaseState`, `highlightStates`) and `Animatable` (`entryProgress`) are read inside the `Canvas` draw lambda so infinite shimmer and spring animations trigger redraws without recomposing `AndroidScheduleArtistContent`.
- **Responsive sizing and localization**:
  - Wide/landscape viewports cap canvas width at `ScheduleDimens.MaxCanvasWidthDp` (`420.dp`) and base height at `ScheduleDimens.MaxCanvasBaseHeightDp` (`280.dp`), centered horizontally.
  - The `Canvas` is wrapped in `LayoutDirection.Ltr` to keep the chronological serpentine direction consistent, while `MilestoneDetailCard` sits outside that provider so RTL locales render naturally.
  - `LocalInspectionMode.current` initializes `entryProgress` at `1f` and disables the infinite shimmer so Android Studio `@Preview`s render the completed timeline.

## Updating for the Next Android Version

When transitioning `:eggs:AndroidNext` to a new upcoming Android release:

1. Update `VERSION`, `RELEASE_YEAR`, `BETA_RELEASE_MONTH`, `PLATFORM_STABILITY_MONTH`, `RELEASE_MONTH`, and `TIMELINE_EVENT` in `AndroidNextEasterEgg.kt`.
2. Update `nickname_android_next` and `url_android_releases` in `src/main/res/values/android_next.xml`.
3. Replace or update the platlogo drawable (`android_18_platlogo.webp`).
4. Keep `src/main/res/values/strings.xml` and its Crowdin-managed `values-*/strings.xml` translations (all locales except `values-la-rLA`, matching source key order without blank lines) in sync if copy changes.
