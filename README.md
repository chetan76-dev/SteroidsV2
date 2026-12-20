# SteroidsV2 — Minecraft 1.8.9 Forge foundation

This is the SteroidsV2 source project for Minecraft 1.8.9. It is a normal client-side Forge mod project; it is not an injector or DLL.

## Included

- Forge 1.8.9 client entry point and bootstrap
- Module categories and source tags: S (Slinky catalogue), A (Augustus catalogue), V (Vape catalogue), CUSTOM
- A visible catalogue of the module selections discussed for SteroidsV2
- Independent Velocity S and Velocity A catalogue entries
- Red-accent rounded GUI with category navigation and mouse-wheel scrolling
- Module base class, duplicate protection, lifecycle hooks and tick dispatch
- Boolean, bounded number and mode setting types
- JSON configuration persistence in `.minecraft/config/steroidsv2/config.json`
- Right Shift opens the GUI

## Important status note

The entries shown in the GUI are **catalogue placeholders**, not working gameplay modules. Their source tags describe the requested catalogue/provenance only; no code has been copied from Slinky, Augustus, or Vape. Clicking categories does not enable placeholders. Each feature must be implemented and tested separately. This archive is source code, not a compiled `.jar`.

## Build requirements

- 64-bit Java 8 JDK
- A compatible legacy Gradle 2.x installation (Gradle 2.14.1 is a commonly used pairing for ForgeGradle 2.1)
- Network access to the Forge Maven repositories for dependency resolution

ForgeGradle 2.1 is obsolete and may fail on modern Java or Gradle versions. Use Java 8 for this legacy build.

## Build

Open PowerShell in this folder and run:

```powershell
gradle setupDecompWorkspace
gradle build
```

If successful, the output should be under `build/libs/`. Do not rename this source ZIP to `.jar`; Forge cannot load a source ZIP.

## Install and test

1. Install Minecraft Forge 1.8.9 (build 11.15.1.2318).
2. Copy the compiled `SteroidsV2-0.1.0.jar` from `build/libs/` into `.minecraft/mods/`.
3. Launch the Forge 1.8.9 profile.
4. Press Right Shift to open the catalogue GUI.
5. If startup fails, share the complete `latest.log` or crash report for diagnosis.
