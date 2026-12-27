package io.github.ardakazanci.materialmotion

import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.VectorizedFiniteAnimationSpec

/**
 * Returns a spec that waits until [fadeOut] has taken content from opaque to transparent, and then
 * runs this spec.
 *
 * Springs have no fixed duration, so the wait is taken from [fadeOut] itself. It follows the theme
 * when the motion scheme changes.
 */
internal fun <T> FiniteAnimationSpec<T>.startingAfter(
    fadeOut: FiniteAnimationSpec<Float>,
): FiniteAnimationSpec<T> = DelayedAnimationSpec(this, delayNanos = fadeOut.fadeOutDurationNanos())

private fun FiniteAnimationSpec<Float>.fadeOutDurationNanos(): Long =
    vectorize(Float.VectorConverter).getDurationNanos(
        initialValue = AnimationVector1D(1f),
        targetValue = AnimationVector1D(0f),
        initialVelocity = AnimationVector1D(0f),
    )

private class DelayedAnimationSpec<T>(
    private val spec: FiniteAnimationSpec<T>,
    private val delayNanos: Long,
) : FiniteAnimationSpec<T> {
    override fun <V : AnimationVector> vectorize(
        converter: TwoWayConverter<T, V>,
    ): VectorizedFiniteAnimationSpec<V> =
        VectorizedDelayedAnimationSpec(spec.vectorize(converter), delayNanos)
}

private class VectorizedDelayedAnimationSpec<V : AnimationVector>(
    private val spec: VectorizedFiniteAnimationSpec<V>,
    private val delayNanos: Long,
) : VectorizedFiniteAnimationSpec<V> {
    override fun getValueFromNanos(
        playTimeNanos: Long,
        initialValue: V,
        targetValue: V,
        initialVelocity: V,
    ): V = if (playTimeNanos < delayNanos) {
        initialValue
    } else {
        spec.getValueFromNanos(
            playTimeNanos = playTimeNanos - delayNanos,
            initialValue = initialValue,
            targetValue = targetValue,
            initialVelocity = initialVelocity,
        )
    }

    override fun getVelocityFromNanos(
        playTimeNanos: Long,
        initialValue: V,
        targetValue: V,
        initialVelocity: V,
    ): V = if (playTimeNanos < delayNanos) {
        initialVelocity
    } else {
        spec.getVelocityFromNanos(
            playTimeNanos = playTimeNanos - delayNanos,
            initialValue = initialValue,
            targetValue = targetValue,
            initialVelocity = initialVelocity,
        )
    }

    override fun getDurationNanos(
        initialValue: V,
        targetValue: V,
        initialVelocity: V,
    ): Long = delayNanos + spec.getDurationNanos(
        initialValue = initialValue,
        targetValue = targetValue,
        initialVelocity = initialVelocity,
    )
}
