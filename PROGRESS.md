# SteroidsV2 development progress

Audit baseline: `main` at `4a817432af034c0c84ecdb88c8a39955b67fe03f` (2026-12-21). The audit covered all 145 tracked files, including all 126 Java files in the module package at that revision, the complete registration catalogue, settings, GUI, configuration, bootstrap, packet hook and CI.

## Implemented in source; not individually runtime-verified

- Forge 1.8.9 bootstrap, module registry/lifecycle, tick dispatch, keybinds and packet hook.
- Shared Boolean, bounded Number, Mode and String settings; JSON configuration and profiles.
- Red-accent rounded Click GUI with categories, search, settings controls, scrolling, string editing and GUI/module key capture.
- Implementations are present across combat, movement, player, render, world, miscellaneous and fun categories. Examples include S/A Aim Assist, AutoClicker, AutoBlock, Velocity, Backtrack, AutoRod and AutoHeal; movement input, sprint and traversal; inventory management; ESP and overlays; and world interaction.
- S and A remain independent source identifiers and separate module instances where both variants are implemented.
- Static audit of the development branch found 116 concrete ClientModule subclasses, all referenced by the catalogue and with lifecycle, tick, action or event hooks; this is source inspection, not runtime verification.
- Removed anonymous no-op catalogue registrations and the empty No Slow class. Missing implementations are now omitted from the active GUI catalogue instead of presenting toggleable fake modules.
- Fixed outbound packet-delay scheduling so delayed writes remain ordered and are failed cleanly if the channel disconnects.
- Updated the README to describe current project state and the CI build.
- Number settings now reject non-finite bounds/steps and snap with decimal arithmetic to avoid floating-point noise in displayed values.
- Config saves now serialize to a temporary sibling file and replace the active JSON only after the write closes; profile-copy behavior is unchanged.

A successful compile does not establish that every listed module behaves correctly in-game. No module is marked fully complete until its behavior has been individually verified.

## Incomplete modules, currently omitted from the GUI

- Combat: Reach (S), Piercing (S), TP Aura (A).
- Movement: No Slow (S/A).
- World: Ghost Hand (S).
- Fun: Shuffle Mode (A).
- Utility: Alt Manager (CUSTOM), Keybind Manager (CUSTOM), Module Settings (CUSTOM), GUI Settings (CUSTOM), Notifications Settings (CUSTOM), Friends Manager (CUSTOM), Account Settings (CUSTOM).

These are deliberately not registered as no-op modules. Their exact behavior/settings need reliable references before implementation; behavior must not be inferred from names.

## Review findings and No Slow investigation

- No Slow cannot use the later Forge `InputUpdateEvent` hook on Forge 1.8.9. Vanilla 1.8.9 applies item-use movement slowdown inside `EntityPlayerSP.onLivingUpdate`, after movement input is updated. A coremod/ASM transformer could intercept that path, but it is invasive, can conflict with other transformers, and does not establish Slinky or Augustus settings/behavior. No such transformer was added without a reliable source reference and verification path.
- Fixed weapon scoring to read each candidate stack's actual `generic.attackDamage` modifiers and apply modifier operations in vanilla order. This removes name-based axe estimates and supports stack-specific/modded attributes. Sharpness now uses the vanilla 1.8.x `1.25 × level` formula, matching Auto Weapon. GitHub Actions runs #492 and #495 succeeded for scoring and formula changes. Added JUnit coverage for empty, additive, base-multiplier and combined attack attributes; runs #496 and #497 succeeded including that test. In-game selection behavior is still unverified.
- Removed the No Fall S/A catalogue entries and packet-sending implementation after user approval; catalogue tests assert both variants remain absent. No other registrations were altered. Other reviewed combat settings are exposed through shared settings controls in source, but module behavior still needs in-game verification. Missing source-specific controls cannot be reconstructed from module names.
- Catalogue tests now validate that registered modules have unique source/name ids and each registered setting uses one of the setting types editable by the Click GUI. This checks settings are exposed in the shared GUI, not that each gameplay condition behaves correctly at runtime.
- Null Move no longer resolves movement during LivingUpdateEvent. Forge 1.8.9 source shows that event is posted from EntityLivingBase.onUpdate before EntityPlayerSP later calls movementInput.updatePlayerMoveState, which overwrote the old adjustment. It now resolves physical opposing-key states in Forge KeyInputEvent/MouseInputEvent handlers, which Minecraft dispatches in runTick before the later client tick; pair resolution has JUnit coverage. Actions #517 succeeded for the regression tests; runs #518 and #519 succeeded for the follow-up progress updates. In-game input behavior remains unverified.

