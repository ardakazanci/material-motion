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
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp

/**
 * Plays a transition between two contents, one frame at a time, and measures how visible and how
 * large each content is.
 *
 * The contents are black on white and fill one half each, so they never cover each other. That way
 * the alpha can be read from the pixels.
 */
internal class TransitionProbe(
    private val rule: ComposeContentTestRule,
    transform: () -> ContentTransform,
) {
    private var showSecond by mutableStateOf(false)
    private var firstCoordinates: LayoutCoordinates? = null
    private var secondCoordinates: LayoutCoordinates? = null

    init {
        rule.setContent {
            Box(Modifier.testTag(Tag).background(Color.White)) {
                AnimatedContent(
                    targetState = showSecond,
                    transitionSpec = { transform() },
                    label = "TransitionProbe",
                ) { second ->
                    val trackPlacement = Modifier.onPlaced {
                        if (second) secondCoordinates = it else firstCoordinates = it
                    }
                    Canvas(trackPlacement.size(20.dp)) {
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

    /** Advances by [count] frames and returns what each one looked like. */
    fun frames(count: Int): List<Frame> = List(count) {
        rule.mainClock.advanceTimeByFrame()
        currentFrame()
    }

    private fun show(second: Boolean) = rule.runOnUiThread {
        showSecond = second
        Snapshot.sendApplyNotifications()
    }

    private fun currentFrame(): Frame {
        val pixels = rule.onNodeWithTag(Tag).captureToImage().toPixelMap()
        return Frame(
            first = ContentLook(pixels.alphaAt(pixels.width / 4), firstCoordinates.scale()),
            second = ContentLook(pixels.alphaAt(pixels.width * 3 / 4), secondCoordinates.scale()),
        )
    }

    private fun PixelMap.alphaAt(x: Int): Float = 1f - this[x, height / 2].red

    private fun LayoutCoordinates?.scale(): Float? {
        if (this == null || !isAttached) return null
        val bounds = findRootCoordinates().localBoundingBoxOf(this, clipBounds = false)
        return bounds.width / size.width
    }

    private companion object {
        const val Tag = "probe"
    }
}

internal data class Frame(val first: ContentLook, val second: ContentLook) {
    val overlap: Float get() = minOf(first.alpha, second.alpha)
}

/** How a content looks in one frame. The [scale] is null while the content isn't composed. */
internal data class ContentLook(val alpha: Float, val scale: Float?) {
    companion object {
        val Gone = ContentLook(alpha = 0f, scale = null)
        val Shown = ContentLook(alpha = 1f, scale = 1f)
    }
}
