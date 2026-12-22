# SteroidsV2 in-game release-readiness checklist

Current branch: `codex/steroidsv2-development`

Latest verified code build: GitHub Actions [run #693](https://github.com/chetan76-dev/SteroidsV2/actions/runs/50990154945) passed on commit `3af60a26ce28976a11bb457842b038145a2fecc7`. Its `SteroidsV2-JAR` artifact is available (artifact ZIP: 437,752 bytes; SHA-256 `3d417366adbc4257c148335e2f2365a950eda85a94b509f6f2c7f4ff1983d7e1`). This digest is for GitHub's artifact ZIP, not the JAR inside it. The artifact expires 2027-03-22. The project targets Minecraft 1.8.9 / Forge `1.8.9-11.15.1.2318`; CI and the expected runtime use Java 8. A passing CI build does not confirm Minecraft startup or in-game behavior.

## Before launch

1. Create a **separate Prism Launcher instance** for testing. Do not replace the existing instance.
2. Install Minecraft 1.8.9 with Forge `1.8.9-11.15.1.2318` in that instance.
3. Set the instance Java executable to a 64-bit Java 8 runtime.
4. Download `SteroidsV2-JAR` from [Actions run #693](https://github.com/chetan76-dev/SteroidsV2/actions/runs/50990154945), extract the ZIP, and copy its SteroidsV2 JAR into the test instance's `mods` folder.
5. The test instance's config is `<Prism instance folder>/config/steroidsv2/`. If you copy existing configs into it, back up the original first. Start with a clean test config when possible.
6. Test in singleplayer or a private world where module effects can be isolated.
7. Record the commit SHA, Java/Forge versions, enabled modules, settings, and any crash report.

## Startup and Click GUI

- [ ] Launch to the main menu and enter a world; confirm no startup or first-tick crash.
- [ ] Open and close the Click GUI with its configured key and the default key.
- [ ] Visit each category and confirm registered modules appear; incomplete and blocked modules are absent.
- [ ] Confirm same-named S and A variants appear as separate entries.
- [ ] Select a module and edit Boolean, Mode, Number, and String settings where present.
- [ ] Check number controls at their lower and upper bounds.
- [ ] Search for a module, clear the search, and scroll module and setting lists.
- [ ] Change the GUI key and a module key; confirm each key action works and survives restart.
- [ ] Change a setting, save, restart, and verify it persists.
- [ ] Save and load a profile; verify the base config and other profiles stay independent.
- [ ] Toggle Theme and Notifications, then disable them; confirm their UI effects and cleanup.

## Module smoke checks

For each module, test disabled and enabled behavior, its listed conditions, settings at defaults and changed values, and cleanup after disable, disconnect, death, or world change when relevant. Exercise S and A entries separately.

- [ ] Combat: use a controlled target and inventory; check targeting/visibility/range conditions, click conditions, slot restoration, hitbox restoration, supported packet conditions, and that target filters respect Friends/Teams/Anti Bot state. Criticals S/A are deliberately absent because their implementation sent synthetic airborne position packets.
- [ ] Movement: check normal ground, air, ladder, water, web, GUI-open, opposing-key, and key-release cases. Confirm modules restore forced key and movement state.
- [ ] Player: check food, healing, armor, tool, inventory, chest, respawn, and item-use actions with and without matching items; confirm manual slot changes win and slots restore as configured.
- [ ] Render: check overlays and world visuals with debug HUD, GUI open, dimension change, entity removal, and module disable; confirm render state does not leak.
- [ ] World: check placement, mining, bridging, scaffold, manual clutch and action binds with suitable blocks/items; confirm AutoWater A is absent because only a manual clutch action was implemented; confirm temporary hotbar swaps restore.
- [ ] Misc: test local command parsing and module lookup (including explicit S/A suffix), panic behavior, friend filtering, diagnostics and server-correction display.
- [ ] Fun: check particle, kill-message, auto-run and suspect-list conditions; confirm chat output only occurs under the configured module trigger.
- [ ] Utility: verify config/profile actions, theme, search, panic key, and module key behavior.

## Report results

- [ ] For each failure, capture exact steps, expected result, observed result, settings, and crash/log output.
- [ ] Distinguish reproducible defects from missing vendor-reference behavior.
- [ ] Do not mark modules in-game verified until the corresponding checks pass.
- [ ] Keep No Slow, Ghost Hand, Reach S, Piercing S, TP Aura A, Shuffle Mode A and unavailable custom utility modules absent until reliable behavior references exist. AutoWater A is omitted because the available implementation only performs a manual action. Criticals S/A are removed because their packet spoofing conflicts with the no-bypass requirement.


## Phase 8 integration audit — automated checks completed, in-game checks pending

Verified in source and automated tests:

- Live config/profile loads synchronize GUI and module key bindings after the JSON values are applied.
- Loading the default profile validates its JSON before updating the active marker. Existing malformed config files are not overwritten by profile marker updates; a regression test covers this path (Actions #690).
- Source-wide module setting scan found Augustus Auto Block's `TicksToTryHitAfterUnblock` field is registered but never read. Its behavior remains incomplete and was not changed because this audit excludes combat changes.
- GUI/module key capture accepts mouse buttons as well as keyboard input.
- Default Coordinates, Ping and Flag Detector vertical positions are separated (coordinates lines occupy the top band; Ping starts at y=52 and Flag Detector at y=72).
- Registration/config IDs and supported setting editors retain their existing structural tests.
- GitHub Actions runs #674–#693 passed their Gradle build workflow.

Still requires a launched Minecraft 1.8.9 Forge client:

1. Launch the artifact produced from the commit under test and record Java, Forge, and commit versions. Check latest.log and crash reports.
2. Open and close the GUI with keyboard and mouse-bound GUI keys. Exercise wide, medium, and narrow scaled resolutions.
3. Navigate every category; search and clear; scroll categories/modules/settings/profiles; edit Boolean, Mode, Number and String settings; test limits.
4. Capture a keyboard and mouse key for both the GUI and a module; verify activation and Escape cancellation.
5. Create, save, switch, rename and delete a named profile. Confirm module state, settings, module keys and GUI key after each switch.
6. Exit Minecraft cleanly, relaunch, and check that the active profile and keybinds/settings restore from disk.
7. Corrupt a copy of a config file and confirm the client logs the issue without crashing or replacing unrelated settings.
8. Enable and disable one representative event/render module repeatedly, change worlds, disconnect and exit; check for lingering listeners, rendering state, stale state, or crashes.
9. Enable Coordinates, Ping and Flag Detector together and verify spacing; then test user-adjusted positions and small GUI scales.
10. Run through each registered module category in a controlled singleplayer/private world, checking conditions and cleanup. Unit tests do not establish module runtime correctness or Forge event delivery.

The 158-module inventory and source-specific settings are listed in [PHASE1_MIGRATION_BASELINE.md](PHASE1_MIGRATION_BASELINE.md). Source inspection found Augustus Auto Block's registered `TicksToTryHitAfterUnblock` setting is unused by its implementation; this combat behavior was left unchanged. The inventory is not a runtime certification. Existing user config values for HUD positions are intentionally retained, so older profiles may still contain overlapping coordinates until adjusted.

## Phase 9 runtime checks reported by the user

The user reports these checks passed in Minecraft 1.8.9 Forge 11.15.1.2318: Minecraft launch, Click GUI opening/functionality, category navigation/search, configuration saving, profile creation/switching, and settings/keybind persistence after restart.

These are recorded as user-reported runtime observations. The user did not report checking responsive layouts at different scales, GUI closing, profile rename/delete, malformed configuration behavior, mouse-button key capture, all module behaviors, module cleanup, or crash logs. Those checklist items remain unverified.


## Phase 10 Batch 1: Flag Detector timer

Flag Detector now measures correction age with a monotonic clock. Existing setting names/defaults, config keys, coordinates, text and expiration boundary are preserved. Deterministic tests simulate wall-clock jumps while monotonic elapsed time advances. GitHub Actions [run #695](https://github.com/chetan76-dev/SteroidsV2/actions/runs/50994693828) passed the Gradle build/test workflow and uploaded a JAR. This verifies the build and tests only; the updated Flag Detector was not separately exercised in Minecraft.


## Phase 10 Batch 2: Safe HUD consistency

Source review found and fixed small-viewport clipping in Coordinates, Crosshair, and ArrayList. Focused tests cover 40×30 and narrow text/row limits. Keystrokes, Ping, and Notifications were left unchanged after reviewing their existing bounds and lifecycle tests. GitHub Actions [run #698](https://github.com/chetan76-dev/SteroidsV2/actions/runs/50998131210) passed the full Gradle build/test workflow. The Batch 2 code has not been separately verified in Minecraft; post-change runtime checks at low and normal GUI scales remain pending.


## Phase 10 Batch 3: Configuration and GUI utilities

Code changes preserve existing profile/config formats and key names. Mouse and keyboard key-code round trips and live Theme accent application have focused regression tests. GitHub Actions [run #701](https://github.com/chetan76-dev/SteroidsV2/actions/runs/51002049794) passed the full `gradle build --no-daemon` workflow and uploaded `SteroidsV2-JAR` for code commit `9783489f4db356d15a0db86c57f2311c363bb77e`. The Theme setting behavior still requires in-game confirmation at the main menu after this batch.
