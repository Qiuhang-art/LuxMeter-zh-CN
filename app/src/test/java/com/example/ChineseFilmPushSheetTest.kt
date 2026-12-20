package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.model.FilmStock
import com.example.sensor.HapticManager
import com.example.ui.components.FilmStockPickerSheet
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "zh-rCN-w360dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChineseFilmPushSheetTest {
  @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
  private val showing = mutableStateOf(true)
  private val applied = mutableListOf<Applied>()
  private val hp5 = film(7, "HP5 Plus 400", 400)

  private data class Applied(val stockId: Int?, val iso: Int, val pushStops: Int?, val confirmed: Boolean)

  private fun film(id: Int, name: String, iso: Int) = FilmStock(
    id, name, "Test", iso, "Black & White", 1.31,
    description = "", badgeStyle = "CUSTOM", isCustom = true
  )

  private fun showSheet(
    stocks: List<FilmStock> = listOf(hp5),
    selectedStock: FilmStock = stocks.first(),
    iso: Int = selectedStock.iso,
    pushStops: Int? = 0,
    confirmationRequired: Boolean = false
  ) {
    compose.setContent {
      MyApplicationTheme {
        if (showing.value) {
          FilmStockPickerSheet(
            stocks, selectedStock, iso, pushStops, HapticManager(compose.activity),
            onApply = { stock, rating, processing, confirmed ->
              applied += Applied(stock?.id, rating, processing, confirmed)
              true
            },
            needsConfirmation = { _, _, _ -> confirmationRequired },
            onDismiss = { showing.value = false }
          )
        }
      }
    }
  }

  private fun clickInSheet(text: String) {
    compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text))
    compose.onNodeWithText(text).performClick()
  }

  @Test
  fun cancellingPushDraftDoesNotApplySettings() {
    showSheet(pushStops = null)
    clickInSheet("+2")
    compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("按 EI 1600 测光"))
    compose.onNodeWithText("按 EI 1600 测光").assertExists()
    compose.onNodeWithText("告知冲洗店：迫冲 2 档").assertExists()
    compose.runOnIdle { assertTrue(applied.isEmpty()) }
    compose.onNodeWithContentDescription("关闭胶片选择器").performClick()
    compose.onNodeWithText("胶片与感光度").assertDoesNotExist()
    compose.runOnIdle { assertTrue(applied.isEmpty()) }
  }

  @Test
  fun customRatingAndReselectingTheSameFilmPreserveProcessing() {
    showSheet()
    clickInSheet("+2")
    clickInSheet("ISO 1600")
    compose.onNodeWithText("ISO 800").performClick()
    clickInSheet("HP5 Plus 400")
    compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("按 EI 800 测光"))
    compose.onNodeWithText("告知冲洗店：迫冲 2 档").assertExists()
    compose.onNodeWithText("应用于本卷").performClick()
    compose.runOnIdle { assertEquals(listOf(Applied(7, 800, 2, false)), applied) }
  }

  @Test
  fun changingFilmResetsToNormalAndQuickChoicesRespectTheIsoBound() {
    val highSpeed = film(8, "High speed film", 12800)
    val oddSpeed = film(9, "Test 125", 125)
    showSheet(listOf(highSpeed, oddSpeed), iso = 25600, pushStops = 2)
    compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("+4"))
    compose.onNodeWithText("+4").assertIsNotEnabled()
    clickInSheet("Test 125")
    compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("按 EI 125 测光"))
    compose.onNodeWithText("告知冲洗店：正常冲洗").assertExists()
    clickInSheet("+3")
    compose.onNodeWithText("按 EI 1000 测光").assertExists()
    compose.onNodeWithText("应用于本卷").performClick()
    compose.runOnIdle { assertEquals(listOf(Applied(9, 1000, 3, false)), applied) }
  }

  @Test
  fun populatedRollRequiresTheExplicitWholeRollConfirmation() {
    showSheet(confirmationRequired = true)
    clickInSheet("+1")
    compose.onNodeWithText("应用于本卷").performClick()
    compose.onNodeWithText("更改本卷设置？").assertIsDisplayed()
    compose.runOnIdle { assertTrue(applied.isEmpty()) }
    compose.onNodeWithText("保持原设置").performClick()
    compose.runOnIdle { assertTrue(applied.isEmpty()) }
    compose.onNodeWithText("应用于本卷").performClick()
    compose.onNodeWithText("应用于整卷").performClick()
    compose.runOnIdle { assertEquals(listOf(Applied(7, 800, 1, true)), applied) }
  }
}
