# Preloading Tricks: Product Requirements

Mod authors sometimes need to act while the loader is still discovering mods or preparing language support. By the time ordinary mod initialization begins, the loader has already made those decisions. Authors need an early entrypoint on the supported Fabric, Forge and NeoForge environments.

## User stories

**Participate in discovery.** A mod author can register during startup and supply a candidate path while the loader is collecting candidates. The loader must consider that path during the same startup.

**Customize setup.** An integration author can run code during language adapter setup or inspect and adjust the mod list at the mod setup hook, before the loader proceeds with that stage.

**Transform an early-loaded class.** An author can ship a transformer with the mod and apply it to a supported target even when the JVM has already loaded that class.

**Distribute Forge-specific implementations together.** An author can bundle implementations for LexForge and NeoForge and have the loader select the one marked for the running variant.

## Scope

These requirements cover developer integrations on the loader versions listed in the [README](../../README.md). Loader discovery still determines whether a supplied candidate is a valid mod.
