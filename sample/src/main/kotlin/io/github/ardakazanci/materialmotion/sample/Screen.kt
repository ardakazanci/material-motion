package io.github.ardakazanci.materialmotion.sample

import androidx.annotation.StringRes

enum class Screen(@param:StringRes val title: Int) {
    Catalog(R.string.app_name),
    SharedAxis(R.string.shared_axis),
    FadeThrough(R.string.fade_through),
    Fade(R.string.fade),
}
