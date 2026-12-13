package com.alveteg.simon.workouts.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.alveteg.simon.workouts.ui.eva.EvaCatalogPage1
import com.alveteg.simon.workouts.ui.eva.EvaCatalogPage2
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class EvaCatalogScreenshotTest {

  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun eva_catalog() {
    composeRule.setContent {
      EvaCatalogPage1()
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/eva_catalog.png")
  }

  @Test
  fun eva_catalog_2() {
    composeRule.setContent {
      EvaCatalogPage2()
    }
    composeRule.waitForIdle()
    composeRule.onRoot().captureRoboImage("src/test/snapshots/eva_catalog_2.png")
  }
}
