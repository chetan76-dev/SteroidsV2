# SteroidsV2 Phase 1 migration baseline

Baseline branch: `codex/steroidsv2-development`  
Baseline commit: `92bbbe99d609d920f359f6ac4ef8eaf0de05b97d`  
This inventory records current SteroidsV2 registrations and settings only. Source tags are provenance labels; they do not assert vendor parity. No modules were removed or changed to create this document.

## Build and project structure

- Minecraft 1.8.9, Forge 11.15.1.2318, ForgeGradle 2.1, Java 8, Gradle 2.14.1 in CI.
- Root code packages: bootstrap, config, core, GUI, module, network, setting, utility.
- The tree contains 124 Java files in the module package and 11 test files.
- CI run #550 succeeded at the baseline commit. This verifies compile/test/package only, not in-game behavior.
- Bootstrap: `SteroidsV2.preInit()` sets the config directory and `init()` calls `ClientCore.initialize()`. Core registers `ModuleCatalogue`, config, keybind, client-tick, and packet-hook services.
- `ModuleManager` indexes instances by category and source/name lookup. `ClientModule` supplies settings, bind type, enabled state, lifecycle hooks, action, and client-tick callbacks.

## Current configuration format

The active file is the Forge mod configuration directory plus `steroidsv2/config.json` (normally `.minecraft/config/steroidsv2/config.json`). Profiles are copies of this same JSON structure.

```json
{
  "guiKeyCode": 54,
  "modules": {
    "Module Name@SOURCE": {
      "enabled": false,
      "keyCode": 0,
      "settings": {
        "Setting Name": "serialized primitive value"
      }
    }
  }
}
```

- Module key: exact current module name, then `@`, then `ModuleSource.name()` (for example `Aim Assist@S`, `Aim Assist@A`, or `AutoRod New@CUSTOM`).
- Setting key: exact current setting name, inside its module object.
- Boolean, Number, Mode, and String settings serialize as JSON primitives.
- Config stores current values, enabled state, module key code, and GUI key code. Defaults, bounds, steps, mode options, visibility conditions, and implementation class names are code-defined and not serialized.
- Compatibility requirement: preserve the source-qualified module key and setting names, or add explicit migration aliases before changing them. Missing modules/settings are ignored at load. Save writes currently registered modules and settings.

## Registered module inventory

There are **158 active module instances**: 153 entries routed through `add`/`addPairs`, plus five direct registrations. The config key is the exact module ID shown in the first column. Settings list exact current names, types, defaults, number bounds/step, and mode options. `—` means the implementation registers no settings.

### Combat

