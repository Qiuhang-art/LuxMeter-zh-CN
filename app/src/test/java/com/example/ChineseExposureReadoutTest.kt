package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.activity.ComponentActivity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.ui.meter.ExposureMode
import com.example.ui.meter.ExposureReadout
import com.example.ui.meter.exposureBalanceLabel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import android.graphics.Bitmap
import android.graphics.Canvas
import com.example.ui.MainScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "zh-rCN-w360dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChineseExposureReadoutTest {
  @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun unavailableReadingDoesNotPresentAnExposure() {
    compose.setContent {
      MyApplicationTheme {
        ExposureReadout(ExposureMode.APERTURE_PRIORITY, "f/4", "1/500s", false, 11.0, 0.0, true, {}, {})
      }
    }
    compose.onNodeWithText("推荐快门").assertIsDisplayed()
    compose.onNodeWithText("—").assertIsDisplayed()
    compose.onNodeWithText("1/500s").assertDoesNotExist()
    compose.onNodeWithText("EV₁₀₀ 11.0").assertDoesNotExist()
  }

  @Test
  fun unknownFilmCanShowMeteredExposureWithoutCallingItARecommendation() {
    compose.setContent {
      MyApplicationTheme {
        ExposureReadout(ExposureMode.APERTURE_PRIORITY, "f/8", "1/125s", true, 11.0, 0.0, true, {}, {}, resultLabel = "测光快门")
      }
    }
    compose.onNodeWithText("测光快门").assertIsDisplayed()
    compose.onNodeWithText("1/125s").assertIsDisplayed()
    compose.onNodeWithText("推荐快门").assertDoesNotExist()
  }

  @Test
  fun largeTextKeepsTheEditableApertureReachable() {
    var apertureOpened = false
    compose.setContent {
      CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
        MyApplicationTheme {
          Surface {
            Box(Modifier.width(320.dp)) {
              ExposureReadout(ExposureMode.APERTURE_PRIORITY, "f/4", "1/500s", true, 11.0, 0.0, true, { apertureOpened = true }, {})
            }
          }
        }
      }
    }
    compose.onNodeWithText("1/500s").assertIsDisplayed()
    compose.onNodeWithText("f/4").assertIsDisplayed().performClick()
    compose.runOnIdle { assertEquals(true, apertureOpened) }
    saveScreenshot("zh-exposure-large-text")
  }

  @Test
  fun cameraPermissionStateKeepsHoldDisabledAndSettingsAccessible() {
    compose.setContent { MyApplicationTheme(darkTheme = false) { MainScreen() } }
    compose.onNodeWithText("锁定读数").assertIsDisplayed().assertIsNotEnabled()
    compose.onNodeWithContentDescription("设置").assertIsDisplayed()
    compose.onNodeWithText("启用摄像头").assertIsDisplayed()
    saveScreenshot("zh-meter-permission")
  }

  @Test
  fun darkAppearanceKeepsTheCameraPermissionActionVisible() {
    compose.setContent { MyApplicationTheme(darkTheme = true) { MainScreen() } }
    compose.onNodeWithText("启用摄像头").assertIsDisplayed()
    compose.onNodeWithText("锁定读数").assertIsDisplayed().assertIsNotEnabled()
    saveScreenshot("zh-meter-dark")
  }

  private fun saveScreenshot(name: String) {
    compose.runOnIdle {
      val view = compose.activity.window.decorView
      val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
      view.draw(Canvas(bitmap))
      val screenshot = File("build/reports/screenshots/$name.png")
      screenshot.parentFile?.mkdirs()
      screenshot.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
      bitmap.recycle()
    }
  }

  @Test
  fun manualBalanceExplainsUnderAndOverExposure() {
    assertEquals("曝光准确", exposureBalanceLabel(0.1, compose.activity.resources))
    assertEquals(String.format("欠曝 %.1f 档", 2.0), exposureBalanceLabel(2.0, compose.activity.resources))
    assertEquals(String.format("过曝 %.1f 档", 1.0), exposureBalanceLabel(-1.0, compose.activity.resources))
  }

  @Test
  fun navigationAndSettingsUseChinese() {
    compose.setContent { MyApplicationTheme { MainScreen() } }
    compose.onNodeWithText("测光").assertIsDisplayed()
    compose.onNodeWithText("胶卷").performClick()
    compose.onNodeWithText("新建胶卷").assertIsDisplayed()
    saveScreenshot("zh-rolls")
    compose.onNodeWithContentDescription("设置").performClick()
    compose.onNodeWithText("添加相机").assertIsDisplayed()
    compose.onNodeWithText("测光校准").assertIsDisplayed()
    saveScreenshot("zh-settings")
    compose.onNodeWithContentDescription("返回").performClick()
    compose.onNodeWithText("测光").performClick()
    compose.onNodeWithText("光圈优先").assertIsDisplayed()
  }

  @Test
  fun localizedFilmLabelsKeepOriginalDataAndCustomTiming() {
    val res = compose.activity.resources
    val film = com.example.data.model.FilmStock(
      1, "HP5 Plus 400", "Ilford", 400, "Black & White", 1.31,
      description = "", badgeStyle = "HP5"
    )
    assertEquals("黑白胶片", res.filmLabel(film.type))
    assertEquals("厂商指南", film.correctionLabel(res))
    assertEquals("Black & White", film.type)
    assertEquals("Manufacturer guidance", film.correctionLabel)
    assertEquals("超过 1.0 秒时，按自定义公式 t^1.31 校正。最长计时 24 小时。", film.copy(isCustom = true).rangeText(res))
    assertEquals("迫冲 1 档", res.processingLabel(1))
    assertEquals("未指定冲洗方式", res.processingLabel(null))
    assertEquals("已拍至第 8 张，共 36 张", res.getString(R.string.last_frame_exposed_of, 8, 36))
  }
}
