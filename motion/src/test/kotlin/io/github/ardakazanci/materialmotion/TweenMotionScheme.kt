package io.github.ardakazanci.materialmotion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.material3.MotionScheme

/** A custom scheme without springs, so that every spec has a known duration. */
internal object TweenMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = tween(300)
    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = tween(200)
    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = tween(400)
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = tween(200)
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = tween(100)
    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = tween(300)
}
