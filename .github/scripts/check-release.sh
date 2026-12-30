#!/usr/bin/env bash
# Checks that a tag can be released, before anything is built or uploaded.
# Usage: check-release.sh v0.1.0
set -euo pipefail

fail() {
  echo "::error::$1" >&2
  exit 1
}

version=$(sed -n 's/^VERSION_NAME=//p' gradle.properties)
[[ "$version" != *-SNAPSHOT ]] || fail "VERSION_NAME is still $version."
[[ "$1" == "v$version" ]] || fail "The tag is $1, but VERSION_NAME is $version."
git merge-base --is-ancestor HEAD origin/main || fail "The tagged commit is not on main."
"$(dirname "$0")/release-notes.sh" "$version" > /dev/null
