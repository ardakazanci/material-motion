<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/media/banner-dark.svg">
    <img src="docs/media/banner-light.svg" alt="Material Motion: an illustration of shared axis, fade through and container transform" width="100%">
  </picture>
</p>

# Material Motion

![Status: work in progress](https://img.shields.io/badge/status-work_in_progress-d97706)
![Minimum SDK 24](https://img.shields.io/badge/min_SDK-24-0052cc)
[![Apache 2.0 license](https://img.shields.io/badge/license-Apache_2.0-6750a4)](LICENSE.md)

Material 3 transition patterns for Jetpack Compose, driven by your theme's `MotionScheme`.

> [!WARNING]
> **Work in progress.** Shared axis, fade through and fade work, but nothing is published yet. Follow the [0.1.0 milestone](https://github.com/ardakazanci/material-motion/milestone/1) to see how far along it is.

## Why

Compose Material 3 already answers how things should move: `MaterialTheme.motionScheme` provides the springs. It doesn't include the patterns that say what should move, such as shared axis or fade through. In a Views app those come with Material Components for Android.

Material Motion fills that gap. The patterns take their springs from the theme, so switching to `MotionScheme.expressive()` changes every transition with it.

## Patterns

| Pattern | Use it for | Status |
|---|---|---|
| Shared axis | Steps and screens with a spatial relationship | Done in [#4](https://github.com/ardakazanci/material-motion/issues/4) |
| Fade through | Destinations without a strong relationship | Done in [#5](https://github.com/ardakazanci/material-motion/issues/5) |
| Fade | Elements that enter or exit within the screen | Done in [#6](https://github.com/ardakazanci/material-motion/issues/6) |
| Container transform | A container that turns into another one | Planned in [#11](https://github.com/ardakazanci/material-motion/issues/11) |

## Usage

The API can still change before the first release.

```kotlin
val motion = rememberMaterialMotion()

AnimatedContent(
    targetState = step,
    transitionSpec = { motion.sharedAxisX(forward = targetState > initialState) },
) { StepContent(it) }
```

Run the `sample` app to try each transition with the standard and expressive motion schemes.

The functions return the standard Compose transition types, so they fit into `AnimatedContent` and `AnimatedVisibility` without new containers.

## Contributing

Ideas, bug reports and pull requests are welcome. Work starts from an [issue](https://github.com/ardakazanci/material-motion/issues), and [CONTRIBUTING.md](CONTRIBUTING.md) explains the rest.

## Support

If this project is useful to you, you can support it through [GitHub Sponsors](https://github.com/sponsors/ardakazanci) or [Buy Me a Coffee](https://buymeacoffee.com/ardakazanci). Thank you!

## License

[Apache License 2.0](LICENSE.md)

This is an independent project. It is not affiliated with or endorsed by Google.