| Module ID / config key | Implementation class | Settings |
|---|---|---|
| `Aim Assist@S` | `AimAssistModule` | Range — Number (default 4.5, min 1.0, max 6.0, step 0.1)<br>FOV — Number (default 90.0, min 10.0, max 180.0, step 5.0)<br>Pitch FOV — Number (default 60.0, min 5.0, max 180.0, step 5.0)<br>Speed — Number (default 35.0, min 1.0, max 100.0, step 1.0)<br>Target priority — Mode (default "Angle", options "Angle", "Distance")<br>Aim point — Mode (default "Head", options "Head", "Chest")<br>Require Left Click — Boolean (default true)<br>Visible only — Boolean (default true) |
| `Aim Assist@A` | `AugustusAimAssistModule` | Pre aim range — Number (default 5.0, min 1.0, max 8.0, step 0.25)<br>Yaw FOV — Number (default 45.0, min 5.0, max 180.0, step 1.0)<br>Pitch FOV — Number (default 26.0, min 5.0, max 90.0, step 1.0)<br>Yaw strength — Number (default 0.5, min 0.0, max 1.0, step 0.05)<br>Pitch strength — Number (default 0.5, min 0.0, max 1.0, step 0.05)<br>Aim point — Mode (default "Head", options "Head", "Chest")<br>Require attack click — Boolean (default true)<br>Disable while digging — Boolean (default true)<br>Select through walls — Boolean (default false) |
| `AutoClicker@S` | `AutoClickerModule` | Target CPS — Number (default 12.0, min 8.0, max 22.0, step 0.1)<br>Randomize — Boolean (default true)<br>Click pattern — Mode (default "Jitter", options "Jitter", "Butterfly")<br>Simulate exhaust — Boolean (default true)<br>Allow breaking blocks — Boolean (default false)<br>Holding weapon — Boolean (default false)<br>Not using item — Boolean (default false)<br>Only on target — Boolean (default false)<br>Target range — Number (default 4.5, min 1.0, max 8.0, step 0.1)<br>Visible only — Boolean (default true) |
| `Auto Weapon@S` | `AutoWeaponModule` | Range — Number (default 4.5, min 1.0, max 6.0, step 0.1) |
| `AutoClicker@A` | `AugustusAutoClickerModule` | Minimum CPS — Number (default 10.0, min 1.0, max 20.0, step 0.5)<br>Maximum CPS — Number (default 14.0, min 1.0, max 25.0, step 0.5)<br>Randomize CPS — Boolean (default true)<br>OnlyOnClick — Boolean (default true)<br>OnlyOnTarget — Boolean (default false)<br>Require sword or axe — Boolean (default false)<br>Allow block breaking — Boolean (default false)<br>Target range — Number (default 4.5, min 1.0, max 8.0, step 0.1)<br>Visible only — Boolean (default true)<br>Not using item — Boolean (default false) |
| `Hit Select@S` | `HitSelectModule` | Wait until hurt time — Number (default 0.0, min 0.0, max 10.0, step 1.0)<br>Range — Number (default 4.5, min 1.0, max 6.0, step 0.1)<br>Visible only — Boolean (default true) |
| `Backtrack@S` | `BacktrackModule` | Delay (ms) — Number (default 100.0, min 20.0, max 400.0, step 10.0)<br>Range — Number (default 6.0, min 2.0, max 10.0, step 0.25)<br>Visible only — Boolean (default true) |
| `Backtrack@A` | `BacktrackModule` | Delay (ms) — Number (default 100.0, min 20.0, max 400.0, step 10.0)<br>Range — Number (default 6.0, min 2.0, max 10.0, step 0.25)<br>Visible only — Boolean (default true) |
| `Knockback Delay@S` | `KnockbackDelayModule` | Maximum delay (ms) — Number (default 100.0, min 0.0, max 1000.0, step 10.0)<br>Chance — Number (default 100.0, min 0.0, max 100.0, step 1.0)<br>Distance to target — Number (default 6.0, min 1.0, max 12.0, step 0.25)<br>In air — Boolean (default false)<br>Holding weapon — Boolean (default false)<br>Mouse pressed — Boolean (default false)<br>Looking at player — Boolean (default false) |
| `No Hit Delay@S` | `NoHitDelayModule` | — |
| `No Hit Delay@A` | `NoHitDelayModule` | — |
| `Lag Range@S` | `LagRangeModule` | Minimum range — Number (default 3.0, min 1.0, max 8.0, step 0.25)<br>Maximum range — Number (default 6.0, min 1.0, max 12.0, step 0.25)<br>Delay (ms) — Number (default 80.0, min 10.0, max 300.0, step 10.0)<br>Visible only — Boolean (default true) |
| `Lag Range@A` | `LagRangeModule` | Minimum range — Number (default 3.0, min 1.0, max 8.0, step 0.25)<br>Maximum range — Number (default 6.0, min 1.0, max 12.0, step 0.25)<br>Delay (ms) — Number (default 80.0, min 10.0, max 300.0, step 10.0)<br>Visible only — Boolean (default true) |
| `Timer Range@S` | `TimerRangeModule` | Range — Number (default 4.0, min 1.0, max 8.0, step 0.25)<br>Timer speed — Number (default 1.1, min 1.0, max 1.5, step 0.01)<br>Visible only — Boolean (default true) |
| `Timer Range@A` | `TimerRangeModule` | Range — Number (default 4.0, min 1.0, max 8.0, step 0.25)<br>Timer speed — Number (default 1.1, min 1.0, max 1.5, step 0.01)<br>Visible only — Boolean (default true) |
| `Timer Range V2@A` | `TimerRangeModule` | Range — Number (default 4.0, min 1.0, max 8.0, step 0.25)<br>Timer speed — Number (default 1.1, min 1.0, max 1.5, step 0.01)<br>Visible only — Boolean (default true) |
| `Weapons@S` | `WeaponsModule` | Prefer sword on ties — Boolean (default true)<br>Restore previous slot — Boolean (default true) |
| `Auto Block@S` | `AutoBlockModule` | Maximum hold duration (ms) — Number (default 250.0, min 50.0, max 1000.0, step 10.0)<br>Chance — Number (default 0.0, min 0.0, max 100.0, step 1.0)<br>Maximum duration (ms) — Number (default 175.0, min 0.0, max 1000.0, step 5.0)<br>Maximum hurt time (ms) — Number (default 300.0, min 0.0, max 500.0, step 10.0)<br>Left mouse pressed — Boolean (default true)<br>Right mouse pressed — Boolean (default false)<br>Damaged — Boolean (default false)<br>Force block animation — Boolean (default false)<br>Range — Number (default 3.1, min 2.0, max 6.0, step 0.1)<br>Visible only — Boolean (default true)<br>Prevent delaying attacks — Boolean (default true)<br>Block again immediately — Boolean (default true) |
| `Auto Block@A` | `AugustusAutoBlockModule` | Mode — Mode (default "Default", options "Default", "Lag")<br>StartBlockingAdditionalRange — Number (default 0.5, min 0.0, max 2.0, step 0.01)<br>MaximumPlayerHurtTime — Number (default 4.0, min 3.0, max 10.0, step 1.0)<br>MaximumHurtTime — Number (default 1.0, min 0.0, max 4.0, step 1.0)<br>TicksToTryHitAfterUnblock — Number (default 2.0, min 0.0, max 4.0, step 1.0)<br>MaximumLagDuration Min — Number (default 250.0, min 0.0, max 1000.0, step 1.0)<br>MaximumLagDuration Max — Number (default 350.0, min 0.0, max 1000.0, step 1.0)<br>OnlyOnRightClick — Boolean (default true)<br>IgnoreDeadTargets — Boolean (default true)<br>ForceHit — Boolean (default true)<br>InteractAutoBlock — Boolean (default true) |
| `Hitboxes@S` | `HitboxesModule` | Expand — Number (default 0.10, min 0.0, max 1.0, step 0.01) |
| `Hitboxes@A` | `AugustusHitboxModule` | Expand XZ — Number (default 0.2, min 0.0, max 1.0, step 0.05)<br>Expand Y — Number (default 0.0, min 0.0, max 1.0, step 0.05)<br>Range — Number (default 8.0, min 2.0, max 16.0, step 0.5)<br>Visible only — Boolean (default true) |
| `Knockback Displace@S` | `KnockbackDisplaceModule` | Displace strength — Number (default 0.35, min 0.05, max 1.0, step 0.05)<br>Target range — Number (default 6.0, min 1.0, max 12.0, step 0.5)<br>Visible only — Boolean (default true) |
| `Sprint Reset@S` | `SprintResetModule` | Mode — Mode (default "WTap", options "WTap", "Sneak", "NoStop")<br>Delay after attack — Number (default 200.0, min 0.0, max 500.0, step 5.0)<br>Randomize — Boolean (default true)<br>Wait for damage — Boolean (default false)<br>Holding weapon — Boolean (default false)<br>Stop duration — Number (default 2.0, min 1.0, max 6.0, step 1.0) |
| `Sprint Reset@A` | `SprintResetModule` | Mode — Mode (default "WTap", options "WTap", "Sneak", "NoStop")<br>Delay after attack — Number (default 200.0, min 0.0, max 500.0, step 5.0)<br>Randomize — Boolean (default true)<br>Wait for damage — Boolean (default false)<br>Holding weapon — Boolean (default false)<br>Stop duration — Number (default 2.0, min 1.0, max 6.0, step 1.0) |
| `Velocity@S` | `VelocityModule` | Mode — Mode (default "Regular", options "Regular", "Jump", "Reduce", "Ignore")<br>Chance — Number (default 100.0, min 0.0, max 100.0, step 1.0)<br>Moving forward — Boolean (default false)<br>Mouse pressed — Boolean (default false)<br>Holding weapon — Boolean (default false)<br>Looking at player — Boolean (default false)<br>Ignore vertical — Mode (default "Never", options "Never", "Only in air", "Always")<br>Allow for double-clicks — Boolean (default false)<br>Reduce delay (ticks) — Number (default 0.0, min 0.0, max 10.0, step 1.0)<br>Reduce to — Number (default 35.0, min 0.0, max 100.0, step 1.0)<br>FOV — Number (default 360.0, min 0.0, max 360.0, step 1.0)<br>Sprinting — Boolean (default true) |
| `Velocity@A` | `AugustusVelocityModule` | Mode — Mode (default "Reduce", options "Reduce", "Cancel")<br>Horizontal — Number (default 0.0, min 0.0, max 100.0, step 1.0)<br>Vertical — Number (default 0.0, min 0.0, max 100.0, step 1.0)<br>Chance — Number (default 100.0, min 0.0, max 100.0, step 1.0) |
| `AutoRod@S` | `AutoRodModule` | Allow snowballs / eggs — Boolean (default false)<br>Require weapon in original slot — Boolean (default true)<br>Restore previous slot — Boolean (default true)<br>Require player target — Boolean (default true)<br>Retract delay (ticks) — Number (default 8.0, min 2.0, max 20.0, step 1.0)<br>Cooldown (ms) — Number (default 250.0, min 0.0, max 1500.0, step 25.0)<br>Target range — Number (default 6.0, min 1.0, max 8.0, step 0.25)<br>Visible only — Boolean (default true) |
| `AutoRod@A` | `AutoRodModule` | Allow snowballs / eggs — Boolean (default false)<br>Require weapon in original slot — Boolean (default true)<br>Restore previous slot — Boolean (default true)<br>Require player target — Boolean (default true)<br>Retract delay (ticks) — Number (default 8.0, min 2.0, max 20.0, step 1.0)<br>Cooldown (ms) — Number (default 250.0, min 0.0, max 1500.0, step 25.0)<br>Target range — Number (default 6.0, min 1.0, max 8.0, step 0.25)<br>Visible only — Boolean (default true) |
| `Auto Gapple@S` | `AutoGappleModule` | Eat below health — Number (default 12.0, min 1.0, max 20.0, step 1.0) |
| `Auto Gapple@A` | `AutoGappleModule` | Eat below health — Number (default 12.0, min 1.0, max 20.0, step 1.0) |
| `AutoHeal@S` | `AutoHealModule` | Heal below health — Number (default 12.0, min 1.0, max 19.0, step 1.0)<br>Use splash heal potions — Boolean (default true)<br>Use golden apples — Boolean (default true)<br>Restore previous slot — Boolean (default true) |
| `AutoHeal@A` | `AutoHealModule` | Heal below health — Number (default 12.0, min 1.0, max 19.0, step 1.0)<br>Use splash heal potions — Boolean (default true)<br>Use golden apples — Boolean (default true)<br>Restore previous slot — Boolean (default true) |
| `Bow Aimbot@A` | `BowAimbotModule` | Range — Number (default 30.0, min 5.0, max 60.0, step 1.0)<br>Smoothness — Number (default 35.0, min 1.0, max 100.0, step 1.0)<br>FOV — Number (default 120.0, min 10.0, max 360.0, step 5.0) |
| `Anti Fireball@A` | `AntiFireballModule` | Range — Number (default 5.0, min 1.0, max 8.0, step 0.25)<br>Delay (ticks) — Number (default 2.0, min 0.0, max 10.0, step 1.0)<br>Path tolerance — Number (default 1.5, min 0.5, max 3.0, step 0.25)<br>Prediction (ticks) — Number (default 10.0, min 1.0, max 20.0, step 1.0)<br>Require left click — Boolean (default false) |
| `More KB@A` | `MoreKBModule` | Horizontal multiplier — Number (default 1.35, min 1.0, max 2.5, step 0.05) |
| `Target Area@A` | `TargetAreaModule` | FOV — Number (default 90.0, min 10.0, max 180.0, step 5.0)<br>Opacity — Number (default 75.0, min 10.0, max 100.0, step 5.0)<br>Line width — Number (default 1.0, min 1.0, max 4.0, step 0.5)<br>Show with debug HUD — Boolean (default false) |
| `Anti Bot@A` | `AntiBotModule` | — |
| `Teams@A` | `TeamsModule` | — |
| `AutoRod New@CUSTOM` | `AutoRodModule` | Allow snowballs / eggs — Boolean (default false)<br>Require weapon in original slot — Boolean (default true)<br>Restore previous slot — Boolean (default true)<br>Require player target — Boolean (default true)<br>Retract delay (ticks) — Number (default 8.0, min 2.0, max 20.0, step 1.0)<br>Cooldown (ms) — Number (default 250.0, min 0.0, max 1500.0, step 25.0)<br>Target range — Number (default 6.0, min 1.0, max 8.0, step 0.25)<br>Visible only — Boolean (default true) |
| `80%-80% Velocity@CUSTOM` | `EightyEightyVelocityModule` | Horizontal — Number (default 80.0, min 0.0, max 100.0, step 1.0)<br>Vertical — Number (default 80.0, min 0.0, max 100.0, step 1.0) |
| `RodMacro@CUSTOM` | `RodMacroModule` | — |

