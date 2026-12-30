package io.github.ardakazanci.materialmotion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp

/**
 * Shows and hides one element, one frame at a time, and measures its alpha, scale and offset.
 *
 * The element is hidden at first. It is black on white, so that the alpha can be read from the
 * pixels.
 */
internal class VisibilityProbe(
    private val rule: ComposeContentTestRule,
    enter: EnterTransition,
    exit: ExitTransition,
) {
    private var visible by mutableStateOf(false)
    private var coordinates: LayoutCoordinates? = null

    init {
        rule.setContent {
            Box(Modifier.testTag(Tag).size(100.dp).background(Color.White)) {
                AnimatedVisibility(visible, enter = enter, exit = exit) {
                    Box(Modifier.onPlaced { coordinates = it }.fillMaxSize().background(Color.Black))
                }
            }
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
    }

    fun show() = changeVisibility(true)

    fun hide() = changeVisibility(false)

    /** Advances by [count] frames and returns what the element looked like in each one. */
    fun frames(count: Int): List<ContentLook> = List(count) {
        rule.mainClock.advanceTimeByFrame()
        currentLook()
    }

    private fun changeVisibility(value: Boolean) = rule.runOnUiThread {
        visible = value
        Snapshot.sendApplyNotifications()
    }

    private fun currentLook(): ContentLook {
        val probe = rule.onNodeWithTag(Tag)
        val pixels = probe.captureToImage().toPixelMap()
        return ContentLook(
            alpha = pixels.alphaAt(pixels.width / 2),
            pose = coordinates?.poseIn(probe),
        )
    }

    private companion object {
        const val Tag = "probe"
    }
}
