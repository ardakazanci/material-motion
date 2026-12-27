package io.github.ardakazanci.materialmotion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import org.junit.Assert.assertEquals
import org.junit.Test

internal class DelayedAnimationSpecTest {
    private val spec = spring<Float>(dampingRatio = 0.9f, stiffness = 700f)
    private val fadeOut = tween<Float>(durationMillis = 100)

    @Test
    fun holdsTheInitialValueWhileTheFadeOutRuns() {
        val animation = spec.startingAfter(fadeOut).scaleUp()

        assertEquals(0.92f, animation.getValueFromNanos(0), 0f)
        assertEquals(0.92f, animation.getValueFromNanos(99.millisToNanos()), 0f)
    }

    @Test
    fun runsTheOriginalSpecAfterTheFadeOut() {
        val delayed = spec.startingAfter(fadeOut).scaleUp()
        val original = spec.scaleUp()

        for (millis in 0L..300L step 20) {
            assertEquals(
                original.getValueFromNanos(millis.millisToNanos()),
                delayed.getValueFromNanos((100 + millis).millisToNanos()),
                0f,
            )
        }
        assertEquals(original.durationNanos + 100.millisToNanos(), delayed.durationNanos)
    }

    @Test
    fun waitsForAsLongAsASpringNeedsToFadeOut() {
        val springFadeOut = spring<Float>(stiffness = 3800f)
        val fadeOutDuration =
            TargetBasedAnimation(springFadeOut, Float.VectorConverter, 1f, 0f).durationNanos

        val delayed = spec.startingAfter(springFadeOut).scaleUp()

        assertEquals(spec.scaleUp().durationNanos + fadeOutDuration, delayed.durationNanos)
    }

    private fun FiniteAnimationSpec<Float>.scaleUp() =
        TargetBasedAnimation(this, Float.VectorConverter, initialValue = 0.92f, targetValue = 1f)

    private fun Number.millisToNanos(): Long = toLong() * 1_000_000
}