## Verification and blockers

- GitHub Actions run #471 succeeded for `b275a531681ef3ca72e1efee9f7024b744aec55c` after placeholder cleanup and No Slow removal.
- GitHub Actions run #475 succeeded for `d6800d12adcb3c586a5d28f6177ca239c7c01ea0`, compiling the ordered outbound-delay queue change.
- GitHub Actions run #479 succeeded for `6fb52e97ae30e008ea23a4f95d9a420c79382936`, building and running JUnit tests for settings, separate S/A variants and omitted incomplete modules.
- GitHub Actions run #480 succeeded for the earlier progress report update.
- GitHub Actions run #484 compiled the finite-number validation.
- Run #485 caught a missing JUnit static import in the new edge-case test; that import was added, and run #486 succeeded with the full build and unit tests.
- GitHub Actions run #487 succeeded for the prior report update.
- GitHub Actions run #489 succeeded for commit `7018c3e02072d9b9f7bac629023b2e12d9903ac6`.
- The Forge 1.8.9 API class index has no `InputUpdateEvent`, confirming that event is unavailable on this target.
- Added a JUnit test source set to the Java 8 / Gradle 2.14.1 build. No in-game runtime tests have run.
- The Slinky and Augustus JARs named in the chat are local Downloads files and cannot be read through the GitHub connector. Exact source settings/defaults and parity remain blocked on access to those references.
- No cloud coding workspace is attached to this session. Local command startup fails before command execution with `CreateProcessSecurityEnvironment failed (HRESULT = 0x80070005)`. Windows reports this HRESULT as access denied; it is a Codex host process-launch security failure, not a Gradle error. The host needs its process security environment/token creation permissions repaired. GitHub branch edits and Actions builds remain available through the connector.

- GitHub Actions run #490 succeeded for commit `b20feb0ae03d04e2c0af995fe19df3680dd25fdf`.
- GitHub Actions run #492 succeeded for weapon scoring commit `a78128bef4982b58075e5e6b4011fa9c8a9aef1f`.

- GitHub Actions run #494 succeeded for progress commit `53742f6307b9bf13a042f349b9da4976000fe99d`.
- GitHub Actions run #495 succeeded for the vanilla Sharpness formula fix; #496 for extraction of the attribute scorer; and #497 for its new JUnit tests.
- GitHub Actions run #500 succeeded for this report update; #501 succeeded for temporary-file config saves; and #502 succeeded for the config save/load JUnit test.

- GitHub Actions runs #504, #505 and #506 succeeded for No Fall catalogue removal, catalogue assertions and implementation deletion.
- GitHub Actions run #507 succeeded for catalogue id and setting editor coverage tests.
- GitHub Actions run #508 succeeded for config replacement regression tests; #509 succeeded for the test cleanup commit.


- GitHub Actions run #510 succeeded for the No Fall catalogue test.
- GitHub Actions runs #511 and #512 succeeded for the Augustus Auto Block remapped use-item key fix and cleanup; #513 succeeded for the key-binding regression test.
- GitHub Actions runs #514 and #515 succeeded for the Anti Fireball delay semantics fix and its regression tests.
- Null Move timing is now source-established: Forge posts LivingUpdateEvent from EntityLivingBase.onUpdate, while EntityPlayerSP invokes movementInput.updatePlayerMoveState later in onLivingUpdate. Forge KeyInputEvent and MouseInputEvent are fired while Minecraft processes input in runTick. The handler was moved to those input events and pair resolution received a unit test; GitHub Actions run #517 succeeded.
- Combat source audit reviewed each registered S/A implementation’s settings, tick/packet/event entry points and state cleanup. Remapped attack/use bindings were a concrete cross-module condition bug: Auto Block S, Knockback Delay S, Anti Fireball A and Velocity S checked raw mouse buttons. They now use Minecraft KeyBinding state, with helper coverage. Build runs #521–#525 exposed a missing Mouse import needed only for Auto Block’s physical-input restoration; that import was restored, and #526 passed the complete build and JUnit suite. These modules remain in-game-unverified. This audit did not establish source parity where the vendor JARs remain unavailable.

