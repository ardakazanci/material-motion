package io.github.ardakazanci.materialmotion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.test.junit4.v2.createComposeRule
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
internal class FadeThroughSequenceTest(
    @Suppress("unused") private val name: String,
    private val scheme: MotionScheme,
) {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun incomingContentAppearsAfterOutgoingContentIsGone() {
        val probe = AlphaProbe(rule) { scheme.fadeThrough() }

        probe.showSecond()
        val frames = probe.frames(SettleFrames)

        val worst = frames.maxOf { it.overlap }
        assertTrue("Both contents were visible, overlap $worst", worst <= Invisible)
        assertEquals(Alphas(first = 0f, second = 1f), frames.last())
    }

    @Test
    fun reversingHalfwayDoesNotJump() {
        val probe = AlphaProbe(rule) { scheme.fadeThrough() }

        for (framesBeforeReversing in 2..18 step 2) {
            probe.showSecond()
            val before = probe.frames(framesBeforeReversing).last()
            probe.showFirst()
            val frames = listOf(before) + probe.frames(SettleFrames)

            val largestStep = frames.zipWithNext { a, b ->
                maxOf(abs(a.first - b.first), abs(a.second - b.second))
            }.max()
            assertTrue(
                "Alpha jumped by $largestStep after reversing at frame $framesBeforeReversing",
                largestStep <= LargestStepPerFrame,
            )
            assertEquals(Alphas(first = 1f, second = 0f), frames.last())
        }
    }

    private fun MotionScheme.fadeThrough(): ContentTransform {
        val fadeOut = fastEffectsSpec<Float>()
        val fadeIn = defaultEffectsSpec<Float>().startingAfter(fadeOut)
        return fadeIn(fadeIn) togetherWith fadeOut(fadeOut)
    }

    companion object {
        private const val SettleFrames = 40
        private const val Invisible = 0.03f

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

/** A custom scheme without springs. */
private object TweenMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = tween(300)
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = tween(200)
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = tween(400)
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = tween(200)
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = tween(100)
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = tween(300)
}
