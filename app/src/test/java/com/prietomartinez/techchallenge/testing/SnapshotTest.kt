package com.prietomartinez.techchallenge.testing

import android.app.Application
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.serviceLoaderEnabled
import com.github.takahirom.roborazzi.captureRoboImage
import com.prietomartinez.techchallenge.ui.theme.SingAlongTheme
import java.util.Locale
import java.util.TimeZone
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Base class of the snapshot tests, which Roborazzi renders on the JVM with Robolectric, like the iOS
 * `SnapshotHelpers`.
 *
 * Every snapshot uses the same phone (a Pixel 10 in portrait), the `en-US` locale and the UTC time zone,
 * and loads no images: Coil has no network, so artwork shows the placeholder, as on iOS. A test changes
 * the configuration with `@Config(qualifiers = "+night")` (dark mode) or `"+land"` (landscape).
 *
 * `./gradlew recordRoborazziDebug` records the images in `src/test/snapshots`, and
 * `./gradlew verifyRoborazziDebug` compares against them.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = SnapshotTest.PIXEL_10)
abstract class SnapshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val defaultLocale = Locale.getDefault()
    private val defaultTimeZone = TimeZone.getDefault()

    @Before
    fun setUpSnapshot() {
        Locale.setDefault(Locale.US)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        SingletonImageLoader.setUnsafe(
            // Without its service loader, Coil has no network fetcher, so every remote image fails at once.
            ImageLoader.Builder(ApplicationProvider.getApplicationContext()).serviceLoaderEnabled(false).build(),
        )
    }

    @After
    fun tearDownSnapshot() {
        Locale.setDefault(defaultLocale)
        TimeZone.setDefault(defaultTimeZone)
        SingletonImageLoader.reset()
    }

    /** Snapshots a whole screen, named after the test class and method. */
    protected fun assertScreenSnapshot(content: @Composable () -> Unit) {
        render { SingAlongTheme(content = content) }
        composeRule.onRoot().captureRoboImage()
    }

    /** Snapshots a component at its natural size, on the theme's surface and with its text colour, as in a screen. */
    protected fun assertComponentSnapshot(content: @Composable () -> Unit) {
        render {
            SingAlongTheme {
                Surface(Modifier.testTag(COMPONENT), content = content)
            }
        }
        composeRule.onNodeWithTag(COMPONENT).captureRoboImage()
    }

    private fun render(content: @Composable () -> Unit) {
        // Stops the clock, so that endless animations, such as a spinner, are always caught at the same frame.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent(content)
        composeRule.mainClock.advanceTimeBy(ANIMATION_TIME_MILLIS)
    }

    companion object {
        /** A Pixel 10: 1080 × 2424 px at 420 dpi. */
        const val PIXEL_10 = "w411dp-h923dp-normal-long-notround-any-420dpi-keyshidden-nonav"

        private const val COMPONENT = "snapshotComponent"
        private const val ANIMATION_TIME_MILLIS = 500L
    }
}