- GitHub Actions run #520 succeeded for the configured-input helper. Runs #521–#525 failed on a compile error caused by removing Auto Block's mouse import while its cleanup still reads the physical mouse state. The import was restored; run #526 succeeded with the full build and tests.
- Movement source review continued through Fast Ladder, Keep Sprint, No Jump Delay, Inv Walk, Sprint, Speed, Step, Safe Walk, Strafe and Fast Accel. These implementations are source-reviewed but not individually verified in-game. No Slow remains blocked.

- GitHub Actions runs #527 and #528 succeeded for the report update and AutoRod configured attack-binding change. Runs #529 and #530 succeeded for Auto Tool and Fast Use configured-input changes; the shared KeyBinding state regression test remains part of the full suite.
- Continued source review into Player (Auto Eat, Auto Ender Pearl, Auto Tool, Fast Use) and Render (Player ESP, Item ESP, Chams, Free Look, Trajectories, Name Tags, Block ESP, Chest ESP). No source-certain fixes beyond the input-binding condition were established in this pass. Render behavior and all listed modules remain in-game-unverified; broader Player/Render/World/Misc/Utility audit remains in progress.

- GitHub Actions runs #532–#534 succeeded for Fast Place, Fast Mine and No Place Delay configured-binding fixes. Run #535 succeeded with the added keyboard and mouse KeyBinding state tests.
- Individual source review continued through the registered movement implementations (Auto Jump, Instant Stop, Sneak, No Web, Auto Walk, Long Jump, High Jump, Jesus and Parkour); registered render implementations (Anti Invisibles, FullBright, Crosshair, Keystrokes, Coordinates, ArrayList, Ping, Scoreboard, Tab List, Ambiance, Anti Blind, Anti Debuff, Indicators, Mod Overlay, No Hurt Cam and GUI, plus ESP/Chams/Free Look/Trajectories/Name Tags); World (Fast Place, Fast Mine, Bridge Assist, Clutch, No Place Delay, No Mining Trace, Scaffold, Silent Lava and Placer); and Fun (Kill Effects, Kill Message, Auto Jump and Run, Murderer Finder). The review found the same hard-coded mouse condition in Fast Place, Fast Mine and No Place Delay; those now use configured bindings. Source review is not in-game verification.
- Misc and implemented Utility source review is complete for this pass. Command Prefix, both Debug source entries, Panic/Panic Key, Flag Detector, Friend Finder, Friends, Client Settings shortcut, Notifications, Config Manager, Profiles, Theme/Colors, Search Modules, and Save/Load were checked for settings, event/lifecycle use and config behavior. No additional source-supported functional bug was established. Missing Utility modules and vendor-specific source parity remain blocked as described above.

- Final cross-category review checked the active catalogue IDs, per-module setting names/types, GUI editors, shared input-binding use, lifecycle/config interactions, and the profile/config paths. The catalogue test covers unique source/name IDs, unique setting names and a supported GUI editor for each registered setting. Config tests now cover all four setting types, profile save/load, and independent same-name S/A setting round trips. Runs #537 and #538 passed the profile/source-variant and all-setting-type tests. These are unit/build checks; in-game behavior remains unverified.
- Current reference-blocked omissions: Combat Reach (S), Piercing (S), TP Aura (A); Movement No Slow (S/A); World Ghost Hand (S); Fun Shuffle Mode (A); Utility Alt Manager, Keybind Manager, Module Settings, GUI Settings, Friends Manager, Notifications Settings and Account Settings (CUSTOM). They remain absent because reliable behavior/settings or references are unavailable. Vendor JAR parity is blocked on secure access to those local files. AutoWater (A) is also absent: the existing Clutch implementation is manually triggered and does not establish an automatic-water behavior. Catalogue test asserts this omission.


## Latest release-readiness pass

