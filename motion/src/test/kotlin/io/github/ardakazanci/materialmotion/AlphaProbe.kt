package io.github.ardakazanci.materialmotion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp

/**
 * Plays a transition between two contents, one frame at a time, and reads from the pixels how
 * visible each content is.
 *
 * The contents are black on white and fill one half each, so they never cover each other.
 */
internal class AlphaProbe(
    private val rule: ComposeContentTestRule,
    transform: () -> ContentTransform,
) {
    private var showSecond by mutableStateOf(false)

    init {
        rule.setContent {
            Box(Modifier.testTag(Tag).background(Color.White)) {
                AnimatedContent(
                    targetState = showSecond,
                    transitionSpec = { transform() },
                    label = "AlphaProbe",
                ) { second ->
                    Canvas(Modifier.size(20.dp)) {
                        val half = Size(size.width / 2, size.height)
                        val start = Offset(if (second) half.width else 0f, 0f)
                        drawRect(Color.Black, topLeft = start, size = half)
                    }
                }
            }
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
    }

    fun showFirst() = show(second = false)

    fun showSecond() = show(second = true)

    /** Advances by [count] frames and returns the alphas after each one. */
    fun frames(count: Int): List<Alphas> = List(count) {
        rule.mainClock.advanceTimeByFrame()
        alphas()
    }

    private fun show(second: Boolean) = rule.runOnUiThread {
        showSecond = second
        Snapshot.sendApplyNotifications()
    }

    private fun alphas(): Alphas {
        val pixels = rule.onNodeWithTag(Tag).captureToImage().toPixelMap()
        val y = pixels.height / 2
        return Alphas(
            first = 1f - pixels[pixels.width / 4, y].red,
            second = 1f - pixels[pixels.width * 3 / 4, y].red,
        )
    }

    private companion object {
        const val Tag = "probe"
    }
}

internal data class Alphas(val first: Float, val second: Float) {
    val overlap: Float get() = minOf(first, second)
}