### Movement

| Module ID / config key | Implementation class | Settings |
|---|---|---|
| `Keep Sprint@S` | `KeepSprintModule` | Require forward — Boolean (default true)<br>Require food — Boolean (default true) |
| `Keep Sprint@A` | `KeepSprintModule` | Require forward — Boolean (default true)<br>Require food — Boolean (default true) |
| `Keep Sprint@V` | `KeepSprintModule` | Require forward — Boolean (default true)<br>Require food — Boolean (default true) |
| `Auto Jump@A` | `AutoJumpModule` | Require forward — Boolean (default true) |
| `Fast Stop@A` | `InstantStopModule` | — |
| `Inv Walk@S` | `InvWalkModule` | — |
| `GUI Move@A` | `InvWalkModule` | — |
| `No Jump Delay@S` | `NoJumpDelayModule` | — |
| `No Jump Delay@A` | `NoJumpDelayModule` | — |
| `Null Move@S` | `NullMoveModule` | — |
| `Null Move@A` | `NullMoveModule` | — |
| `Sprint@S` | `SprintModule` | Require forward — Boolean (default true)<br>Require food — Boolean (default true) |
| `Sprint@A` | `SprintModule` | Require forward — Boolean (default true)<br>Require food — Boolean (default true) |
| `Instant Stop@S` | `InstantStopModule` | — |
| `Safe Walk@S` | `SafeWalkModule` | Edge distance — Number (default 0.35, min 0.1, max 0.8, step 0.05) |
| `Safe Walk@A` | `SafeWalkModule` | Edge distance — Number (default 0.35, min 0.1, max 0.8, step 0.05) |
| `Strafe@S` | `StrafeModule` | Acceleration — Number (default 0.025, min 0.005, max 0.08, step 0.005)<br>Air only — Boolean (default true) |
| `Strafe@A` | `StrafeModule` | Acceleration — Number (default 0.025, min 0.005, max 0.08, step 0.005)<br>Air only — Boolean (default true) |
| `Fast Accel@S` | `FastAccelModule` | Acceleration — Number (default 0.035, min 0.005, max 0.1, step 0.005)<br>Ground only — Boolean (default true) |
| `Sneak@A` | `SneakModule` | — |
| `Speed@S` | `SpeedModule` | Multiplier — Number (default 1.12, min 1.01, max 1.5, step 0.01) |
| `Speed@A` | `SpeedModule` | Multiplier — Number (default 1.12, min 1.01, max 1.5, step 0.01) |
| `Step@A` | `StepModule` | Step height — Number (default 1.0, min 0.6, max 2.5, step 0.1) |
| `No Web@A` | `NoWebModule` | — |
| `Fast Ladder@A` | `FastLadderModule` | Climb speed — Number (default 0.2873, min 0.1, max 0.5, step 0.01) |
| `Auto Walk@A` | `AutoWalkModule` | — |
| `Long Jump@A` | `LongJumpModule` | Horizontal boost — Number (default 0.45, min 0.1, max 0.9, step 0.05) |
| `High Jump@A` | `HighJumpModule` | Jump multiplier — Number (default 1.5, min 1.05, max 2.5, step 0.05) |
| `Jesus@A` | `JesusModule` | Mode — Mode (default "Float", options "Float", "Dolphin", "Jump")<br>Jump motion — Number (default 0.6, min 0.1, max 1.5, step 0.05) |
| `Parkour@A` | `ParkourModule` | — |

