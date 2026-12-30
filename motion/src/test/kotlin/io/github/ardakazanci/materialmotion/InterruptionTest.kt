package io.github.ardakazanci.materialmotion

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class InterruptionTest(
    private val pattern: ContentPattern,
    @Suppress("unused") private val schemeName: String,
    private val scheme: MotionScheme,
) {
    @get:Rule
    val rule = createComposeRule()

    private var step by mutableStateOf(Step.First)

    @Before
    fun setContent() {
        val motion = MaterialMotion(scheme, Density(1f), LayoutDirection.Ltr)
        rule.setContent {
            Box(Modifier.testTag(Container).background(Color.White)) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { pattern.transition(motion, targetState > initialState) },
                    label = "Step",
                ) { target ->
                    Box(Modifier.testTag(target.name).size(100.dp).background(target.color))
                }
            }
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
    }

    @Test
    fun movingOnHalfwayEndsOnTheLastContent() {
        for (framesBeforeMovingOn in listOf(1, 4, 8, 12, 16)) {
            goTo(Step.Second, frames = framesBeforeMovingOn)
            goTo(Step.Third, frames = SettleFrames)
            assertOnlyVisible(Step.Third)

            goTo(Step.First, frames = SettleFrames)
            assertOnlyVisible(Step.First)
        }
    }

    @Test
    fun changingDirectionManyTimesEndsOnTheLastContent() {
        val taps = listOf(Step.Second, Step.First, Step.Second, Step.Third, Step.First, Step.Third)
        taps.forEach { goTo(it, frames = 5) }
        goTo(Step.Second, frames = SettleFrames)

        assertOnlyVisible(Step.Second)
    }

    private fun goTo(target: Step, frames: Int) {
        rule.runOnUiThread {
            step = target
            Snapshot.sendApplyNotifications()
        }
        repeat(frames) { rule.mainClock.advanceTimeByFrame() }
    }

    /** Checks that [expected] fills the container, and that the others are gone. */
    private fun assertOnlyVisible(expected: Step) {
        val pixels = rule.onNodeWithTag(Container).captureToImage().toPixelMap()
        val colors = buildSet {
            for (x in 0 until pixels.width) for (y in 0 until pixels.height) add(pixels[x, y])
        }
        assertEquals(setOf(expected.color), colors)

        for (other in Step.entries - expected) {
            rule.onNodeWithTag(other.name).assertDoesNotExist()
        }
    }

    private enum class Step(val color: Color) {
        First(Color.Red),
        Second(Color.Green),
        Third(Color.Blue),
    }

    companion object {
        private const val Container = "container"
        private const val SettleFrames = 60

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun parameters(): List<Array<Any>> = ContentPattern.entries.flatMap { pattern ->
            testMotionSchemes.map { (name, scheme) -> arrayOf(pattern, name, scheme) }
        }
    }
}
