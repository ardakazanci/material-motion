# Material Motion for Jetpack Compose

[![Maven Central](https://img.shields.io/maven-central/v/io.github.ardakazanci/material-motion?color=0b7a55)](https://central.sonatype.com/artifact/io.github.ardakazanci/material-motion)
![Minimum SDK 24](https://img.shields.io/badge/min_SDK-24-0052cc)
[![Apache 2.0 license](https://img.shields.io/badge/license-Apache_2.0-6750a4)](LICENSE.md)
[![Sponsor on GitHub](https://img.shields.io/badge/Sponsor-EA4AAA?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ardakazanci)
[![Support on Buy Me a Coffee](https://img.shields.io/badge/Buy_Me_a_Coffee-Support-FFDD00?logo=buymeacoffee&logoColor=000000)](https://buymeacoffee.com/ardakazanci)

Material 3 transition patterns for Jetpack Compose, driven by your theme's `MotionScheme`.

## Why

Compose Material 3 already answers how things should move: `MaterialTheme.motionScheme` provides the springs. It doesn't include the patterns that say what should move, such as shared axis or fade through. In a Views app those come with Material Components for Android.

Material Motion fills that gap. The patterns take their springs from the theme, so switching to `MotionScheme.expressive()` changes every transition with it.

## Installation

```kotlin
dependencies {
    implementation("io.github.ardakazanci:material-motion:0.1.0")
}
```

Your app needs `minSdk` 24, `compileSdk` 37.1 and Android Gradle Plugin 9.1, or newer. The library brings Compose BOM 2026.12.00 with it, which replaces an older BOM in your app.

The API can still change before 1.0. [CHANGELOG.md](CHANGELOG.md) lists what changed in each version.

## Patterns

Every example starts with the motion of the current theme:

```kotlin
val motion = rememberMaterialMotion()
```

### Shared axis

For steps and screens with a spatial relationship. The content moves along the X, Y or Z axis, and `sharedAxisX` is mirrored in right-to-left layouts.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/media/shared-axis-dark.webp">
  <img src="docs/media/shared-axis-light.webp" alt="Steps of a sign-up flow that slide sideways, slide vertically and scale" width="320">
</picture>

```kotlin
AnimatedContent(
    targetState = step,
    transitionSpec = {
        val forward = targetState > initialState
        motion.sharedAxisX(forward)
    },
) { target ->
    StepContent(target)
}
```

Use `sharedAxisY` or `sharedAxisZ` in the same way for the other two axes.

### Fade through

For destinations without a strong relationship, such as those of a navigation bar.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/media/fade-through-dark.webp">
  <img src="docs/media/fade-through-light.webp" alt="Destinations of a navigation bar that fade out before the next one fades in" width="320">
</picture>

```kotlin
AnimatedContent(
    targetState = destination,
    transitionSpec = { motion.fadeThrough() },
) { target ->
    DestinationContent(target)
}
```

### Fade

For elements that enter or exit within the screen, such as a floating action button.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/media/fade-dark.webp">
  <img src="docs/media/fade-light.webp" alt="A button that fades in when a list is scrolled down and fades out at the top" width="320">
</picture>

```kotlin
AnimatedVisibility(
    visible = isScrolledDown,
    enter = motion.fadeEnter(),
    exit = motion.fadeExit(),
) {
    ScrollToTopButton()
}
```

### Container transform

For a container that turns into another one. Planned in [#11](https://github.com/ardakazanci/material-motion/issues/11).

## Usage

The functions return the standard Compose transition types, so they fit into `AnimatedContent` and `AnimatedVisibility` without new containers.

Run the `sample` app to try each transition with the standard and expressive motion schemes.

## Contributing

Ideas, bug reports and pull requests are welcome. Work starts from an [issue](https://github.com/ardakazanci/material-motion/issues), and [CONTRIBUTING.md](CONTRIBUTING.md) explains the rest.

## Support

If this project is useful to you, you can support it through [GitHub Sponsors](https://github.com/sponsors/ardakazanci) or [Buy Me a Coffee](https://buymeacoffee.com/ardakazanci). Thank you!

## License

[Apache License 2.0](LICENSE.md)

This is an independent project. It is not affiliated with or endorsed by Google.