- Reopened both release documents and cross-checked their module omissions against the active catalogue. AutoWater (A) was removed from the incomplete list as though merely blocked; its catalogue registration was explicitly removed because the available Clutch implementation requires manual activation and cannot support a claim of automatic water placement. Catalogue regression commit `24de10f17a5c5e9f379861254d921b71ce1c01d9` passed GitHub Actions run #543.
- Criticals S/A were already absent from the catalogue but their orphan implementation emitted two synthetic airborne position packets before attacks. Removed that implementation and extended the catalogue regression test to ensure neither source variant returns. The resulting test commit is `ad2dbb42e4b5700a09bd3eeec529482c9508838e`; run #545 passed for its catalogue assertion and run #546 passed for deletion/build.
- Incomplete and blocked modules remain explicitly absent, not complete. No reference-dependent behavior was guessed. Existing implementations have source-level review and unit/build coverage, but remain in-game-unverified until the planned Minecraft 1.8.9 launch.
- Updated [RELEASE_READINESS.md](RELEASE_READINESS.md) to avoid testing omitted AutoWater/Criticals behavior and to clarify current run status and blocked omissions. Runs #547 and #548 passed for the checklist and progress report.

- Current pass CI: runs #542–#548 all passed. Run #542 removed AutoWater A, #543 covered its omission test, #544 removed Criticals S/A registrations, #545 covered the absence regression test, #546 removed the orphan implementation, and #547–#548 built the updated release documents.

## Phase 1 baseline and compatibility work

- Added [PHASE1_MIGRATION_BASELINE.md](PHASE1_MIGRATION_BASELINE.md), an inventory of 158 current module instances (153 catalogue-dispatched plus five direct registrations), source-qualified config keys, implementation classes, setting names/defaults/ranges/modes, JSON layout, and Click GUI/lifecycle compatibility requirements. The inventory describes current SteroidsV2 code only; shared implementation classes across S/A are explicitly called out and do not claim vendor parity.
- Added `CatalogueCompatibilityTest` to instantiate every registered module, verify every source-qualified module config key and setting key exists, and round-trip all registered setting types and module key codes through the current JSON configuration.
- Added `ModuleLifecycleTest` for the module-owned cleanup-hook contract. Forge EventBus dispatch itself was not exercised because this legacy test setup throws a ClassCastException while dispatching the probe event; no runtime event code was changed.
- GitHub Actions run #559 passed the complete build and test suite, including both new tests. Earlier runs #551–#555 failed compiling the test’s use of a Gson API unavailable in the bundled Gson; #556 fixed compilation but exposed the test-harness event dispatch issue; #557–#558 covered attempts to isolate that test. The final #559 test avoids global Forge EventBus dispatch and verifies disable cleanup hooks.
- No module implementations or catalogue registrations were removed, renamed, or replaced.

## Release readiness

- Build and JUnit suite passed in GitHub Actions run #539 for commit `6cb64309ed67f3c29a022e1fb8488a558d0a2b88`. The run produced the `SteroidsV2-JAR` artifact (394,078 bytes; SHA-256 `3b3e373a365a08d4f320ef51c0f6445d87cc8e4370ce4a2f47fff45abe09190c`). No Minecraft in-game launch or module runtime test has yet been performed.
- Added [RELEASE_READINESS.md](RELEASE_READINESS.md), a controlled-world checklist for startup, GUI/settings/keybinds, persistence, and module smoke tests across all categories. Its checks are pending in-game execution.


## Phase 2: Core Module API compatibility layer

- Added stable `ModuleDescriptor` metadata and `ModuleFactory`, plus `ModuleContext` access to the manager, Minecraft client and lifecycle subscription scope.
- Added `ModuleManager.register(ModuleDescriptor)` with duplicate source/name rejection before factory invocation, null/metadata validation, one-instance registration protection, and descriptor lookup. Existing `register(ClientModule)` remains supported as a compatibility adapter. The active catalogue and individual module classes were not changed.
- Preserved the existing source enum exactly: `S`, `A`, `V`, and `CUSTOM`. `V` was already a valid enum member and appears in existing catalogue source selection; a regression test covers descriptor creation and the unchanged `name@V` config ID.
- Added lifecycle-scoped Forge event subscriptions. A scope rejects inactive and duplicate listener subscriptions, closes idempotently, cleans up in reverse registration order, attempts every cleanup if one fails, and attempts rollback if registration itself throws. Descriptor-created modules activate the scope before `onEnable` and close it after `onDisable`; enable failures trigger disable cleanup and scope closure.
- Added `ClientModule.getModuleId()`, which preserves the exact historical `name@SOURCE` key. Config save and load now use that accessor without changing JSON structure. Existing Click GUI and setting accessors remain unchanged.
- Regression coverage now includes factory invocation/context, descriptor registration, duplicate ID rejection before factory execution, reused-instance rejection, metadata mismatch, V provenance, idempotent scope close, reactivation, failed cleanup continuation and partial registration rollback.
- No module classes or catalogue registrations were migrated. Existing modules that call Forge event registration directly continue to do so. Lifecycle-scoped subscription ownership is available to descriptor-created modules, but only modules that explicitly adopt `ModuleContext.getSubscriptions()` will use it; migrating them is outside this phase.
- GitHub Actions run #578 succeeded for the Phase 2 implementation commit `08809583bbb5c1c3081d615c8cf5eaf991b6aa81` (build job and artifact upload passed). No local Gradle result is claimed because the local process launch remains blocked by the previously documented CreateProcessSecurityEnvironment (0x80070005) host failure.


