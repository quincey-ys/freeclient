# FreeClient

FreeClient is a client-side Fabric utility mod for Minecraft Java Edition 1.21.11, intended for single-player worlds.

## Development environment

- Java 21
- Minecraft 1.21.11
- Fabric Loader 0.18.0+
- Fabric API 0.141.1+1.21.11
- Official Mojang mappings
- Fabric Loom remap plugin

## Build

The GitHub Actions workflow builds the remapped mod and runs the unit tests on pushes and pull requests.

With Gradle 8.14.3 and JDK 21 installed locally:

```powershell
gradle --no-daemon clean build
gradle runClient
```

The production remapped JAR is written to `build/libs/`. The development JAR carries the `-dev` classifier.

## Current foundation

- Client-only Fabric entry point.
- Client tick event registration.
- Typed, thread-safe event bus with removable subscriptions and listener failure isolation.
- Client task scheduler with FIFO execution, cross-thread submission, per-tick work limits, and task failure isolation.
- HUD rendering registration manager built on Fabric's `HudElementRegistry`, with duplicate-safe layer IDs and explicit removal.
- Module categories and a duplicate-safe module registry.
- Single-player-only Auto Sprint module, registered disabled by default.
- Enable/disable lifecycle for modules.
- Typed Boolean, numeric, and mode settings.
- Module keybinds with edge-triggered keyboard polling (no repeat while held).
- JSON configuration at `config/freeclient.json`, including enabled states, keybinds, and settings.
- Atomic config replacement to reduce the chance of a partially written file.
- Settings can be registered and retrieved by modules.
- Runtime tick failures are isolated to the failing module, which is disabled without interrupting other modules.
- JUnit 5 coverage for typed settings, event dispatch and subscriptions, scheduler ordering and limits, config persistence and per-module restore isolation, module lifecycle transitions and callback failures, keycode validation, setting registration, key press edge tracking, duplicate module registration, and module failure isolation.

Modules are registered disabled by default. Gameplay automation is restricted to an active integrated single-player world, with safe state handling.

## Project scope

FreeClient is a conventional Fabric mod. It does not inject into the game process, load native libraries, or manipulate other processes. Features use supported client-side APIs and are intended for single-player use.
