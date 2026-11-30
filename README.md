# FreeClient

A client-side Fabric utility mod for Minecraft Java Edition 1.21.11, intended for single-player worlds.

## Development

- Java 21
- Minecraft 1.21.11
- Fabric Loader 0.18.0+
- Fabric API 0.141.1+1.21.11
- Official Mojang mappings

Open the project in IntelliJ IDEA and use the Gradle tasks `runClient` and `build`.

The production remapped JAR is written to `build/libs/`.

## Scope

FreeClient is a conventional Fabric mod. It does not inject into the game process, load native libraries, or manipulate other processes. Features are implemented through supported client-side APIs and are intended for single-player use.
