package com.dede.android_eggs.baselineprofile

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val ENABLED_RULES = "androidx.benchmark.enabledRules"
private const val APP_FUNCTION_SERVICE =
    "com.dede.android_eggs.appfunctions.BaseEasterEggAppFunctionService"
private const val ROCKET_LAUNCHER_ACTIVITY =
    "$PACKAGE_NAME/com.android.launcher2.RocketLauncher"
private const val DESC_SETTINGS = "Settings"
private const val DESC_SHARE = "Share"
private const val DESC_CAT_GALLERY = "Cat gallery"
private const val TEXT_SETTINGS = "Settings"
private const val TEXT_ABOUT = "About"
private const val TEXT_OPEN_SOURCE_LICENSE = "Open source license"
private const val TEXT_COPY_SHARE_LINK = "Copy share link"
private const val TEXT_CAT_GALLERY_SEARCH_HINT = "Search by name or seed…"

/**
 * Black-box smoke test of the minified `benchmarkRelease` build. What only breaks after R8
 * (stripped reflection targets, renamed resources, missing keep rules) shows up here and never
 * in a debug `androidTest`.
 *
 * ./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest \
 *     -Pandroid.testInstrumentationRunnerArguments.class=com.dede.android_eggs.baselineprofile.SmokeTest
 */
@RunWith(AndroidJUnit4::class)
class SmokeTest {

    @get:Rule
    val english = EnglishAppRule()

    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @Before
    fun setUp() {
        // While generating a Baseline Profile the plugin also runs the tests of this module that
        // use no rule; the smoke test only makes sense on the minified build.
        val rules = InstrumentationRegistry.getArguments().getString(ENABLED_RULES).orEmpty()
        assumeFalse(rules.contains("baselineprofile", ignoreCase = true))

        device.wakeUp()
        // A freshly booted emulator starts behind the keyguard; the journeys drive the app UI.
        device.executeShellCommand("wm dismiss-keyguard")
        device.executeShellCommand("am force-stop $PACKAGE_NAME")
        device.startApp()
        device.acceptWelcomeIfNeeded()
    }

    @Test
    fun homeSearchAndSettingsWork() {
        assertTrue("The home screen did not render", device.waitForHome())
        assertTrue("The egg list was not scrollable", device.scrollEggList())
        assertTrue("The search bar did not open", device.searchEggs("android"))
        assertTrue("The settings drawer did not open", device.browseSettings())
        assertNoCrash("home, search and settings")
    }

    @Test
    fun everyEggOpensItsActivity() {
        // An egg newer than the device's own release may not run there.
        EGGS.filter { it.apiLevel <= Build.VERSION.SDK_INT }.forEach { egg ->
            device.clearCrashLog()
            device.startEgg(egg.apiLevel)
            assertEquals(
                "Deep link api/${egg.apiLevel} opened another Activity",
                egg.activity,
                device.awaitResumedActivity(egg.activity),
            )
            assertNoCrash("api/${egg.apiLevel}")
            device.pressBack()
            device.pressBack()
        }
    }

    @Test
    fun appFunctionsWork() {
        assumeTrue(
            "App Functions require Android 16+",
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA,
        )

        val functions = device.executeShellCommand(
            "cmd app_function list-app-functions --package $PACKAGE_NAME",
        )
        assumeFalse(
            "App Functions are not available on this device",
            functions.contains("Can't find service"),
        )
        listOf(
            "listEasterEggs",
            "searchEasterEggs",
            "generateRandomCat",
            "launchEasterEgg",
            "getEasterEggIcon",
            "launchRocketLauncher",
        ).forEach { function ->
            assertTrue(
                "$function is not registered",
                "$APP_FUNCTION_SERVICE#$function" in functions,
            )
        }

        device.clearCrashLog()

        val eggs = device.executeAppFunction("listEasterEggs", "{}")
        assertTrue("listEasterEggs did not return ids:\n$eggs", "android_t_beta" in eggs)
        assertTrue("listEasterEggs did not return api levels", "apiLevels" in eggs)
        assertFalse("listEasterEggs returned the removed apiLevel field", "apiLevel:" in eggs)
        assertFalse("listEasterEggs returned the removed versionName field", "versionName:" in eggs)

        val tBeta = device.executeAppFunction(
            "launchEasterEgg",
            """{"eggId":"android_t_beta"}""",
        )
        assertTrue(
            "launchEasterEgg did not open T Beta by id",
            "egg://easter_egg/id/android_t_beta" in tBeta,
        )
        assertTrue("launchEasterEgg returned another egg", "T Beta" in tBeta)

        val multiVersion = device.executeAppFunction(
            "launchEasterEgg",
            """{"apiLevel":12}""",
        )
        assertTrue("api/12 did not include the full range", "- 3.1" in multiVersion)
        assertTrue("api/12 did not include API 11", "- 11" in multiVersion)
        assertTrue("api/12 did not include API 13", "- 13" in multiVersion)

        val search = device.executeAppFunction("searchEasterEggs", """{"query":"12L"}""")
        assertTrue("search 12L did not return the version name", "- 12L" in search)
        assertTrue("search 12L did not return API 32", "- 32" in search)

        val icon = device.executeAppFunction(
            "getEasterEggIcon",
            """{"eggId":"android_t_beta"}""",
        )
        assertTrue("getEasterEggIcon did not return a PNG", "image/png" in icon)

        val cat = device.executeAppFunction("generateRandomCat", """{"seed":42}""")
        assertTrue("generateRandomCat did not reuse the seed", "cat_editor/42" in cat)

        val rocket = device.executeAppFunction("launchRocketLauncher", "{}")
        assertTrue(
            "launchRocketLauncher did not return the Rocket Launcher deep link",
            "egg://easter_egg/rocket_launcher" in rocket,
        )

        val error = device.executeAppFunction("launchEasterEgg", "{}")
        assertTrue(
            "missing apiLevel/eggId did not return the invalid-argument error",
            "Provide apiLevel or eggId." in error,
        )
        assertTrue("missing apiLevel/eggId returned the wrong error code", "1001" in error)

        assertNoCrash("app functions")
    }