### Render

| Module ID / config key | Implementation class | Settings |
|---|---|---|
| `Chams@S` | `ChamsModule` | — |
| `Chams@A` | `ChamsModule` | — |
| `ESP@A` | `PlayerEspModule` | Range — Number (default 64.0, min 8.0, max 128.0, step 1.0)<br>Through walls — Boolean (default true) |
| `Anti Invisibles@A` | `AntiInvisiblesModule` | — |
| `Free Look@S` | `FreeLookModule` | — |
| `Free Look@A` | `FreeLookModule` | — |
| `Mod Overlay@S` | `ModOverlayModule` | — |
| `No Hurt Cam@S` | `NoHurtCamModule` | — |
| `Player ESP@S` | `PlayerEspModule` | Range — Number (default 64.0, min 8.0, max 128.0, step 1.0)<br>Through walls — Boolean (default true) |
| `Trajectories@S` | `TrajectoriesModule` | Path length — Number (default 40.0, min 5.0, max 100.0, step 5.0) |
| `Trajectories@A` | `TrajectoriesModule` | Path length — Number (default 40.0, min 5.0, max 100.0, step 5.0) |
| `Block ESP@S` | `BlockEspModule` | Range — Number (default 16, min 4, max 32, step 1) |
| `Block ESP@A` | `BlockEspModule` | Range — Number (default 16, min 4, max 32, step 1) |
| `Chest ESP@S` | `ChestEspModule` | — |
| `GUI@S` | `GuiModule` | — |
| `Item ESP@S` | `ItemEspModule` | Range — Number (default 48.0, min 8.0, max 128.0, step 1.0) |
| `Item ESP@A` | `ItemEspModule` | Range — Number (default 48.0, min 8.0, max 128.0, step 1.0) |
| `Name Tags@S` | `NameTagsModule` | — |
| `Name Tags@A` | `NameTagsModule` | — |
| `Notifications@S` | `NotificationsModule` | Duration (seconds) — Number (default 2.5, min 0.5, max 8.0, step 0.5) |
| `Notifications@A` | `NotificationsModule` | Duration (seconds) — Number (default 2.5, min 0.5, max 8.0, step 0.5) |
| `FullBright@A` | `FullBrightModule` | Brightness — Number (default 100.0, min 0.0, max 100.0, step 5.0) |
| `Crosshair@A` | `CrosshairModule` | Size — Number (default 5.0, min 2.0, max 16.0, step 1.0)<br>Gap — Number (default 3.0, min 0.0, max 10.0, step 1.0)<br>Thickness — Number (default 1.0, min 1.0, max 4.0, step 1.0)<br>Color — Mode (default "Red", options "Red", "White", "Green") |
| `Keystrokes@A` | `KeystrokesModule` | Scale — Number (default 1.0, min 0.5, max 2.0, step 0.1) |
| `Coordinates@A` | `CoordinatesModule` | Show facing direction — Boolean (default true)<br>Show dimension — Boolean (default true)<br>Show portal coordinates — Boolean (default true) |
| `ArrayList@A` | `ArrayListModule` | — |
| `Ping@A` | `PingModule` | Show Ping label — Boolean (default true)<br>Show ms unit — Boolean (default true)<br>Show warning marker — Boolean (default true)<br>Warning ping (ms) — Number (default 150.0, min 50.0, max 500.0, step 10.0)<br>X position — Number (default 4.0, min 0.0, max 500.0, step 1.0)<br>Y position — Number (default 52.0, min 0.0, max 500.0, step 1.0) |
| `Scoreboard@A` | `ScoreboardModule` | — |
| `Tab List@A` | `TabListModule` | — |
| `Ambiance@A` | `AmbianceModule` | Time — Mode (default "Day", options "Day", "Sunset", "Night") |
| `Anti Blind@A` | `AntiBlindModule` | Remove blindness — Boolean (default true)<br>Remove nausea — Boolean (default true) |
| `Anti Debuff@S` | `AntiDebuffModule` | Remove slowness — Boolean (default true)<br>Remove weakness — Boolean (default true)<br>Remove poison — Boolean (default true)<br>Remove wither — Boolean (default true)<br>Remove hunger — Boolean (default true)<br>Remove mining fatigue — Boolean (default true) |
| `Indicators@S` | `IndicatorsModule` | — |

