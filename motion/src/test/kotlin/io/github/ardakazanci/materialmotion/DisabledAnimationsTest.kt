package io.github.ardakazanci.materialmotion

import androidx.compose.material3.MotionScheme
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Runs the transitions the way they run when the system animator duration scale is 0. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class DisabledAnimationsTest(
    @Suppress("unused") private val schemeName: String,
    scheme: MotionScheme,
) {
    @get:Rule
    val rule = createComposeRule(ComposeUiTestConfig(effectContext = AnimationsOff))

    private val motion = MaterialMotion(scheme, Density(1f), LayoutDirection.Ltr)

    @Test
    fun sharedAxisXShowsNewContentAtOnce() = assertShowsNewContentAtOnce(ContentPattern.SharedAxisX)

    @Test
    fun sharedAxisYShowsNewContentAtOnce() = assertShowsNewContentAtOnce(ContentPattern.SharedAxisY)

    @Test
    fun sharedAxisZShowsNewContentAtOnce() = assertShowsNewContentAtOnce(ContentPattern.SharedAxisZ)

    @Test
    fun fadeThroughShowsNewContentAtOnce() = assertShowsNewContentAtOnce(ContentPattern.FadeThrough)

    @Test
    fun fadeShowsAndHidesTheElementAtOnce() {
        val probe = VisibilityProbe(rule, motion.fadeEnter(), motion.fadeExit())

        probe.show()
        val entering = probe.frames(FrameCount)
        probe.hide()
        val exiting = probe.frames(FrameCount)

        assertEquals(0f, entering.first().alpha, 0f)
        assertEquals(setOf(ContentLook.Shown), entering.drop(1).toSet())
        assertEquals(ContentLook.Shown, exiting.first())
        assertEquals(setOf(ContentLook.Gone), exiting.drop(1).toSet())
    }

    /** The first frame still shows the old content, and every later one only the new content. */
    private fun assertShowsNewContentAtOnce(pattern: ContentPattern) {
        val probe = TransitionProbe(rule) { toSecond -> pattern.transition(motion, toSecond) }

        probe.showSecond()
        val frames = probe.frames(FrameCount)

        assertEquals(ContentLook.Shown, frames.first().first)
        assertEquals(0f, frames.first().second.alpha, 0f)
        val newContentOnly = Frame(first = ContentLook.Gone, second = ContentLook.Shown)
        assertEquals(setOf(newContentOnly), frames.drop(1).toSet())
    }

    companion object {
        private const val FrameCount = 5

        private val AnimationsOff = object : MotionDurationScale {
            override val scaleFactor = 0f
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun schemes(): List<Array<Any>> =
            testMotionSchemes.map { (name, scheme) -> arrayOf(name, scheme) }
    }
}
