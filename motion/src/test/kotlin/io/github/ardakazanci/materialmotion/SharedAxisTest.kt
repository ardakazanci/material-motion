package io.github.ardakazanci.materialmotion

import androidx.compose.animation.ContentTransform
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.geometry.Offset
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
internal class SharedAxisTest(
    private val case: SharedAxisCase,
    @Suppress("unused") private val schemeName: String,
    private val scheme: MotionScheme,
) {
    @get:Rule
    val rule = createComposeRule()

    private val probe by lazy {
        val motion = MaterialMotion(scheme, Density(1f), case.layoutDirection)
        TransitionProbe(rule, case.layoutDirection) { toSecond ->
            // Going back to the first content reverses the direction of the case.
            case.transition(motion, if (toSecond) case.forward else !case.forward)
        }
    }

    @Test
    fun contentsMoveInTheDirectionOfTheAxis() {
        probe.showSecond()
        val frames = probe.frames(SettleFrames)

        val enteredFrom = frames.firstNotNullOf { it.second.pose }
        val exitedTo = frames.mapNotNull { it.first.pose }.last()
        assertPose("Entered from", case.enterFrom, enteredFrom, tolerance = 0.001f)
        assertPose("Exited to", case.exitTo, exitedTo, tolerance = ExitTolerance)
        assertEquals(Frame(first = ContentLook.Gone, second = ContentLook.Shown), frames.last())
    }

    @Test
    fun incomingContentAppearsAfterOutgoingContentIsGone() {
        probe.showSecond()

        val worst = probe.frames(SettleFrames).maxOf { it.overlap }

        assertTrue("Both contents were visible, overlap $worst", worst <= Invisible)
    }

    @Test
    fun reversingHalfwayDoesNotJump() {
        for (framesBeforeReversing in listOf(4, 12)) {
            probe.showSecond()
            val before = probe.frames(framesBeforeReversing).last()
            probe.showFirst()
            val frames = listOf(before) + probe.frames(SettleFrames)

            for (poses in listOf(frames.map { it.first.pose }, frames.map { it.second.pose })) {
                poses.filterNotNull().zipWithNext().forEach { (a, b) ->
                    val offsetStep = (a.offset - b.offset).getDistance()
                    assertTrue("Offset jumped by $offsetStep", offsetStep <= LargestOffsetStep)
                    val scaleStep = abs(a.scale - b.scale)
                    assertTrue("Scale jumped by $scaleStep", scaleStep <= LargestScaleStep)
                }
            }
            assertEquals(Frame(first = ContentLook.Shown, second = ContentLook.Gone), frames.last())
        }
    }

    /** The [tolerance] is a fraction of the slide distance and of the full size. */
    private fun assertPose(message: String, expected: Pose, actual: Pose, tolerance: Float) {
        assertEquals("$message, x", expected.offset.x, actual.offset.x, tolerance * SlideDistance)
        assertEquals("$message, y", expected.offset.y, actual.offset.y, tolerance * SlideDistance)
        assertEquals("$message, scale", expected.scale, actual.scale, tolerance)
    }

    companion object {
        private const val SettleFrames = 50
        private const val Invisible = 0.03f

        private const val SlideDistance = 30f

        // The outgoing content is already invisible and is removed just before it reaches its end.
        private const val ExitTolerance = 0.06f

        // A quarter of the whole movement in one frame.
        private const val LargestOffsetStep = SlideDistance / 4
        private const val LargestScaleStep = 0.05f

        private val start = Pose(offset = Offset(-SlideDistance, 0f))
        private val end = Pose(offset = Offset(SlideDistance, 0f))
        private val above = Pose(offset = Offset(0f, -SlideDistance))
        private val below = Pose(offset = Offset(0f, SlideDistance))
        private val behind = Pose(scale = 0.8f)
        private val inFront = Pose(scale = 1.1f)

        private val cases = listOf(
            SharedAxisCase("X", MaterialMotion::sharedAxisX, true, enterFrom = end, exitTo = start),
            SharedAxisCase("X", MaterialMotion::sharedAxisX, false, enterFrom = start, exitTo = end),
            SharedAxisCase(
                "X", MaterialMotion::sharedAxisX, true, enterFrom = start, exitTo = end,
                layoutDirection = LayoutDirection.Rtl,
            ),
            SharedAxisCase(
                "X", MaterialMotion::sharedAxisX, false, enterFrom = end, exitTo = start,
                layoutDirection = LayoutDirection.Rtl,
            ),
            SharedAxisCase("Y", MaterialMotion::sharedAxisY, true, enterFrom = below, exitTo = above),
            SharedAxisCase("Y", MaterialMotion::sharedAxisY, false, enterFrom = above, exitTo = below),
            SharedAxisCase("Z", MaterialMotion::sharedAxisZ, true, enterFrom = behind, exitTo = inFront),
            SharedAxisCase("Z", MaterialMotion::sharedAxisZ, false, enterFrom = inFront, exitTo = behind),
        )

        private val schemes = mapOf(
            "standard" to MotionScheme.standard(),
            "expressive" to MotionScheme.expressive(),
            "tween" to TweenMotionScheme,
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}, {1}")
        fun parameters(): List<Array<Any>> = cases.flatMap { case ->
            schemes.map { (name, scheme) -> arrayOf(case, name, scheme) }
        }
    }
}

/** A direction on one axis, with the poses where the contents are expected to start and end. */
internal class SharedAxisCase(
    private val axis: String,
    val transition: (MaterialMotion, Boolean) -> ContentTransform,
    val forward: Boolean,
    val enterFrom: Pose,
    val exitTo: Pose,
    val layoutDirection: LayoutDirection = LayoutDirection.Ltr,
) {
    override fun toString(): String =
        "$axis ${if (forward) "forward" else "backward"} $layoutDirection"
}
