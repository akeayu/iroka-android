package org.iroka.android

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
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
        composeRule.onAllNodesWithText("UNAVAILABLE").assertCountEquals(3)
    }

    @Test
    fun languageNavigationOpensUnavailableModule() {
        composeRule.onNodeWithText("Language").performClick()

        composeRule.onAllNodesWithText("Language Lab").assertCountEquals(2)
        composeRule.onNodeWithText(
            "Amharic and English language tooling will appear here when backed by verified local engine capabilities."
        ).assertIsDisplayed()
        composeRule.onNodeWithText("UNAVAILABLE").assertIsDisplayed()
    }

    @Test
    fun circuitsNavigationDoesNotClaimExecution() {
        composeRule.onNodeWithText("Circuits").performClick()

        composeRule.onAllNodesWithText("Neural Circuit Lab").assertCountEquals(2)
        composeRule.onNodeWithText("UNVERIFIED").assertIsDisplayed()
    }
}
