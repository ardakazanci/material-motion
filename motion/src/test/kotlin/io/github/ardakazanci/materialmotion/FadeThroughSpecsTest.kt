package io.github.ardakazanci.materialmotion

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class FadeThroughSpecsTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun scaleUsesASpatialSpecAndFadesUseEffectsSpecs() {
        val motion = MaterialMotion(TweenMotionScheme, Density(1f), LayoutDirection.Ltr)
        val probe = TransitionProbe(rule) { motion.fadeThrough() }

        probe.showSecond()
        val frames = probe.frames(40)

        val fadeOutEnd = frames.millisUntil { it.first.alpha == 0f }
        val fadeInEnd = frames.millisUntil { it.second.alpha == 1f }
        val scaleEnd = frames.millisUntil { it.second.scale == 1f }
        assertEquals("Fade out, fast effects", 100f, fadeOutEnd, TwoFrames)
        assertEquals("Fade in, default effects", 100f + 200f, fadeInEnd, TwoFrames)
        assertEquals("Scale, default spatial", 100f + 300f, scaleEnd, TwoFrames)
    }

    private fun List<Frame>.millisUntil(finished: (Frame) -> Boolean): Float =
        indexOfFirst(finished) * FrameMillis

    private companion object {
        const val FrameMillis = 16f
        const val TwoFrames = 2 * FrameMillis
    }
}
