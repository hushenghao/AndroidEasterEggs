# Changelog

### Unreleased

- Show a "Not yet playable" chip on unplayable development-stage Easter egg cards and add status details with active milestone highlighting to the Android 18 timeline dialog [#1068](https://github.com/hushenghao/AndroidEasterEggs/issues/1068)

### v5.8.3 (2026-12-14)

- Add Material You egg colors to Android 10 and fix it following system colors when disabled [#861](https://github.com/hushenghao/AndroidEasterEggs/issues/861)
- Add tap-to-randomize water level to the Android 11-13 Cat Controls water bowl [#1066](https://github.com/hushenghao/AndroidEasterEggs/issues/1066)
- Fix a crash on Android 7.1 and below when the device time zone has no DST transitions in the queried year [#1067](https://github.com/hushenghao/AndroidEasterEggs/issues/1067)

### v5.8.2 (2026-12-11)

- Add speed-sensitive strokes with tapered tips to the Android 9 Paint egg
- Fix Android 9 Paint egg strokes being too thin or too thick, and the initial brush not matching the brush button

### v5.8.1 (2026-12-11)

- Support lightweight Markdown rendering in the FOSS update dialog
- Enhance the Android 18 timeline dialog with path animations, tap-to-inspect milestone descriptions, a status chip, and landscape sizing
- Fix FOSS update dialog unable to scroll vertically on long changelogs and cap its maximum height
- Open FOSS update download links in the system browser
- Fix Android 18 timeline dialog logo edge clipping

### v5.8.0 (2026-12-08)

- Add Android 18 (Daifuku) timeline
- Add custom egg maker with icons, effects, and backgrounds [#1012](https://github.com/hushenghao/AndroidEasterEggs/issues/1012)
- Add Cat gallery search for Neko and favorites [#1057](https://github.com/hushenghao/AndroidEasterEggs/issues/1057)
- Add Material You colors to Jelly Bean egg
- Support hex input in color picker [#1053](https://github.com/hushenghao/AndroidEasterEggs/issues/1053)
- Fix egg colors following app color source
- Fix missing preview and Beta egg release dates
- Fix snapshot distortion and overlap at small sizes
- Rework theme color picker to hue-only
- Improve privacy consent and permission handling [#1058](https://github.com/hushenghao/AndroidEasterEggs/issues/1058)

### v5.7.0 (2026-11-24)

- Add Android App Functions support (Android 16+)
- Add GitHub Pages
- Add local egg play statistics
- Add a slider for highlighted egg count
- Add a subtle logo backdrop to the home egg cards
- Improve app startup time with Baseline Profiles
- Fix QPR API level range display (e.g. 36–36.1) and add Android 17.2
- Migrate clock and date handling to java.time (core library desugaring)
- Complete translations across all modules
- Upgrade project dependencies

### v5.6.0 (2026-10-20)

- Add restore defaults to data backup
- Adapt home settings drawer for large screens
- Blur the screen behind the snapshot preview
- Add voice search to the home search bar
- Search eggs with keywords in any order
- Improve Play review prompt timing
- Add a GitHub star prompt to F-Droid
- Fix preview easter egg API level display
- Upgrade min supported version to Android 7.0
- Rework the color picker with a square palette and preset swatches
- Upgrade project dependencies

### v5.5.0 (2026-09-08)

- Get wallpaper colors for dynamic color on unsupported devices
- Adapt the home settings drawer for large screens
- Add print support to the Cat Editor
- Fix the Cat Editor's favorite records crash issue [#688](https://github.com/hushenghao/AndroidEasterEggs/issues/688)
- Sync Android 17 Landroid word pool with upstream AOSP
- Use a static splash icon below Android 12 to avoid animation jank
- Sync the in-app night mode to the system, so the splash screen follows the theme setting on Android 12+
- Code cleanup and refactoring

### v5.4.0 (2026-08-04)

- Add shadow/glow effect to cat editor drawing
- Base eggs support add shortcut
- Neko controls widget use system color
- Change icon shape sort
- Merge alpha track into beta, remove experimental version UI
- Remove zoom animation from version check update button
- Code cleanup and refactoring

### v5.3.0 (2026-07-15)

- Add custom seed color theme generation
- Add more SplashScreen icon
- Add data backup and restore feature
- Fix landroid camera zoom not resetting after exiting autopilot [#913](https://github.com/hushenghao/AndroidEasterEggs/issues/913)

### v5.2.0 (2026-07-01)

- Add Android base version egg [#879](https://github.com/hushenghao/AndroidEasterEggs/issues/879)
- Fix MIUI dark theme [#898](https://github.com/hushenghao/AndroidEasterEggs/issues/898) [#899](https://github.com/hushenghao/AndroidEasterEggs/issues/899)
- Known issue fixes

### v5.1.0 (2026-06-26)

- Fix Android 17 "In Space" notification not dismissed after exiting game [#883](https://github.com/hushenghao/AndroidEasterEggs/issues/883)
- Known issue fixes

### v5.0.0 (2026-06-17)

- Sync Android 17 Egg [#791](https://github.com/hushenghao/AndroidEasterEggs/issues/791)
- Known issue fixes

### v4.5.1 (2026-05-07)

- Add option to change app icon [#828](https://github.com/hushenghao/AndroidEasterEggs/issues/828)
- Add analog clock widget dial styles
- Neko controls widget add day theme
- Update App icon [#826](https://github.com/hushenghao/AndroidEasterEggs/issues/826)
- Update splash screen icon
- Android 16 Landroid add progress notifications as live updates [#829](https://github.com/hushenghao/AndroidEasterEggs/issues/829)
- Known issue fixes

### v4.5.0 (2026-04-20)

- Add Android 17 Platlogo (Decompiled version) 🎉🎉🎉[#822](https://github.com/hushenghao/AndroidEasterEggs/issues/822)
- Add Neko Controls Widget [#804](https://github.com/hushenghao/AndroidEasterEggs/issues/804)
- Add Android T beta Egg [#805](https://github.com/hushenghao/AndroidEasterEggs/issues/805)
- Add Android M preview Egg [#790](https://github.com/hushenghao/AndroidEasterEggs/issues/790)
- Add Android N preview Egg [#809](https://github.com/hushenghao/AndroidEasterEggs/issues/809)
- Add Android K preview Egg [#801](https://github.com/hushenghao/AndroidEasterEggs/issues/801)
- Add Bulgarian translations [#814](https://github.com/hushenghao/AndroidEasterEggs/issues/814)
- Make Analog clock widget configurable
- Easter Egg item add swipe guide
- Cat Editor add zoom haptic feedback
- Fix search bar software keyboard not show automatically
- Fix check update network error crash [#797](https://github.com/hushenghao/AndroidEasterEggs/issues/797)
- Known issue fixes

### v4.4.4 (2026-03-24)

- Add more Icon shapes
- Add Android ICS Preview Easter Egg
- Add Android Honeycomb new Platlogo
- Add Widgets pref
- Known issue fixes
- Upgrade project dependencies
- Update translations

### v4.4.3 (2026-03-09)

- Add Android 17 Plotlogo
- Known issue fixes
- Upgrade project dependencies
- Update translations

### v4.4.2 (2026-02-24)

- Fix Quares drawable not found exception
- Optimize the Cat random number generation algorithm
- Upgrade project dependencies
- Known issue fixes
- Update translations

### v4.4.1 (2026-02-06)

- Migrate to Navigation3
- Fix the failure of black mode after restart [#739](https://github.com/hushenghao/AndroidEasterEggs/issues/739)
- Update translations
- Upgrade project dependencies

### v4.4.0 (2026-02-06)

- Add Android L Preview Easter Egg [#714](https://github.com/hushenghao/AndroidEasterEggs/issues/714)
- Add Platlogo snapshot preview
- Add app update check
- Add new Icon shape
- Timeline add Android logo
- Optimization Cat Editor options panel
- Fix Timeline list scroll gesture conflicts [#654](https://github.com/hushenghao/AndroidEasterEggs/issues/654)
- Upgrade the minimum supported version to Android 6.0
- Update translations
- Upgrade project dependencies

### v4.3.1 (2025-12-01)

- Cat Editor add slide options panel
- Remove dependency FreeReflection
- Fix Cat Editor room schema [#688](https://github.com/hushenghao/AndroidEasterEggs/issues/688)
- Update translations

### v4.3.0 (2025-11-28)

- Add no Easter egg toast for Android 2.2
- Add Cat Editor mirror mode and zoom control
- Update translations
- Upgrade project dependencies

### v4.2.0 (2025-08-25)

- Use Composable wavy line
- Fix Landroid spaceship landing enter planet interior [#640](https://github.com/hushenghao/AndroidEasterEggs/issues/640)
- Fix Android 16 Landroid status bar color
- Fix Rocket Launcher scale in animation
- Remove Telegram group entrance
- Upgrade project dependencies

### v4.1.0 (2025-07-07)

- Add SplashScreen support Android 12 below system
- Fix Android Q Easter Egg 'one' text rotation animation [#587](https://github.com/hushenghao/AndroidEasterEggs/issues/587)
- Fix Android 16 Easter Egg get dessert code crash on Android 8.1 [#597](https://github.com/hushenghao/AndroidEasterEggs/issues/597)

### v4.0.0 (2025-06-19)

- Add Android 16 Easter Egg 🎉🎉🎉
- Add Cat Editor seed input [#545](https://github.com/hushenghao/AndroidEasterEggs/issues/545)
- Add Cat Editor svg export
- Add to favorites in Cat Editor
- Add Bengali translation, Thanks for [@ChildishRifty7](https://github.com/childishrifty7) 's contribution
- Rocket Launcher add icon collection selection [#554](https://github.com/hushenghao/AndroidEasterEggs/issues/554)
- Add Cat Editor, Rocket Launcher shortcuts [#550](https://github.com/hushenghao/AndroidEasterEggs/issues/550)
- Cat Editor bottom menu bar optimization
- Fix Cat Editor problems [#522](https://github.com/hushenghao/AndroidEasterEggs/issues/522) [#37138664](https://issuetracker.google.com/issues/37138664)
- Fix NekoLand safe space [#566](https://github.com/hushenghao/AndroidEasterEggs/issues/566)
- Upgrade project dependencies

### v3.4.0 (2025-04-23)

- Add Cat Editor 🎉🎉🎉
- Update Android 12, 13 AnalogClock clock impl
- EdgeToEdge mode is enabled on the Easter Egg pages
- Project Navigation graph migration
- Fix Android 15 Landroid not fullscreen [#505](https://github.com/hushenghao/AndroidEasterEggs/issues/505)
- Fix Platlogo wallpaper theme finish animation
- Upgrade project dependencies
- Known issue fixes

### v3.3.0 (2024-12-20)

- Add Rocket Launcher Easter Egg [#286](https://github.com/hushenghao/AndroidEasterEggs/issues/286)
- Optimize the setting of theme logic
- Optimize APK file size
- Project modularization
- Upgrade project dependencies

### v3.2.0 (2024-12-03)

- Add Android 16 preview
- Add 'Animator duration scale' check alert
- New Welcome alert UI
- Update App theme colors
- Update App monochrome logo
- Update Android release timeline dialog 
- Fix Android U platlogo
- Project modularization
- Upgrade project dependencies

### v3.1.0 (2024-10-17)

- Add Beta version track
- Fix Android MLand safely space
- Fix Android M Easter Egg players color [#387](https://github.com/hushenghao/AndroidEasterEggs/issues/387)
- Fix Android K Dessert Case does not cover the full screen [#349](https://github.com/hushenghao/AndroidEasterEggs/issues/349)
- Upgrade project dependencies

### v3.0.1 (2024-09-26)

- Fix Android 15 Easter Egg add flag crash on Android 8.1 [#384](https://github.com/hushenghao/AndroidEasterEggs/issues/384)
- Upgrade project dependencies

### v3.0.0 (2024-09-18)

- Add Android 15 Easter Egg Landroid
- Update App logo, use Android 15 Easter Egg logo
- Update Android 14 Easter Egg name
- Update EasterEggs analog clock widget click behavior [#348](https://github.com/hushenghao/AndroidEasterEggs/issues/348)
- Update SplashScreen Icon
- Fix missing Android JellyBean in the timeline
- Update translations
- Upgrade project dependencies

### v2.6.3 (2024-08-09)

- Add Android 15 Easter Egg Preview (Internally called Android 14 Easter egg)
- Add Burmese translation
- Upgrade project dependencies

### v2.6.2 (2024-07-22)

- Fix large screen device crash [#349857231](https://issuetracker.google.com/issues/349857231)
- Update Turkish translation

### v2.6.1 (2024-07-17)

- Remove App upgrade check [#317](https://github.com/hushenghao/AndroidEasterEggs/issues/317)
- Known issue fixes

### v2.6.0 (2024-07-16)

- Add App upgrade check
- Add BuildType bubble display
- Fix DateFormatter pattern
- Update the Analog clock widget dial
- Upgrade project dependencies

### v2.5.1 (2024-05-27)

- Fix Timeline BottomModalSheet crash [#250](https://github.com/hushenghao/AndroidEasterEggs/issues/250)
- Fix JellyBean and IceCreamSandwich image density [#256](https://github.com/hushenghao/AndroidEasterEggs/issues/256)
- Upgrade project dependencies
- Known issue fixes

### v2.5.0 (2024-04-30)

- Add Github Discussions entrance
- Add Telegram group entrance
- Fix Vector drawable on Android 5
- Fix Settings ModalDrawerSheet inserts [#212](https://github.com/hushenghao/AndroidEasterEggs/issues/212)
- Fix ripple animation when Settings item is pressed

### v2.4.1 (2024-03-14)

- New Settings UI 🎉
- Waiting Android Vanilla Ice Cream
- Fix Settings ModalDrawerSheet width [#211](https://github.com/hushenghao/AndroidEasterEggs/issues/211)

### v2.4.0 (2024-03-14)

- New Settings UI 🎉
- Waiting Android Vanilla Ice Cream
- Added Random Platlogo on Android U Egg
- Added Tamil translation
- Added Romania translation
- Added Swedish translation
- Uniform PlatLogo pages theme style
- Optimizing Android M Egg performance issues [#164](https://github.com/hushenghao/AndroidEasterEggs/issues/164)

### v2.3.0 (2024-01-30)

- New Card UI
- Added Retain recent Egg tasks Switch
- Added Czech translation
- Optimize Setting prefs [#142](https://github.com/hushenghao/AndroidEasterEggs/issues/142)
- Optimize the language selection dialog
- Fix Search IME action crash [#135](https://github.com/hushenghao/AndroidEasterEggs/issues/135)
- Fix Neko cats index OOB [#150](https://github.com/hushenghao/AndroidEasterEggs/issues/150)

### v2.2.2 (2023-12-23)

- Fix Guide page layout [#116](https://github.com/hushenghao/AndroidEasterEggs/issues/116)
- Migrate kapt to KSP
- Fix Android ICS egg abnormal finish
- Fix F-Droid Reproducible Builds

### v2.2.1 (2023-11-25)

- Fix F-Droid Reproducible Builds
- Fix Surface color [#112](https://github.com/hushenghao/AndroidEasterEggs/issues/112)

### v2.2.0 (2023-11-25)

- Added crash report
- Refactored with Compose
- Added Component Manager Settings
- Added Portuguese (Brazilian) translation
- Optimized easter egg search
- Known issue fixes

### v2.1.0 (2023-10-25)

- Use Android Q internal code name
- Added Japanese translation
- Added French translation
- Added Korean translation
- Added Dutch translation
- Added Greek translation
- Added Vietnamese translation
- Added Hungarian translation
- Added Finnish translation
- Added Thai translation
- Added Norwegian translation
- Added Filipino translation
- Added Lao translation
- Fix Android O

### v2.0.0 (2023-10-08)

- Add Android 14 Easter Eggs
- Add Portuguese translations
- Add Indonesia translations
- Add Arabic translations
- Add Croatian translations
- Add Polish translations
- Add Ukrainian translations
- Add Turkish translations
- Fix Spanish translations
- Fix Egg Group Icon Visual Effects
- Feature optimization

### v1.9.7 (2023-09-02)

- Add Italian translations
- Add Germany translations
- Add Spanish translations
- Add Analog clock widget
- Add welcome page
- Add App share
- Feature optimization
- Fix Vector drawable on Android 7.1

### v1.9.6 (2023-08-05)

- Android 14 icons
- Added the language region switching function
- Added Russian translation
- Added Egg search function
- Added OLED night theme
- Optimize Android Timeline
- Optimize sideslip to add shortcuts
- Optimize task stack management
- Optimize APK file size
- Fix Android Q Easter egg, on Android L devices

### v1.9.5 (2023-07-13)

- Added Android 14 Easter Egg (decompiled)🎉
- Added shortcut support to Android 5.0
- Add Chinese Traditional
- Optimized predictive return gesture animation
- Fix known issues and optimize performance

### v1.9.4 (2023-06-17)

- Added visual action for Icons 🎉
- Added Android timeline
- Added predictive return gesture animation
- Optimize folding screen devices 💻
- Other function optimization

### v1.9.3 (2023-04-04)

- New UI 🎉
- Enhanced Settings
- Optimize the APK size
- Other function optimization

### v1.9.2 (2023-03-07)

- Optimized egg ICONS
- Enhanced Settings
- Streamlined T-Rex Run!
- Other function optimization

### v1.9.1 (2023-03-05)

- Optimized egg ICONS
- Enhanced Settings
- Streamlined T-Rex Run!
- Other function optimization

### v1.9.0 (2023-02-06)

- Fix known problems
- Add to F-Droid
- Add Google Chrome T-Rex Run! in 3D

### v1.8.0 (2022-11-09)

- Config fastlane
- Fix known problems