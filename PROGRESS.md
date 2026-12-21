# SteroidsV2 development progress

Audit baseline: `main` at `4a817432af034c0c84ecdb88c8a39955b67fe03f` (2026-12-21). The audit covered all 145 tracked files, including all 126 Java files in the module package at that revision, the complete registration catalogue, settings, GUI, configuration, bootstrap, packet hook and CI.

## Implemented in source; not individually runtime-verified

- Forge 1.8.9 bootstrap, module registry/lifecycle, tick dispatch, keybinds and packet hook.
- Shared Boolean, bounded Number, Mode and String settings; JSON configuration and profiles.
- Red-accent rounded Click GUI with categories, search, settings controls, scrolling, string editing and GUI/module key capture.
- Implementations are present across combat, movement, player, render, world, miscellaneous and fun categories. Examples include S/A Aim Assist, AutoClicker, AutoBlock, Velocity, Backtrack, AutoRod and AutoHeal; movement input, sprint and traversal; inventory management; ESP and overlays; and world interaction.
- S and A remain independent source identifiers and separate module instances where both variants are implemented.
- Removed anonymous no-op catalogue registrations and the empty No Slow class. Missing implementations are now omitted from the active GUI catalogue instead of presenting toggleable fake modules.
- Updated the README to describe current project state and the CI build.

A successful compile does not establish that every listed module behaves correctly in-game. No module is marked fully complete until its behavior has been individually verified.

## Incomplete modules, currently omitted from the GUI

- Combat: Reach (S), Piercing (S), TP Aura (A).
- Movement: No Slow (S/A).
- World: Ghost Hand (S).
- Fun: Shuffle Mode (A).
- Utility: Alt Manager (CUSTOM), Keybind Manager (CUSTOM), Module Settings (CUSTOM), GUI Settings (CUSTOM), Notifications Settings (CUSTOM), Friends Manager (CUSTOM), Account Settings (CUSTOM).

These are deliberately not registered as no-op modules. Their exact behavior/settings need reliable references before implementation; behavior must not be inferred from names.

## Verification and blockers

- GitHub Actions run #471 completed successfully for `b275a531681ef3ca72e1efee9f7024b744aec55c`. It built and packaged the Forge mod with Java 8 and Gradle 2.14.1 after removing placeholder registrations and deleting No Slow.
- A fresh run is queued for the README update at `1c65c21059107f3c3889783c60c9848236a3a2ee`; this report should be updated after checking its result.
- No in-game runtime tests have run.
- The Slinky and Augustus JARs named in the chat are local Downloads files and cannot be read through the GitHub connector. Exact source settings/defaults and parity remain blocked on access to those references.
- No cloud coding workspace is attached to this session. Local command startup fails before command execution with `CreateProcessSecurityEnvironment failed (HRESULT = 0x80070005)`. Windows reports this HRESULT as access denied; it is a Codex host process-launch security failure, not a Gradle error. The host needs its process security environment/token creation permissions repaired. GitHub branch edits and Actions builds remain available through the connector.