## Phase 3: Lifecycle-scoped event migration

- Audited all 128 Java files under the module package on this branch. The initial scan found 42 module classes that registered/unregistered themselves directly with Forge's event bus. Their handlers covered overlay/render, tick/input, packet, attack, client message, and other Forge events. The API's own direct EventBus calls remain only in `ClientModule`'s legacy fallback and `ModuleSubscriptionScope`.
- Chose `NotificationsModule` as the migration test because its two event handlers are self-contained and it has no gameplay state restoration to complicate the first pass. It now uses the shared registration helpers. Added a lifecycle regression that checks subscription activation, disable cleanup, idempotent close, and re-enable against an injected recording registrar.
- Added `ClientModule.registerEventListener` / `unregisterEventListener` compatibility helpers. Manager-created modules route through their lifecycle scope; directly constructed modules without a context retain the previous Forge EventBus behavior. The single-listener unsubscribe operation removes its scope handle idempotently; module disable cleanup still runs before the scope's final close.
- Migrated all 42 event-registering modules in incremental batches. Changes only transfer listener registration ownership; their event handlers, settings, source IDs, and other cleanup operations were preserved. The S, A, V, and CUSTOM identities and existing registrations were not changed.
- Actions runs #581, #588, #596, #601, #606, #613, #619 and #624 all passed the full Gradle `build` task, including `test`, and uploaded the JAR artifact. Run #581 covered the Notifications lifecycle test; later runs covered the helper and incremental module batches. The final code batch passed in run #624.
- Static scan after migration found no direct event-bus calls in module classes except the compatibility fallback in `ClientModule` and the implementation in `ModuleSubscriptionScope`. Forge listener delivery and in-game overlay/input behavior remain unverified in a launched Minecraft client.


## Phase 4: Lifecycle integration audit

- Audited the Phase 2 manager/context/scope code, Phase 3 event migrations, registered module settings, Click GUI accessors, and JSON configuration keys. Module registration still routes the active catalogue through the compatibility adapter, so registered modules receive contexts without changing catalogue IDs or the GUI-facing `ClientModule` getters. Existing settings and the serialized `name@SOURCE` keys are unchanged; the existing catalogue/config round-trip tests cover them.
- Added automated lifecycle coverage through `ClientModule.setEnabled()` using an injected recording registrar. Tests verify scope activation on enable, cleanup and inactive state on disable, successful re-enable, and cleanup/recovery after a failing `onEnable`.
- Tried an additional JUnit probe with a real `@SubscribeEvent` listener receiving `ModuleToggleEvent`. GitHub Actions #628 failed at dispatch with `ClassCastException` in the test harness. The failure reproduces the Forge EventBus limitation recorded during Phase 1. This does not establish an in-game event-delivery failure, so no production dispatch changes were made. Real Forge event delivery still requires Minecraft/Forge launch verification.
- GitHub Actions runs #629 and #630 passed the Gradle `test` and `build` tasks after replacing the unsupported real-listener probe with injected registrar coverage. The tests confirm actual module enable/disable/re-enable orchestration and cleanup, but do not claim annotated Forge subscriber delivery.
- The remote development branch was at `619ab5688ba46fdc5c08934d265776b73d4e596f` at audit start. The local working tree could not be inspected because host process startup fails with CreateProcessSecurityEnvironment (HRESULT 0x80070005); no local state is inferred. Source changes were validated on a temporary branch before being fast-forwarded to the development branch.
- No Minecraft client was launched. In-game Click GUI rendering, configuration behavior during a live session, and delivery of Forge render/input/packet events remain unverified.


## Phase 6: Configuration manager and module-quality audit

### Configuration audit

