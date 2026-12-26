package com.prietomartinez.techchallenge.testing

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotFocused
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.prietomartinez.techchallenge.MainActivity
import com.prietomartinez.techchallenge.ui.home.HomeTestTags
import dagger.hilt.android.testing.HiltAndroidRule
import java.util.Locale
import java.util.TimeZone
import org.junit.Rule
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/**
 * Base class of the UI tests, like the iOS `BaseUITestCase`: it starts the mock search server, launches the app
 * pointed at it, and has the helpers the tests share. Subclasses are annotated with `@HiltAndroidTest`.
 */
@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
abstract class UiTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val server = SearchServerRule()

    /** Pins the locale and time zone, so that dates don't depend on the device, as iOS pins `en_US`. */
    @get:Rule(order = 2)
    val localeRule =
        object : ExternalResource() {
            private val locale = Locale.getDefault()
            private val timeZone = TimeZone.getDefault()

            override fun before() {
                Locale.setDefault(Locale.US)
                TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            }

            override fun after() {
                Locale.setDefault(locale)
                TimeZone.setDefault(timeZone)
            }
        }

    /** Rotates the device, and gives it back unrotated and unlocked after the test. */
    @get:Rule(order = 3)
    val deviceRule =
        object : ExternalResource() {
            override fun after() {
                device.setOrientationNatural()
                device.unfreezeRotation()
            }
        }

    @get:Rule(order = 4)
    val composeRule = createAndroidComposeRule<MainActivity>()

    protected val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    protected val searchField: SemanticsNodeInteraction
        get() = composeRule.onNode(hasTestTag(HomeTestTags.SEARCH_FIELD))

    /** Waits for the home screen and its search field, which is focused when it appears. */
    protected fun waitForHomeScreen() {
        composeRule.waitUntilExactlyOneExists(hasTestTag(HomeTestTags.SEARCH_FIELD), TIMEOUT_MILLIS)
    }

    /** Types [text] at the end of the search term. */
    protected fun typeSearchTerm(text: String) {
        searchField.performTextInput(text)
    }

    protected fun clearSearchTerm() {
        searchField.performTextClearance()
    }

    /** Taps the scope with [title] (`Artist`, `Song` or `Album`), and checks it's selected. */
    protected fun selectScope(title: String) {
        val scope = composeRule.onNode(hasText(title) and isSelectable())
        scope.performClick()
        scope.assertIsSelected()
    }

    /** Waits until some text, label or tag matches [matcher]. */
    protected fun waitFor(matcher: SemanticsMatcher) {
        composeRule.waitUntilAtLeastOneExists(matcher, TIMEOUT_MILLIS)
    }

    protected fun waitForText(text: String) = waitFor(hasText(text))

    /** Waits until no text, label or tag matches [matcher]. */
    protected fun waitForNo(matcher: SemanticsMatcher) {
        composeRule.waitUntilDoesNotExist(matcher, TIMEOUT_MILLIS)
    }

    protected fun waitForNoText(text: String) = waitForNo(hasText(text))

    /** Taps the first element showing [text], such as an artist's name. */
    protected fun tapText(text: String) {
        composeRule.onAllNodes(hasText(text) and !hasSetTextAction()).onFirst().performClick()
    }

    /** Scrolls [artist]'s rail to the card of the track named [name], and taps it. */
    protected fun tapTrack(name: String, artist: String) {
        val card = hasText(name) and hasClickAction() and !hasSetTextAction()
        composeRule
            .onNode(
                hasScrollAction() and hasAnyAncestor(hasTestTag(HomeTestTags.RESULTS)) and
                    hasAnySibling(hasText(artist)),
            )
            .performScrollToNode(card)
        composeRule.onAllNodes(card).onFirst().performClick()
    }

    /**
     * Checks the keyboard is dismissed: the search field loses its focus, which hides the keyboard. On a device
     * with no software keyboard (some emulators use the computer's), only the focus says anything.
     */
    protected fun assertKeyboardDismissed() {
        composeRule.waitUntilExactlyOneExists(hasTestTag(HomeTestTags.SEARCH_FIELD) and isNotFocused(), TIMEOUT_MILLIS)
        composeRule.waitUntil(TIMEOUT_MILLIS) {
            val insets = ViewCompat.getRootWindowInsets(composeRule.activity.window.decorView)
            insets?.isVisible(WindowInsetsCompat.Type.ime()) != true
        }
    }

    protected companion object {
        /** The iOS tests wait up to 5 seconds. */
        const val TIMEOUT_MILLIS = 5_000L
    }
}
