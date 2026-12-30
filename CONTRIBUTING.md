# Contributing

Every change follows the same path: issue, pull request, merge.

## 1. Start from an issue

Look through the [open issues](https://github.com/ardakazanci/material-motion/issues) first. If yours is new, open one with the bug, feature or task form.

Claim the issue before you start, so that two people don't work on the same thing. Write one of these commands as a new comment, with nothing else in it:

| Command | What it does |
|---|---|
| `/claim` | Assigns the issue to you, if nobody has it yet |
| `/unclaim` | Gives it back, so that someone else can take it |

A thumbs up on your comment means that it worked. If you can't finish, share how far you got and use `/unclaim`.

A good issue describes the problem, where to start, and what has to be true when it is done.

## 2. Open a pull request

- Branch from `main` and name the branch after the issue, such as `feat/4-shared-axis`.
- Keep one topic per pull request and link the issue with `Closes #4`.
- Write commit messages and the pull request title as [Conventional Commits](https://www.conventionalcommits.org), such as `feat: add shared axis transitions`.

Run the checks before you push:

```bash
./gradlew build :motion:metalavaCheckCompatibilityRelease
```

If you changed the public API, update the signature file and commit it with your change:

```bash
./gradlew :motion:metalavaGenerateSignatureRelease
```

If people who use the library will notice your change, add it to the `Unreleased` section of [CHANGELOG.md](CHANGELOG.md) and link your pull request:

| Needs an entry | Doesn't need an entry |
|---|---|
| New API | CI and build changes |
| Fixes | Tests |
| Breaking changes, with what to do about them | Internal refactoring |
| | The sample app and documentation |

If you changed how a transition or a sample screen looks, record the README animations again and commit them with your change:

```bash
./gradlew :sample:testDebugUnitTest --tests '*ReadmeRecordings' -PrecordReadme
```

## 3. Merge

A pull request is merged when CI passes and the "Done when" list of its issue is covered.

## Releases

This part is for maintainers. A version on Maven Central can't be changed or removed, so the last step is done by hand.

1. Open a pull request that removes `-SNAPSHOT` from `VERSION_NAME` in `gradle.properties` and renames `Unreleased` in the changelog to the version and date, such as `## 0.1.0 - 2027-01-15`.
2. After the merge, tag that commit on `main` with the version, such as `v0.1.0`, and push the tag. The release workflow tests and signs the library, uploads it without publishing it, and drafts a GitHub Release with the notes from the changelog.
3. Check the upload under [Deployments](https://central.sonatype.com/publishing/deployments) and publish it. It can be downloaded about half an hour later.
4. Publish the drafted GitHub Release.
5. Open a pull request that sets the next `-SNAPSHOT` version and adds an empty `Unreleased` section.

## Labels

| Label | Meaning |
|---|---|
| `bug`, `enhancement`, `documentation` | The kind of work |
| `priority: P1` to `priority: P3` | P1 blocks the milestone, P2 comes next, P3 can wait |
| `scope: library`, `scope: sample`, `scope: tooling` | The part of the repository that changes |
| `roadmap` and `roadmap: …` | A planned task and its area |
| `needs confirmation` | Waiting for a reproduction or a reply |
| `waiting on upstream` | Blocked by AndroidX, Kotlin or a build tool |

Milestones show the release that an issue is planned for.
