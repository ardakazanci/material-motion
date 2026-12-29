package io.github.ardakazanci.materialmotion

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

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
)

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
