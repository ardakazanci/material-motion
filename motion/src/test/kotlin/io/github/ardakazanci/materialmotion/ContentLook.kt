package io.github.ardakazanci.materialmotion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.test.SemanticsNodeInteraction

/** How a content looks in one frame. The [pose] is null while the content isn't composed. */
internal data class ContentLook(val alpha: Float, val pose: Pose?) {
    companion object {
        val Gone = ContentLook(alpha = 0f, pose = null)
        val Shown = ContentLook(alpha = 1f, pose = Pose())
    }
}

/** Where a content is and how large it is, compared to its place at rest. */
internal data class Pose(val offset: Offset = Offset.Zero, val scale: Float = 1f)

/** Reads the alpha of black content on a white background, halfway down the image. */
internal fun PixelMap.alphaAt(x: Int): Float = 1f - this[x, height / 2].red

/** Returns the pose of a content that fills [container] at rest, or null once it is removed. */
internal fun LayoutCoordinates.poseIn(container: SemanticsNodeInteraction): Pose? {
    if (!isAttached) return null
    val bounds = container.fetchSemanticsNode().layoutInfo.coordinates
        .localBoundingBoxOf(this, clipBounds = false)
    return Pose(
        offset = bounds.center - Offset(size.width / 2f, size.height / 2f),
        scale = bounds.width / size.width,
    )
}
