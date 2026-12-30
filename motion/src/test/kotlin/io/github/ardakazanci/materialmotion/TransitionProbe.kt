package io.github.ardakazanci.materialmotion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Plays a transition between two contents, one frame at a time, and measures the alpha, scale and
 * offset of each content.
 *
 * The contents are black on white and fill one half each. They are large enough that a content still
 * covers the pixel its alpha is read from after it moves by 30dp, and never covers the other one.
 */
internal class TransitionProbe(
    private val rule: ComposeContentTestRule,
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    transform: (toSecond: Boolean) -> ContentTransform,
) {
    private var showSecond by mutableStateOf(false)
    private var firstCoordinates: LayoutCoordinates? = null
    private var secondCoordinates: LayoutCoordinates? = null

    init {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                Box(Modifier.testTag(Tag).background(Color.White)) {
                    AnimatedContent(
                        targetState = showSecond,
                        transitionSpec = { transform(targetState) },
                        label = "TransitionProbe",
                    ) { second ->
                        val trackPlacement = Modifier.onPlaced {
                            if (second) secondCoordinates = it else firstCoordinates = it
                        }
                        Canvas(trackPlacement.size(200.dp)) {
                            val half = Size(size.width / 2, size.height)
                            val start = Offset(if (second) half.width else 0f, 0f)
                            drawRect(Color.Black, topLeft = start, size = half)
                        }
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
        val probe = rule.onNodeWithTag(Tag)
        val pixels = probe.captureToImage().toPixelMap()
        return Frame(
            first = ContentLook(
                alpha = pixels.alphaAt(pixels.width / 4),
                pose = firstCoordinates?.poseIn(probe),
            ),
            second = ContentLook(
                alpha = pixels.alphaAt(pixels.width * 3 / 4),
                pose = secondCoordinates?.poseIn(probe),
            ),
        )
    }

    private companion object {
        const val Tag = "probe"
    }
}

internal data class Frame(val first: ContentLook, val second: ContentLook) {
    val overlap: Float get() = minOf(first.alpha, second.alpha)
}