### World

| Module ID / config key | Implementation class | Settings |
|---|---|---|
| `Fast Place@S` | `FastPlaceModule` | Require right mouse — Boolean (default true) |
| `Fast Place@A` | `FastPlaceModule` | Require right mouse — Boolean (default true) |
| `Fast Mine@S` | `FastMineModule` | Require left mouse — Boolean (default true) |
| `Bridge Assist@S` | `BridgeAssistModule` | Only while moving — Boolean (default true) |
| `AutoEagle@A` | `SafeWalkModule` | Edge distance — Number (default 0.35, min 0.1, max 0.8, step 0.05) |
| `Clutch@S` | `ClutchModule` | — |
| `No Place Delay@A` | `NoPlaceDelayModule` | — |
| `No Mining Trace@A` | `NoMiningTraceModule` | — |
| `Scaffold@A` | `ScaffoldModule` | Only while moving — Boolean (default true)<br>Place delay (ticks) — Number (default 1.0D, min 0.0D, max 5.0D, step 1.0D) |
| `SilentLava@CUSTOM` | `SilentLavaModule` | — |
| `Placer@CUSTOM` | `PlacerModule` | — |

### Player

| Module ID / config key | Implementation class | Settings |
|---|---|---|
| `Auto Eat@S` | `AutoEatModule` | Eat below hunger — Number (default 14.0, min 1.0, max 20.0, step 1.0) |
| `Auto Eat@A` | `AutoEatModule` | Eat below hunger — Number (default 14.0, min 1.0, max 20.0, step 1.0) |
| `Auto Ender Pearl@S` | `AutoEnderPearlModule` | — |
| `Auto Ender Pearl@A` | `AutoEnderPearlModule` | — |
| `Auto Respawn@S` | `AutoRespawnModule` | Delay (ticks) — Number (default 20.0, min 0.0, max 200.0, step 1.0) |
| `Auto Respawn@A` | `AutoRespawnModule` | Delay (ticks) — Number (default 20.0, min 0.0, max 200.0, step 1.0) |
| `Auto Extinguish@S` | `AutoExtinguishModule` | — |
| `Auto Extinguish@A` | `AutoExtinguishModule` | — |
| `Refill@S` | `RefillModule` | Delay (ticks) — Number (default 4.0, min 0.0, max 40.0, step 1.0) |
| `Refill@A` | `RefillModule` | Delay (ticks) — Number (default 4.0, min 0.0, max 40.0, step 1.0) |
| `Inventory Manager@S` | `InventoryManagerModule` | Move delay (ticks) — Number (default 3.0, min 1.0, max 20.0, step 1.0)<br>Move swords — Boolean (default true)<br>Move tools — Boolean (default true)<br>Move blocks — Boolean (default true)<br>Move food — Boolean (default true) |
| `Inventory Manager@A` | `InventoryManagerModule` | Move delay (ticks) — Number (default 3.0, min 1.0, max 20.0, step 1.0)<br>Move swords — Boolean (default true)<br>Move tools — Boolean (default true)<br>Move blocks — Boolean (default true)<br>Move food — Boolean (default true) |
| `Auto Tool@S` | `AutoToolModule` | Restore previous slot — Boolean (default true) |
| `Auto Tool@A` | `AutoToolModule` | Restore previous slot — Boolean (default true) |
| `Fast Use@A` | `FastUseModule` | Require right mouse — Boolean (default true)<br>Only while using item — Boolean (default false) |
| `No Screen Closing@A` | `NoScreenClosingModule` | Inventory only — Boolean (default true) |
| `Auto Armor@S` | `AutoArmorModule` | Delay (ticks) — Number (default 3.0, min 0.0, max 20.0, step 1.0) |
| `Auto Armor@A` | `AutoArmorModule` | Delay (ticks) — Number (default 3.0, min 0.0, max 20.0, step 1.0) |
| `Auto Soup@S` | `AutoSoupModule` | Heal below health — Number (default 14.0, min 1.0, max 20.0, step 1.0) |
| `Auto Soup@A` | `AutoSoupModule` | Heal below health — Number (default 14.0, min 1.0, max 20.0, step 1.0) |
| `Auto Pot@S` | `AutoPotModule` | Use below health — Number (default 14.0, min 1.0, max 20.0, step 1.0) |
| `Auto Pot@A` | `AutoPotModule` | Use below health — Number (default 14.0, min 1.0, max 20.0, step 1.0) |
| `Chest Stealer@S` | `ChestStealerModule` | Delay (ticks) — Number (default 2.0, min 0.0, max 20.0, step 1.0) |
| `Chest Stealer@A` | `ChestStealerModule` | Delay (ticks) — Number (default 2.0, min 0.0, max 20.0, step 1.0) |
| `Silent Boots@CUSTOM` | `SilentBootsModule` | — |

