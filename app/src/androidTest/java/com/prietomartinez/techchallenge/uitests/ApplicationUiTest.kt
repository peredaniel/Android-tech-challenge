package com.prietomartinez.techchallenge.uitests

import androidx.compose.ui.test.hasTestTag
import com.prietomartinez.techchallenge.testing.UiTest
import com.prietomartinez.techchallenge.ui.home.HomeTestTags
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Test

/** Ports the iOS `ApplicationUITests`. */
@HiltAndroidTest
class ApplicationUiTest : UiTest() {
    @Test
    fun applicationLoadsSuccessfully() {
        waitForHomeScreen()
        waitForText("Type in to search...")
        waitFor(hasTestTag(HomeTestTags.WELCOME))
    }
}
