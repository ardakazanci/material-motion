package io.github.ardakazanci.materialmotion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MotionScheme

/** The motion schemes that every transition is tested with, by name. */
internal val testMotionSchemes: Map<String, MotionScheme> = mapOf(
    "standard" to MotionScheme.standard(),
    "expressive" to MotionScheme.expressive(),
    "tween" to TweenMotionScheme,
)

/** A custom scheme without springs, so that every spec has a known duration. */
internal object TweenMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = tween(300, easing = LinearEasing)
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = tween(200, easing = LinearEasing)
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = tween(400, easing = LinearEasing)
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = tween(200, easing = LinearEasing)
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = tween(100, easing = LinearEasing)
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = tween(300, easing = LinearEasing)
}