### Misc

| Module ID / config key | Implementation class | Settings |
|---|---|---|
| `Friends@S` | `FriendsModule` | Friend names — String (default "")<br>Ignore friends — Boolean (default true) |
| `Command Prefix@A` | `CommandPrefixModule` | Prefix — Mode (default ".", options ".", "!", ";") |
| `Debug@S` | `DebugModule` | Show FPS — Boolean (default true)<br>Show ping — Boolean (default true)<br>Show movement speed — Boolean (default true) |
| `Debug@A` | `DebugModule` | Show FPS — Boolean (default true)<br>Show ping — Boolean (default true)<br>Show movement speed — Boolean (default true) |
| `Client Settings@A` | `GuiShortcutModule` | — |
| `Panic@A` | `PanicModule` | — |
| `Flag Detector@A` | `FlagDetectorModule` | Show correction count — Boolean (default true)<br>Show time since correction — Boolean (default true)<br>Display time (seconds) — Number (default 5.0, min 1.0, max 30.0, step 1.0)<br>X position — Number (default 4.0, min 0.0, max 500.0, step 1.0)<br>Y position — Number (default 72.0, min 0.0, max 500.0, step 1.0) |
| `Friend Finder@A` | `FriendFinderModule` | Range — Number (default 64.0, min 8.0, max 256.0, step 4.0)<br>Max entries — Number (default 8.0, min 1.0, max 20.0, step 1.0) |

