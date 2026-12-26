package org.iroka.android

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class ConsoleNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dashboardShowsCapabilityRegistryAndHonestEngineState() {
        composeRule.onNodeWithText("Capability registry").assertIsDisplayed()
        composeRule.onNodeWithText("Rust engine bridge").assertIsDisplayed()
        composeRule.onAllNodesWithText("UNAVAILABLE").assertCountEquals(5)
        composeRule.onNodeWithText("Home").assertIsSelected().assertHasClickAction()
    }

    @Test
    fun neuralIoOpensLocalDeviceInterface() {
        composeRule.onNodeWithText("I/O").performClick()
        composeRule.onNodeWithText("Neural I/O").assertIsDisplayed()
        composeRule.onNodeWithText("DEVICE COMPUTE").assertIsDisplayed()
        composeRule.onNodeWithText("SENSOR ARRAY").assertIsDisplayed()
    }

    @Test
    fun adminConsoleRemainsLockedWithoutRealAuthenticationService() {
        composeRule.onNodeWithText("Admin").performClick()
        composeRule.onNodeWithText("AUTHENTICATION LOCKED").assertIsDisplayed()
        composeRule.onNodeWithText("Sign in unavailable").assertIsDisplayed()
    }

    @Test
    fun languageNavigationOpensUnavailableModule() {
        composeRule.onNodeWithText("Language").performClick()

        composeRule.onAllNodesWithText("Language Lab").assertCountEquals(2)
        composeRule.onNodeWithText(
            "Amharic and English language tooling will appear here when backed by verified local engine capabilities."
        ).assertIsDisplayed()
        composeRule.onNodeWithText("UNAVAILABLE").assertIsDisplayed()
        composeRule.onNodeWithText("Language").assertIsSelected()
    }

    @Test
    fun circuitsNavigationDoesNotClaimExecution() {
        composeRule.onNodeWithText("Circuits").performClick()

        composeRule.onAllNodesWithText("Neural Circuit Lab").assertCountEquals(2)
        composeRule.onNodeWithText("UNVERIFIED").assertIsDisplayed()
        composeRule.onNodeWithText("Circuits").assertIsSelected()
    }

    @Test
    fun selectedDestinationSurvivesActivityRecreation() {
        composeRule.onNodeWithText("Language").performClick()
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Language").assertIsSelected()
        composeRule.onNodeWithText(
            "Amharic and English language tooling will appear here when backed by verified local engine capabilities."
        ).assertIsDisplayed()
    }

    @Test
    fun backReturnsToDashboardFromSecondaryDestination() {
        composeRule.onNodeWithText("Circuits").performClick()
        composeRule.onAllNodesWithText("Neural Circuit Lab").assertCountEquals(2)
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Home").assertIsSelected()
        composeRule.onNodeWithText("Capability registry").assertIsDisplayed()
    }
}
