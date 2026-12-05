## Working agreements

- Preserve local changes. Ask before running destructive Git operations. Keep unrelated refactors out of the change and add documentation files only when requested.
- Use Conventional Commits when preparing a commit message.

## Changes that cross module boundaries

- Before changing a public signature in `src/api/`, check its callers and implementations in `src/core/`, `src/shared/` and `src/platform/`.
- When moving an entrypoint or provider, update the resources that name it: SPI registrations, loader metadata, mixin and class transform configurations, and manifest entries. Keep Forge ModLauncher classes and resources under the `settingdust.preloading_tricks.forge.modlauncher` naming convention.
- Keep loader-specific behavior in the platform implementation. Preserve Cloche target names and source sets unless the task calls for a layout change.
- Before changing a public startup hook, loader bootstrap or published artifact, check the [runtime specification](docs/spec/preloading-tricks.md).

## Verification

Run the smallest Gradle task that exercises the change, using the configured `GRADLE_USER_HOME`. For a full Windows build, run `.\gradlew.bat build` from the repository root with JDK 25. For documentation-only changes, check the referenced paths, commands and implementation against the checkout.