### Fun

| Module ID / config key | Implementation class | Settings |
|---|---|---|
| `Kill Effects@A` | `KillEffectsModule` | Particle — Mode (default "Magic Crit", options "Magic Crit", "Critical", "Heart", "Flame")<br>Amount — Number (default 24.0, min 4.0, max 64.0, step 4.0)<br>Range — Number (default 24.0, min 4.0, max 64.0, step 2.0) |
| `Kill Message@A` | `KillMessageModule` | Message — Mode (default "gg", options "gg", "gg wp", "nice fight") |
| `Auto Jump and Run@A` | `AutoJumpRunModule` | — |
| `Murderer Finder@A` | `MurdererFinderModule` | Range — Number (default 32.0, min 8.0, max 128.0, step 4.0)<br>Max entries — Number (default 5.0, min 1.0, max 15.0, step 1.0) |

### Utility

| Module ID / config key | Implementation class | Settings |
|---|---|---|
| `Config Manager@CUSTOM` | `ConfigManagerModule` | Action — Mode (default "Save", options "Save", "Load") |
| `Profiles@CUSTOM` | `ProfilesModule` | Profile — Mode (default "default", options "default", "pvp", "bedwars")<br>Action — Mode (default "Save", options "Save", "Load") |
| `Theme / Colors@CUSTOM` | `ThemeModule` | Accent — Mode (default "Red", options "Red", "Blue", "Purple", "Green") |
| `Search Modules@CUSTOM` | `SearchModulesModule` | — |
| `Save / Load Settings@CUSTOM` | `ConfigManagerModule` | Action — Mode (default "Save", options "Save", "Load") |
| `Panic Key@CUSTOM` | `PanicModule` | — |

