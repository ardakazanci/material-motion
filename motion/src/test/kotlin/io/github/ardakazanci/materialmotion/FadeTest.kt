package io.github.ardakazanci.materialmotion

import androidx.compose.material3.MotionScheme
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.ComposeUiTestConfig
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
internal class FadeTest(
    @Suppress("unused") private val name: String,
    private val scheme: MotionScheme,
) {
    @get:Rule
    val rule = createComposeRule(ComposeUiTestConfig(effectContext = SlowMotion))

    private val probe by lazy {
        val motion = MaterialMotion(scheme, Density(1f), LayoutDirection.Ltr)
        VisibilityProbe(rule, motion.fadeEnter(), motion.fadeExit())
    }

    @Test
    fun enteringFadesInAndGrowsFrom80Percent() {
        probe.show()
        val looks = probe.frames(SettleFrames).filter { it.pose != null }

        val start = looks.first()
        assertEquals(0f, start.alpha, 0f)
        assertEquals(0.8f, start.pose!!.scale, 0.001f)
        assertEquals(ContentLook.Shown, looks.last())
    }

    @Test
    fun exitingFadesOutWithoutScaling() {
        probe.show()
        probe.frames(SettleFrames)
        probe.hide()
        val looks = probe.frames(SettleFrames)

        assertEquals(setOf(Pose()), looks.mapNotNull { it.pose }.toSet())
        assertEquals(ContentLook.Gone, looks.last())
    }

    @Test
    fun hidingWhileEnteringDoesNotJump() {
        for (framesBeforeReversing in 6..24 step 6) {
            probe.show()
            val before = probe.frames(framesBeforeReversing).last()
            probe.hide()
            val looks = listOf(before) + probe.frames(SettleFrames)

            assertNoJumps(looks)
            assertEquals(ContentLook.Gone, looks.last())
        }
    }

    @Test
    fun showingWhileExitingDoesNotJump() {
        probe.show()
        probe.frames(SettleFrames)
        for (framesBeforeReversing in 6..12 step 3) {
            probe.hide()
            val before = probe.frames(framesBeforeReversing).last()
            probe.show()
            val looks = listOf(before) + probe.frames(SettleFrames)

            assertNoJumps(looks)
            assertEquals(ContentLook.Shown, looks.last())
        }
    }

    private fun assertNoJumps(looks: List<ContentLook>) {
        looks.zipWithNext().forEach { (a, b) ->
            val alphaStep = abs(a.alpha - b.alpha)
            assertTrue("Alpha jumped by $alphaStep", alphaStep <= LargestAlphaStep)
        }
        looks.mapNotNull { it.pose }.zipWithNext().forEach { (a, b) ->
            val scaleStep = abs(a.scale - b.scale)
            assertTrue("Scale jumped by $scaleStep", scaleStep <= LargestScaleStep)
        }
    }

    companion object {
        private const val SettleFrames = 120

        private const val LargestAlphaStep = 0.25f
        private const val LargestScaleStep = 0.04f

        /**
         * At full speed the springs move so far in one frame that it looks like a jump. Three times
         * slower, the largest steps are small enough to tell them apart.
         */
        private val SlowMotion = object : MotionDurationScale {
            override val scaleFactor = 3f
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun schemes(): List<Array<Any>> =
            testMotionSchemes.map { (name, scheme) -> arrayOf(name, scheme) }
    }
}
