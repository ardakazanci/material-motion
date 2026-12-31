# Changelog

Changes that matter to people who use the library. The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## Unreleased

## 0.1.0 - 2026-12-30

### Added

- `rememberMaterialMotion()` returns a `MaterialMotion`, which creates transitions with the motion scheme of the current theme. ([#19](https://github.com/ardakazanci/material-motion/pull/19))
- `fadeThrough()` for content without a strong relationship, such as the destinations of a navigation bar. ([#20](https://github.com/ardakazanci/material-motion/pull/20))
- `sharedAxisX()`, `sharedAxisY()` and `sharedAxisZ()` for content with a spatial relationship, such as the steps of an onboarding flow. `sharedAxisX()` is mirrored in right-to-left layouts. ([#21](https://github.com/ardakazanci/material-motion/pull/21))
- `fadeEnter()` and `fadeExit()` for a single element that enters or exits within the screen, such as a floating action button. ([#23](https://github.com/ardakazanci/material-motion/pull/23))
