package io.github.ardakazanci.materialmotion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

private const val FadeThroughInitialScale = 0.92f

/**
 * Material 3 transition patterns that take their springs from the theme.
 *
 * Get an instance with [rememberMaterialMotion].
 */
@Stable
public class MaterialMotion internal constructor(
    internal val motionScheme: MotionScheme,
    internal val density: Density,
    internal val layoutDirection: LayoutDirection,
) {
    /**
     * Fades the outgoing content out, and then fades the incoming content in while it grows
     * slightly to its full size.
     *
     * Use it between contents without a strong relationship, such as the destinations of a bottom
     * navigation bar. When the contents have a spatial or navigational relationship, such as the
     * steps of an onboarding flow, use a shared axis transition instead.
     */
    public fun fadeThrough(): ContentTransform {
        val fadeOutSpec = motionScheme.fastEffectsSpec<Float>()
        val fadeInSpec = motionScheme.defaultEffectsSpec<Float>().startingAfter(fadeOutSpec)
        val scaleInSpec = motionScheme.defaultSpatialSpec<Float>().startingAfter(fadeOutSpec)

        val enter = fadeIn(fadeInSpec) + scaleIn(scaleInSpec, FadeThroughInitialScale)
        return enter togetherWith fadeOut(fadeOutSpec)
    }
}

/**
 * Returns the [MaterialMotion] for the current theme, density and layout direction.
 *
 * Call it outside of `transitionSpec`, which isn't composable and can't read the theme itself.
 *
 * The same instance is returned until the motion scheme, density or layout direction changes.
 */
@Composable
public fun rememberMaterialMotion(): MaterialMotion {
    val motionScheme = MaterialTheme.motionScheme
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    return remember(motionScheme, density, layoutDirection) {
        MaterialMotion(motionScheme, density, layoutDirection)
    }
}
