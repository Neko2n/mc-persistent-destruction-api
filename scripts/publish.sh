#!/usr/bin/env sh
# Tags the current commit with the version from gradle.properties and pushes it.
# Usage: ./scripts/publish.sh
set -eu

# Always run from the repo root, wherever the script is called from
cd "$(dirname "$0")/.."

# Read "version=x.y.z" from gradle.properties (strip spaces and Windows \r)
VERSION=$(grep -E '^version=' gradle.properties | head -n 1 | cut -d= -f2 | tr -d ' \r')
if [ -z "$VERSION" ]; then
    echo "error: no 'version=' found in gradle.properties" >&2
    exit 1
fi
TAG="v$VERSION"

# Only release from main
BRANCH=$(git rev-parse --abbrev-ref HEAD)
if [ "$BRANCH" != "main" ]; then
    echo "error: you are on '$BRANCH', switch to main first" >&2
    exit 1
fi

# Don't tag uncommitted work
if [ -n "$(git status --porcelain)" ]; then
    echo "error: you have uncommitted changes, commit or stash them first" >&2
    exit 1
fi

# Refuse to reuse a version that's already tagged (locally or on GitHub)
if git rev-parse -q --verify "refs/tags/$TAG" >/dev/null; then
    echo "error: tag $TAG already exists locally, bump version in gradle.properties" >&2
    exit 1
fi
if git ls-remote --exit-code --tags origin "refs/tags/$TAG" >/dev/null 2>&1; then
    echo "error: tag $TAG already exists on GitHub, bump version in gradle.properties" >&2
    exit 1
fi

echo "Releasing $TAG..."
git tag -a "$TAG" -m "Release $VERSION"
git push origin main "$TAG"
echo "Pushed $TAG. The release workflow and JitPack will pick it up from here."
