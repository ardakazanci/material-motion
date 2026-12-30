package io.github.ardakazanci.materialmotion

import androidx.compose.animation.ContentTransform
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Checks how long each part runs, which shows the spec that it takes from the motion scheme. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class TransitionSpecsTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun fadeThrough() {
        val frames = play { fadeThrough() }

        frames.assertFadesUseEffectsSpecs()
        frames.assertIncomingContentUsesSpatialSpec()
    }

    @Test
    fun sharedAxisX() = assertSharedAxisSpecs { sharedAxisX(forward = true) }

    @Test
    fun sharedAxisY() = assertSharedAxisSpecs { sharedAxisY(forward = true) }

    @Test
    fun sharedAxisZ() = assertSharedAxisSpecs { sharedAxisZ(forward = true) }

    @Test
    fun fade() {
        val motion = MaterialMotion(TweenMotionScheme, Density(1f), LayoutDirection.Ltr)
        val probe = VisibilityProbe(rule, motion.fadeEnter(), motion.fadeExit())

        probe.show()
        val entering = probe.frames(40)
        probe.hide()
        val exiting = probe.frames(40)

        val fadeInEnd = entering.millisUntil { it.alpha == 1f }
        val scaleEnd = entering.millisUntil { it.pose == Pose() }
        val fadeOutEnd = exiting.millisUntil { it == ContentLook.Gone }
        assertEquals("Fade in, fast effects", 100f, fadeInEnd, TwoFrames)
        assertEquals("Scale, fast spatial", 200f, scaleEnd, TwoFrames)
        assertEquals("Fade out, fast effects", 100f, fadeOutEnd, TwoFrames)
    }

    @Test
    fun slideDistanceFollowsTheDensity() {
        val frames = play(Density(3f)) { sharedAxisX(forward = true) }

        assertEquals(90f, frames.firstNotNullOf { it.second.pose }.offset.x, 0f)
    }

    private fun assertSharedAxisSpecs(transition: MaterialMotion.() -> ContentTransform) {
        val frames = play(transition = transition)

        frames.assertFadesUseEffectsSpecs()
        frames.assertIncomingContentUsesSpatialSpec()
        val exitEnd = frames.millisUntil { it.first.pose == null }
        assertEquals("Exit, default spatial", 300f, exitEnd, TwoFrames)
    }

    private fun play(
        density: Density = Density(1f),
        transition: MaterialMotion.() -> ContentTransform,
    ): List<Frame> {
        val motion = MaterialMotion(TweenMotionScheme, density, LayoutDirection.Ltr)
        val probe = TransitionProbe(rule) { motion.transition() }
        probe.showSecond()
        return probe.frames(40)
    }

    private fun List<Frame>.assertFadesUseEffectsSpecs() {
        val fadeOutEnd = millisUntil { it.first.alpha == 0f }
        val fadeInEnd = millisUntil { it.second.alpha == 1f }
        assertEquals("Fade out, fast effects", 100f, fadeOutEnd, TwoFrames)
        assertEquals("Fade in, default effects", 100f + 200f, fadeInEnd, TwoFrames)
    }

    private fun List<Frame>.assertIncomingContentUsesSpatialSpec() {
        val enterEnd = millisUntil { it.second.pose == Pose() }
        assertEquals("Enter, default spatial", 100f + 300f, enterEnd, TwoFrames)
    }

    private fun <T> List<T>.millisUntil(finished: (T) -> Boolean): Float =
        indexOfFirst(finished) * FrameMillis

    private companion object {
        const val FrameMillis = 16f
        const val TwoFrames = 2 * FrameMillis
    }
}