- Forge passes `FMLPreInitializationEvent.getModConfigurationDirectory()` to the client. SteroidsV2 stores the main profile at `<Forge config directory>/steroidsv2/config.json` (normally `.minecraft/config/steroidsv2/config.json`).
- `ClientCore.initialize()` loads configuration before registering module bindings. The JSON records the historical source-qualified module ID (`name@SOURCE`), `enabled`, module `keyCode`, settings keyed by their existing setting names, and `guiKeyCode`. GUI/module key changes and module toggles save; module keybind polling saves after actions/toggles. The existing GUI setting editors save their changes. A restart reloads the main JSON.
- The old manager supported named save/load snapshots only; it did not list, rename, delete or remember an active profile, and autosaves always targeted `config.json`. Named profiles now live in `profiles/<name>.json`; the main legacy file remains the default profile and contains an additive `activeProfile` marker. Named profile autosaves update their own file and marker; restart loads the selected profile. Existing module IDs, setting keys and field meanings remain unchanged.
- Added profile listing, create, save, load, rename and delete APIs, profile-name validation, default-profile handling and an in-GUI modal with a clipped list and shared computed control geometry. The prior `Profiles` action module now routes its default Save operation to the default config path.
- Corrupt JSON leaves runtime values untouched. Invalid individual settings/keys are skipped without preventing valid sibling module values from loading. Saves continue to use a temporary sibling file and atomic replacement.
- Theme accent mode is stored as a normal setting. The accent is applied at startup when Theme is enabled; disabling Theme intentionally restores red. This phase does not change that module-state behavior.

### Module quality status

- Rechecked the active catalogue and prior per-category source audit. The active registrations resolve to concrete module classes; there are no known anonymous no-op registrations. Known incomplete/reference-dependent modules remain omitted from the active GUI, as listed above.
- **Complete and functional:** no registered gameplay module is labelled in-game complete, because no Minecraft 1.8.9 Forge launch has been performed. The configuration/profile lifecycle is source implemented and covered by persistence tests, but the new GUI modal itself also remains in-game unverified.
- **Partially implemented / parity unverified:** vendor-labelled S/A ports remain source implementations, but exact vendor parity cannot be confirmed without the original source archives. Existing source audits document the settings/event paths; not all settings have independent behavior-level tests.
- **Placeholder or nonfunctional:** none known among active registrations. Incomplete modules are omitted rather than exposed as fake toggles.
- **Broken:** this pass found that the legacy Profiles action module attempted to save the reserved `default` profile through the named-profile API. It now calls the regular config save. No other source-supported setting-to-behavior defect was confirmed in the limited module recheck.
- **Still in-game-unverified:** every registered module’s actual behavior, conditional settings visibility, Forge event delivery, profile modal interaction, and restart persistence in a launched client. Config unit tests do not establish those runtime properties.
- Safe client-side audit candidates for a following pass are cosmetic overlays (Coordinates, Ping, ArrayList, Keystrokes, Crosshair) and utility presentation (Theme, Notifications). No gameplay module was modified here.

### Verification

- Added tests for create/rename/delete, active profile restoration after constructing a fresh manager, default profile restoration, GUI key persistence, malformed JSON preservation, invalid individual setting isolation and profile layout bounds.
- GitHub Actions run #650 succeeded for the Gradle `build` task, including the JUnit suite, and uploaded the JAR artifact. The branch commit verified by #650 was `58b734692bdea6a2fec569267984c6cb49413d75`.
- In-game profile creation, profile autosave across an actual Minecraft restart, and all module behavior remain unverified.


## Phase 7: Safe display-module quality pass

