#!/usr/bin/env bash
# Prints the notes of one version from CHANGELOG.md, and fails if there are none.
# Usage: release-notes.sh 0.1.0
set -euo pipefail

notes=$(awk -v version="$1" '/^## / { found = ($2 == version); next } found' CHANGELOG.md)
if [[ -z "${notes//[[:space:]]/}" ]]; then
  echo "::error file=CHANGELOG.md::There are no notes for $1." >&2
  exit 1
fi
echo "$notes"
