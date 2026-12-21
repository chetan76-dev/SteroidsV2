# SteroidsV2 in-game release-readiness checklist

Current branch: `codex/steroidsv2-development`

Last verified build: GitHub Actions run #548 passed for the current progress report; code and catalogue checks passed in runs #542–#546, and this checklist passed in #547. Run #539 produced a `SteroidsV2-JAR` artifact (394,078 bytes; SHA-256 `3b3e373a365a08d4f320ef51c0f6445d87cc8e4370ce4a2f47fff45abe09190c`) before the latest catalogue changes. CI does not confirm that Minecraft launches or that module behavior works in-game.

## Before launch

- [ ] Use a clean Minecraft 1.8.9 profile with the matching Forge version and this run's JAR.
- [ ] Back up the existing `.minecraft/steroidsv2` configuration directory before testing.
- [ ] Test in singleplayer or a private world where module effects can be isolated.
- [ ] Record the commit SHA, Java/Forge versions, enabled modules, settings, and any crash report.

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