- **Coordinates:** Confirmed all three Boolean settings gate their corresponding details and the listener unregisters on disable. Replaced the long single-line HUD string with compact coordinate, facing, dimension and portal lines. Extracted a pure formatter and tested negative coordinate flooring, Nether/Overworld conversion and option gating. No settings or config keys changed.
- **Crosshair:** Confirmed Size, Gap, Thickness and Color all feed the four rendered arms and listener cleanup is present. Extracted the existing arm-bound calculation into a pure geometry helper without changing settings or draw semantics. Added tests for configured extents, gap and size/thickness changes.
- **Keystrokes:** Confirmed Scale and all five configured movement/jump bindings affect the display and listener cleanup is present. Added viewport-aware sizing so Scale reduces only as needed to keep the board on small scaled resolutions. Tests cover scale behavior and bounds.
- **Notifications:** Confirmed Duration controls notice lifetime and disable clears the queue. Replaced wall-clock timing with monotonic elapsed time, capped pending notices at six, trimmed text to the available width and limited drawing to visible rows. Tests cover expiry, capacity and cleanup.
- **Ping:** Confirmed label, unit, warning marker/threshold, and X/Y settings affect the display; listener cleanup is present. Text is trimmed to the scaled viewport and configured positions are clamped after text measurement. Added placement tests.
- Added a config round-trip test that sets every setting and keybind on Coordinates, Crosshair, Keystrokes, Notifications and Ping, reloads into fresh module instances and compares serialized values. Existing configuration IDs and setting names/defaults/ranges are preserved.
- GitHub Actions runs #654 (Coordinates), #657 (Crosshair), #661 (Keystrokes), #664 (Notifications) and #670 (Ping plus full five-module config round trip) passed Gradle build and tests. Runs #660 and #669 exposed incorrect test expectations only; those assertions were corrected and their succeeding runs are listed above.
- No Minecraft 1.8.9 Forge client was launched. HUD placement, appearance, event delivery and persistence in-game remain unverified.


## Phase 8: Full client integration audit

- Audited the current branch at `e4ddaaf48e95ccb73b948289a4af3149eda54f99` and the current active catalogue against the source-qualified 158-entry inventory in [PHASE1_MIGRATION_BASELINE.md](PHASE1_MIGRATION_BASELINE.md). The catalogue remains partitioned by source identity; this is a registration/configuration inventory, not a claim that all 158 module behaviors have been exercised in Minecraft.
- **GUI source checks:** the Click GUI uses one computed `ClickGuiLayout` for wide/medium/narrow bounds, row hit testing, clipping, and scroll areas. Category selection, search, module toggle, setting edits, GUI-key capture, module-key capture, and profile actions are connected in source. Layout tests exercise screen-size modes and geometry. No Forge client was launched, so opening/closing, visual clipping, mouse feel, and real settings interaction remain unverified.
- **Configuration source checks:** default config is under the Forge config directory at `steroidsv2/config.json`; named profiles are under `steroidsv2/profiles/<name>.json`. JSON includes the historic `name@SOURCE` module ID, enabled state, module keyCode, setting values, and GUI keyCode. Persistence tests cover setting types, keys, default/named profile operations, fresh-manager restoration, and malformed/invalid values. Actual Minecraft restart persistence remains unverified.
- **Confirmed configuration integration defects fixed:** loading a profile updated `ClientModule` values but left already-registered `KeyBinding` objects stale. Config Manager, Profiles, and GUI profile loading now route through `ClientCore`, which synchronizes the GUI and registered module bindings and rebuilds Minecraft's key map. Default-profile loading also previously updated the marker before validating the file, allowing malformed existing JSON to be replaced. Loads now validate before changing the marker, and marker updates refuse to replace an existing malformed file. Regression tests cover keyboard/mouse binding application and malformed default-profile preservation. In-game profile switching remains unverified.
- **Confirmed GUI key-capture gap fixed:** capture handled keyboard events only, despite the existing keybinding path supporting mouse codes. The Click GUI now accepts mouse-button input during GUI or module key capture; Escape still cancels keyboard capture. Tests cover Minecraft's mouse-button key-code mapping. Real event delivery is unverified.
- **Confirmed default HUD collision fixed:** Coordinates draws four default lines from y=4 through y=48; Ping's old default y=16 and Flag Detector's old y=32 collided with those lines. Their defaults now start at y=52 and y=72. Existing user-configured positions are preserved by JSON loading, so previously saved custom/old coordinates may still overlap and can be adjusted in GUI. A regression test checks the new defaults.
- **Module functionality status:** all 158 active registrations resolve to concrete classes and every registered setting is represented by a supported shared GUI setting type, as covered by catalogue tests. A source-wide scan of all 133 module-package Java files found one registered setting field with no read/use: Augustus Auto Block's `TicksToTryHitAfterUnblock`. It remains GUI-editable and persists, but currently has no effect. This is combat functionality and was not changed under the audit restriction. The source inventory records exact IDs/settings. Structural checks do not establish that every other setting changes runtime behavior; most module condition combinations and render output lack dedicated behavioral tests. There are no known active anonymous no-op registrations; source-restricted/incomplete modules remain omitted. No unfair combat module was changed in this audit.
- **Lifecycle and stability:** module lifecycle/scope unit tests cover enable, disable, re-enable and cleanup, including failure isolation. Config writes use temporary sibling files and atomic replacement. The current audit found no additional source-proven lifecycle cleanup defect. Forge event delivery, render-state behavior, actual startup/shutdown, allocation cost under a live frame rate, disconnect/world-change behavior, and crash-log behavior remain in-game or runtime checks.
- **HUD limitation:** display modules can still overlap when users configure coincident coordinates, when old profile values restore the previous defaults, or on unusually small scaled viewports. Settings are available where the module exposes position controls; no global HUD docking system was introduced.
- **Automated verification:** GitHub Actions runs #674 through #690 passed, including Gradle build/test, keybind synchronization/mouse mapping coverage, HUD default regression coverage, and malformed-profile preservation. The local Gradle launcher was not used; no Minecraft 1.8.9 Forge client was launched. No runtime test is claimed.
- **Remaining blocked/unverified:** exact Slinky/Augustus parity is still blocked by inaccessible reference archives. The existing incomplete module list remains in the inventory/progress document. All modules, profile interactions across an actual restart, responsive layout rendering at multiple resolutions, Forge event delivery, and safe shutdown need the checklist in [RELEASE_READINESS.md](RELEASE_READINESS.md).


