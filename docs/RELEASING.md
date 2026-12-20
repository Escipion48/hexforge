# Releasing

A release is a GitHub Release with the runnable jar (`hexforge-X.Y.Z.jar`) and its SHA-256, built by `.github/workflows/release.yml` when a `vX.Y.Z` tag is pushed. Run it with `java -jar hexforge-X.Y.Z.jar --help` (JBang catalog entry in M6).

1. Move the `## [Unreleased]` entries of `CHANGELOG.md` under a new `## [X.Y.Z] - YYYY-MM-DD` heading.
2. Set the version: `./mvnw versions:set -DnewVersion=X.Y.Z -DgenerateBackupPoms=false`.
3. Commit (`chore(release): X.Y.Z`), tag and push: `git tag vX.Y.Z && git push origin main vX.Y.Z`.
4. Set the next snapshot: `./mvnw versions:set -DnewVersion=X.Y.(Z+1)-SNAPSHOT -DgenerateBackupPoms=false`, commit `chore(release): prepare next version`.

The workflow refuses to publish when the tag and the pom version differ, when `verify` or the jar smoke test fails, or when the changelog has no section for the version.
