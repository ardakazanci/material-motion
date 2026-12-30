package io.github.ardakazanci.materialmotion

import androidx.compose.animation.ContentTransform

/** The patterns that replace one content with another. */
internal enum class ContentPattern(
    val transition: MaterialMotion.(forward: Boolean) -> ContentTransform,
) {
    SharedAxisX({ forward -> sharedAxisX(forward) }),
    SharedAxisY({ forward -> sharedAxisY(forward) }),
    SharedAxisZ({ forward -> sharedAxisZ(forward) }),
    FadeThrough({ fadeThrough() }),
}
