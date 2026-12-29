package io.github.ardakazanci.materialmotion

import androidx.compose.material3.MotionScheme
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class FadeThroughTest(
    @Suppress("unused") private val name: String,
    private val scheme: MotionScheme,
) {
    @get:Rule
    val rule = createComposeRule()

    private val probe by lazy {
        val motion = MaterialMotion(scheme, Density(1f), LayoutDirection.Ltr)
        TransitionProbe(rule) { motion.fadeThrough() }
    }

    @Test
    fun incomingContentAppearsAfterOutgoingContentIsGone() {
        probe.showSecond()
        val frames = probe.frames(SettleFrames)

        val worst = frames.maxOf { it.overlap }
        assertTrue("Both contents were visible, overlap $worst", worst <= Invisible)
        assertEquals(Frame(first = ContentLook.Gone, second = ContentLook.Shown), frames.last())
    }

    @Test
    fun incomingContentGrowsFrom92PercentToFullSize() {
        probe.showSecond()
        val scales = probe.frames(SettleFrames).mapNotNull { it.second.pose?.scale }

        assertEquals(0.92f, scales.first(), ScaleTolerance)
        assertEquals(0.92f, scales.min(), ScaleTolerance)
        assertEquals(1f, scales.last(), 0f)
    }

    @Test
    fun outgoingContentKeepsItsSize() {
        probe.showSecond()
        val firstLeaving = probe.frames(SettleFrames).mapNotNull { it.first.pose }
        probe.showFirst()
        val secondLeaving = probe.frames(SettleFrames).mapNotNull { it.second.pose }

        assertEquals(setOf(Pose()), firstLeaving.toSet())
        assertEquals(setOf(Pose()), secondLeaving.toSet())
    }

    @Test
    fun reversingHalfwayDoesNotJump() {
        for (framesBeforeReversing in 2..18 step 2) {
            probe.showSecond()
            val before = probe.frames(framesBeforeReversing).last()
            probe.showFirst()
            val frames = listOf(before) + probe.frames(SettleFrames)

            val largestStep = frames.zipWithNext { a, b ->
                maxOf(abs(a.first.alpha - b.first.alpha), abs(a.second.alpha - b.second.alpha))
            }.max()
            assertTrue(
                "Alpha jumped by $largestStep after reversing at frame $framesBeforeReversing",
                largestStep <= LargestStepPerFrame,
            )
            assertEquals(Frame(first = ContentLook.Shown, second = ContentLook.Gone), frames.last())
        }
    }

    companion object {
        private const val SettleFrames = 40
        private const val Invisible = 0.03f
        private const val ScaleTolerance = 0.001f

        // The fastest effects spring moves alpha by about a third in one 16 ms frame.
        private const val LargestStepPerFrame = 0.4f

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun schemes(): List<Array<Any>> = listOf(
            arrayOf("standard", MotionScheme.standard()),
            arrayOf("expressive", MotionScheme.expressive()),
            arrayOf("tween", TweenMotionScheme),
        )
    }
}