## Phase 9: User-confirmed runtime verification

The user reports completing these checks in Minecraft 1.8.9 Forge 11.15.1.2318:

- Minecraft launched.
- Click GUI opened and functioned.
- Category navigation and search worked.
- Configuration saving worked.
- Profile creation and switching worked.
- Settings and keybinds persisted after restarting Minecraft.

These results are recorded as user-confirmed observations. The user did not report testing responsive layouts at multiple scales, GUI closing, profile rename/delete, malformed config handling, mouse-button capture, every module, module lifecycle cleanup, or crash behavior; those remain unverified. No launch logs or crash reports were supplied in this checkpoint.

## Phase 10 Batch 1: Flag Detector elapsed-time reliability

- Replaced Flag Detector's wall-clock age calculation with an injected monotonic nanosecond clock. Existing labels, display threshold, coordinates, settings/defaults, config IDs, and event behavior are preserved.
- Added deterministic tests for elapsed age despite forward/backward wall-clock changes and the existing strict display-expiry boundary.
- GitHub Actions run #695 passed `gradle build --no-daemon`, including the complete JUnit test task, and uploaded the JAR for commit `0f8cf8ba9f9affc5c9cd17e00b31d3252c2dc4c3`. No in-game result for the Flag Detector timer is claimed.


## Phase 10 Batch 2: Safe HUD viewport consistency

- Coordinates now trims each line to the viewport and omits lines that cannot fit vertically. Crosshair arms are clipped at the scaled viewport boundary. ArrayList trims labels and draws only complete rows that fit. Existing modules, settings, IDs, defaults, configuration keys, normal-size layout, and sort order are preserved.
- Added small-viewport regression tests for Coordinates, Crosshair, and ArrayList. Keystrokes, Ping, and Notifications were audited and left unchanged because their current layout helpers already constrain size or position.
- GitHub Actions run #698 passed `gradle build --no-daemon`, including the complete JUnit test task, for commit `386d2771f54eaaf43c89a44168e6ee17823f09b9`. No runtime result for these Batch 2 changes is claimed.


## Phase 10 Batch 3: Configuration and GUI utilities

- Preserved negative Minecraft mouse binding codes in module and GUI key setters and during configuration loading. Added default-profile and named-profile round-trip coverage for mouse key codes, plus keyboard compatibility coverage.
- Added a no-op-by-default module setting-change hook. The Click GUI notifies it after Boolean, Mode, Number, and String edits; config loads notify only when a serialized setting value actually changes. Theme applies its Accent immediately when enabled, including from the main menu where module ticks do not run.
- GitHub Actions [run #701](https://github.com/chetan76-dev/SteroidsV2/actions/runs/51002049794) passed `gradle build --no-daemon`, including the full JUnit task, for commit `9783489f4db356d15a0db86c57f2311c363bb77e`; the `SteroidsV2-JAR` artifact uploaded successfully. The code changes have not been separately verified in Minecraft.