    @Test
    fun rocketLauncherOpensFromDeepLink() {
        device.clearCrashLog()
        device.startDeepLink("egg://easter_egg/rocket_launcher")
        assertEquals(
            "Deep link rocket_launcher opened another Activity",
            ROCKET_LAUNCHER_ACTIVITY,
            device.awaitResumedActivity(ROCKET_LAUNCHER_ACTIVITY),
        )
        assertNoCrash("rocket_launcher")
        device.pressBack()
    }

    @Test
    fun catEditorGalleryAndShareSheetWork() {
        device.clearCrashLog()
        device.startDeepLink("egg://easter_egg/cat_editor/42")

        assertTrue(
            "Cat editor did not render share action",
            device.wait(Until.hasObject(By.desc(DESC_SHARE)), UI_TIMEOUT) ?: false,
        )
        assertTrue(
            "Cat editor did not render gallery action",
            device.wait(Until.hasObject(By.desc(DESC_CAT_GALLERY)), UI_TIMEOUT) ?: false,
        )

        device.findObject(By.desc(DESC_SHARE))?.click()
        assertTrue(
            "Cat share sheet did not open",
            device.wait(Until.hasObject(By.text(TEXT_COPY_SHARE_LINK)), UI_TIMEOUT) ?: false,
        )
        device.pressBack()
        device.waitForIdle()

        device.findObject(By.desc(DESC_CAT_GALLERY))?.click()
        assertTrue(
            "Cat gallery did not open",
            device.wait(Until.hasObject(By.text(TEXT_CAT_GALLERY_SEARCH_HINT)), UI_TIMEOUT) ?: false,
        )
        device.pressBack()
        device.waitForIdle()

        assertNoCrash("cat editor, share sheet and gallery")
    }

    @Test
    fun openSourceLicensesWork() {
        device.clearCrashLog()
        assertTrue("The home screen did not render", device.waitForHome())

        val settingsAction = device.findObject(By.desc(DESC_SETTINGS))
        if (settingsAction != null) {
            settingsAction.click()
            assertTrue(
                "The settings drawer did not open",
                device.wait(Until.hasObject(By.text(TEXT_SETTINGS)), UI_TIMEOUT) ?: false,
            )
            device.waitForIdle()
        }

        val aboutGroup = findByScrollingDown(TEXT_ABOUT)
        assertTrue("About group not found in settings", aboutGroup != null)
        aboutGroup?.click()
        device.waitForIdle()

        val licenseEntry = findByScrollingDown(TEXT_OPEN_SOURCE_LICENSE)
        assertTrue("Open source license entry not found in settings", licenseEntry != null)
        licenseEntry?.click()

        assertTrue(
            "Open source licenses list did not load",
            device.wait(Until.hasObject(By.textContains("Apache")), UI_TIMEOUT) ?: false,
        )
        assertNoCrash("open source licenses")
        device.pressBack()
    }

    @Test
    fun invalidDeepLinksDoNotCrash() {
        device.clearCrashLog()
        listOf(
            "egg://easter_egg/cat_editor/not_a_number",
            "egg://easter_egg/api/999",
            "egg://easter_egg/id/unknown",
        ).forEach { uri ->
            device.startDeepLink(uri)
            device.waitForIdle()
        }
        assertNoCrash("invalid deep links")
    }

    private fun findByScrollingDown(text: String, maxScrolls: Int = 5) = run {
        var target = device.findObject(By.text(text))
        var attempts = 0
        while (target == null && attempts < maxScrolls) {
            val list = device.findObject(By.scrollable(true)) ?: break
            list.setGestureMargin(device.displayWidth / 5)
            runCatching { list.scroll(Direction.DOWN, 0.8f) }.getOrNull()
            device.waitForIdle()
            target = device.findObject(By.text(text))
            attempts++
        }
        target
    }

    private fun assertNoCrash(step: String) {
        val log = device.crashLog()
        assertFalse("The app crashed during $step:\n$log", "Process: $PACKAGE_NAME" in log)
    }
}

private fun UiDevice.executeAppFunction(functionName: String, parameters: String): String {
    // UiDevice.executeShellCommand runs Runtime.exec(command) without a shell, so quotes are
    // not interpreted. Keep the JSON compact (no spaces) so it stays one argv token.
    return executeShellCommand(
        "cmd app_function execute-app-function --package $PACKAGE_NAME " +
            "--function $APP_FUNCTION_SERVICE#$functionName " +
            "--parameters $parameters --brief-yaml",
    )
}
