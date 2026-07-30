package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

/** UI tests for the connectivity strips shown under the top bar (see ConnectivityObserver). */
class OfflineBannerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val offlineText = context.getString(R.string.offline_banner)
    private val closeDescription = context.getString(R.string.offline_banner_close)
    private val restoredText = context.getString(R.string.connection_restored_banner)

    @Test
    fun offlineBanner_whenVisible_showsTheOfflineMessage() {
        composeRule.setContent {
            Shmrandroid2026maximlabinTheme {
                OfflineBanner(visible = true)
            }
        }

        composeRule.onNodeWithText(offlineText).assertIsDisplayed()
    }

    @Test
    fun offlineBanner_whenHidden_isNotShown() {
        composeRule.setContent {
            Shmrandroid2026maximlabinTheme {
                OfflineBanner(visible = false)
            }
        }

        composeRule.onNodeWithText(offlineText).assertDoesNotExist()
    }

    @Test
    fun offlineBanner_closeButton_invokesOnClose() {
        var closed = false
        composeRule.setContent {
            Shmrandroid2026maximlabinTheme {
                OfflineBanner(visible = true, onClose = { closed = true })
            }
        }

        composeRule.onNodeWithContentDescription(closeDescription).performClick()

        assertTrue(closed)
    }

    @Test
    fun connectionRestoredBanner_whenVisible_showsTheRestoredMessage() {
        composeRule.setContent {
            Shmrandroid2026maximlabinTheme {
                ConnectionRestoredBanner(visible = true)
            }
        }

        composeRule.onNodeWithText(restoredText).assertIsDisplayed()
    }

    @Test
    fun connectionRestoredBanner_whenHidden_isNotShown() {
        composeRule.setContent {
            Shmrandroid2026maximlabinTheme {
                ConnectionRestoredBanner(visible = false)
            }
        }

        composeRule.onNodeWithText(restoredText).assertDoesNotExist()
    }
}
