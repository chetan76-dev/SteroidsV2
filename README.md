# SteroidsV2 — Minecraft 1.8.9 Forge client

SteroidsV2 is a client-side Forge mod for Minecraft 1.8.9. The project uses the existing module framework, settings system, JSON configuration, customizable keybinds and red-accent rounded Click GUI.

## Current project state

The source tree contains substantial module implementations across combat, movement, player, render, world and miscellaneous categories. S and A are independent source tags, and variants are registered separately where both implementations exist. The source tags describe the requested variant; they do not mean code was copied from Slinky or Augustus.

Modules that still lack an implementation are omitted from the active GUI catalogue. See [PROGRESS.md](PROGRESS.md) for the audited list, remaining work and verification status. A successful build verifies compilation and JAR packaging; it does not verify every module in a running Minecraft client.

## Build requirements

- 64-bit Java 8 JDK
- Gradle 2.14.1, compatible with ForgeGradle 2.1
- Network access to the Forge Maven repositories for dependency resolution

ForgeGradle 2.1 is obsolete and may fail on newer Java or Gradle versions. Use Java 8 for this legacy build.

## Build

Run from the repository folder:

```sh
gradle build --no-daemon
```

GitHub Actions uses Java 8 and Gradle 2.14.1 for pushes, pull requests and manual runs. A successful JAR build is placed under `build/libs/`.

## Install and test

1. Install Minecraft Forge 1.8.9 (build 11.15.1.2318).
2. Copy the built `SteroidsV2-0.1.0.jar` from `build/libs/` into `.minecraft/mods/`.
3. Launch the Forge 1.8.9 profile and press Right Shift to open the GUI.
4. Verify module behavior in a controlled single-player world before relying on a feature.
5. Share `latest.log` or the crash report if startup fails.
