package io.github.ardakazanci.materialmotion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.ui.unit.dp

private val SharedAxisSlideDistance = 30.dp
private const val SharedAxisBehindScale = 0.8f
private const val SharedAxisInFrontScale = 1.1f
private const val FadeThroughInitialScale = 0.92f
private const val FadeInitialScale = 0.8f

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
     * Slides both contents horizontally while it fades through from one to the other.
     *
     * Use it between contents that sit side by side, such as the steps of an onboarding flow. When
     * the contents have no spatial relationship, use [fadeThrough] instead.
     *
     * @param forward true to move on to the next content, which comes in from the end of the layout,
     * or false to go back. The direction is mirrored in right-to-left layouts.
     */
    public fun sharedAxisX(forward: Boolean): ContentTransform {
        val towardsNext = if (layoutDirection == LayoutDirection.Ltr) forward else !forward
        val offset = slideOffset(towardsNext)
        return fadeThroughWith(
            enter = slideInHorizontally(incomingSpatialSpec()) { offset },
            exit = slideOutHorizontally(outgoingSpatialSpec()) { -offset },
        )
    }

    /**
     * Slides both contents vertically while it fades through from one to the other.
     *
     * Use it between contents that sit above each other, such as the steps of a vertical stepper.
     * When the contents have no spatial relationship, use [fadeThrough] instead.
     *
     * @param forward true to move on to the next content, which comes in from below, or false to go
     * back.
     */
    public fun sharedAxisY(forward: Boolean): ContentTransform {
        val offset = slideOffset(forward)
        return fadeThroughWith(
            enter = slideInVertically(incomingSpatialSpec()) { offset },
            exit = slideOutVertically(outgoingSpatialSpec()) { -offset },
        )
    }

    /**
     * Scales both contents while it fades through from one to the other.
     *
     * Use it between contents on different levels of a hierarchy, such as a list and the details of
     * one of its items. When the contents have no such relationship, use [fadeThrough] instead.
     *
     * @param forward true to go one level deeper, where both contents grow, or false to go back,
     * where both contents shrink.
     */
    public fun sharedAxisZ(forward: Boolean): ContentTransform {
        val enterFrom = if (forward) SharedAxisBehindScale else SharedAxisInFrontScale
        val exitTo = if (forward) SharedAxisInFrontScale else SharedAxisBehindScale
        return fadeThroughWith(
            enter = scaleIn(incomingSpatialSpec(), initialScale = enterFrom),
            exit = scaleOut(outgoingSpatialSpec(), targetScale = exitTo),
        )
    }

    /**
     * Fades the outgoing content out, and then fades the incoming content in while it grows
     * slightly to its full size.
     *
     * Use it between contents without a strong relationship, such as the destinations of a bottom
     * navigation bar. When the contents have a spatial or navigational relationship, use
     * [sharedAxisX], [sharedAxisY] or [sharedAxisZ] instead.
     */
    public fun fadeThrough(): ContentTransform = fadeThroughWith(
        enter = scaleIn(incomingSpatialSpec(), initialScale = FadeThroughInitialScale),
        exit = ExitTransition.None,
    )

    /**
     * Fades an element in while it grows to its full size.
     *
     * Use it with `AnimatedVisibility`, together with [fadeExit], for an element that enters within
     * the screen, such as a floating action button. To replace one content with another, use
     * [fadeThrough] or a shared axis transition instead.
     *
     * Compose clips an element to its bounds while it fades. If the element has a shadow, add
     * padding around it inside `AnimatedVisibility`.
     */
    public fun fadeEnter(): EnterTransition =
        fadeIn(motionScheme.fastEffectsSpec()) +
            scaleIn(motionScheme.fastSpatialSpec(), initialScale = FadeInitialScale)

    /**
     * Fades an element out without changing its size, so that it draws less attention than when it
     * entered.
     *
     * Use it with `AnimatedVisibility`, together with [fadeEnter].
     */
    public fun fadeExit(): ExitTransition = fadeOut(fadeOutSpec())

    /** Adds [enter] and [exit] to a fade out that is followed by a fade in. */
    private fun fadeThroughWith(enter: EnterTransition, exit: ExitTransition): ContentTransform {
        val fadeIn = fadeIn(motionScheme.defaultEffectsSpec<Float>().startingAfter(fadeOutSpec()))
        val fadeOut = fadeOut(fadeOutSpec())
        return fadeIn + enter togetherWith fadeOut + exit
    }

    private fun fadeOutSpec(): FiniteAnimationSpec<Float> = motionScheme.fastEffectsSpec()

    private fun <T> outgoingSpatialSpec(): FiniteAnimationSpec<T> = motionScheme.defaultSpatialSpec()

    /** Waits for the fade out, because the incoming content can't be seen moving before that. */
    private fun <T> incomingSpatialSpec(): FiniteAnimationSpec<T> =
        motionScheme.defaultSpatialSpec<T>().startingAfter(fadeOutSpec())

    private fun slideOffset(positive: Boolean): Int {
        val distance = with(density) { SharedAxisSlideDistance.roundToPx() }
        return if (positive) distance else -distance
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