## Source separation and current mapping

- `ModuleSource.S`, `A`, `V`, and `CUSTOM` are separate IDs, and each module gets a separate object/config key.
- Some pairs use separate implementation classes: Aim Assist S/A, AutoClicker S/A, Auto Block S/A, Hitboxes S/A, and Velocity S/A.
- Many pairs use one shared implementation class today. Examples include AutoRod S/A, Backtrack S/A, and several Player, Movement, and Render pairs. They are separate registered objects and settings instances, but the shared class means current implementation behavior/settings are shared. It does not establish Slinky or Augustus parity.
- The six currently unmapped utility names in the catalogue arrays (Keybind Manager, Module Settings, GUI Settings, Friends Manager, Notifications Settings, Account Settings) are intentionally omitted at runtime and are not active IDs in this inventory. Other source-blocked omissions are documented in `PROGRESS.md`.

## Click GUI compatibility contract

Preserve the existing category navigation/order, red accent, rounded panels, module search and scrolling, setting list, Boolean/Number/Mode/String controls, module and GUI key capture, and distinct same-name source entries. Number bounds/steps and Mode options must stay enforced. Every registered setting must remain editable. Action-bound modules invoke actions without becoming persistent ON/OFF toggles.

## Lifecycle and event contract

- Enabled modules receive the manager’s client-tick callback. Action modules use `onAction()`.
- Event subscribers currently register/unregister themselves in module `onEnable()`/`onDisable()`. The base class does not automatically own or dispose subscriptions.
- Packet interception is a shared Netty/Forge adapter publishing cancellable `PacketEvent` values.
- Future compatibility tests should verify subscription cleanup after disable and config round trips across every registered source-qualified key. Per-module temporary state should be cleaned on disable, disconnect, death, and world changes where relevant.

## Phase 1 guardrails

Keep this file as the baseline while later phases introduce adapters. Do not rename, delete, merge, or replace modules during Phase 1. Preserve current settings and bind behavior. Any later ID or setting rename requires an explicit config migration alias.


## Phase 8 audit addendum

- Ping and Flag Detector Y position defaults were updated to 52 and 72 to separate their default HUD text from Coordinates. Existing explicit user configuration values continue to load unchanged.
- A source-wide scan of the current 133 module-package Java files found one setting registered but not read by its implementation: `Auto Block@A` / `TicksToTryHitAfterUnblock`. It remains an exposed, persisted setting with no effect. It was left unchanged because combat behavior is outside this audit's allowed fixes.
- GitHub Actions #683 verified HUD default tests; #690 verified malformed default-profile preservation. The registration inventory remains 158 source-qualified active instances.
