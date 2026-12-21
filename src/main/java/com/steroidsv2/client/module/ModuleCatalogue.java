package com.steroidsv2.client.module;

public final class ModuleCatalogue {
    private ModuleCatalogue() { }

    public static void register(ModuleManager manager) {
        // COMBAT: the six working S ports are registered as real modules.
        add(manager, ModuleCategory.COMBAT, "Aim Assist", "Slinky-inspired Java port", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Aim Assist", "Augustus-style smooth mouse aim assistance", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "AutoClicker", "Slinky-inspired Java port", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Auto Weapon", "Selects the strongest sword when targeting", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "AutoClicker", "Augustus-style timed automated clicking", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Hit Select", "Buffers and times attack selection against a target", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Backtrack", "Delays nearby player position updates through packet interception", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Backtrack", "Java packet-delay port", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Knockback Delay", "Delays incoming velocity packets when configured conditions match", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "No Hit Delay", "Clears the client-side delay between consecutive attacks", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "No Hit Delay", "Clears the client-side delay between consecutive attacks", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Lag Range", "Applies configurable packet timing near combat targets", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Lag Range", "Java packet-timing port", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Reach", "Requires safe attack-range integration", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Timer Range", "Adjusts client timer around configured target range", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Timer Range", "Java timer-range port", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Timer Range V2", "Java timer-range port", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Weapons", "Selects the strongest sword or axe with enchantment-aware scoring", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Auto Block", "Automatically blocks with a sword during combat", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Auto Block", "Augustus-style conditional sword blocking", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Criticals", "Sends a small airborne position sequence before attacks", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Criticals", "Java critical-hit packet port", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Hitboxes", "Slinky-inspired Java port", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Hitboxes", "Configurable player hitbox expansion with safe restoration", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Knockback Displace", "Applies configurable horizontal displacement when hurt", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Piercing", "Requires packet integration", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Sprint Reset", "Configurable attack-timed sprint reset Java port", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Sprint Reset", "Configurable attack-timed sprint reset Java port", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Velocity", "Slinky-inspired Java port", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Velocity", "Configurable horizontal and vertical knockback control", ModuleSource.A);
        manager.register(new EightyEightyVelocityModule());
        add(manager, ModuleCategory.COMBAT, "AutoRod", "Automatic rod swap and retract cycle", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "AutoRod", "Automatic rod swap and retract cycle", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Auto Gapple", "Health-triggered golden apple use", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Auto Gapple", "Health-triggered golden apple use", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "AutoHeal", "Emergency splash healing and golden apple use", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "AutoHeal", "Emergency splash healing and golden apple use", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Bow Aimbot", "Projectile-aware bow aiming", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Anti Fireball", "Incoming fireball interception", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "More KB", "Inbound velocity scaling", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Target Area", "Configurable visual FOV guide", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "TP Aura", "Awaiting implementation", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Anti Bot", "Tab-list based bot filtering", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Teams", "Teammate targeting filter", ModuleSource.A);
        manager.register(new RodMacroModule());
        add(manager, ModuleCategory.COMBAT, "AutoRod New", "Configurable automatic rod cycle", ModuleSource.CUSTOM);

        String[][] movement = {
            {"Keep Sprint","S"},{"Keep Sprint","A"},{"Keep Sprint","V"},{"Auto Jump","A"},{"Fast Stop","A"},
            {"Inv Walk","S"},{"GUI Move","A"},{"No Jump Delay","S"},{"No Jump Delay","A"},
            {"Null Move","S"},{"Null Move","A"},{"Sprint","S"},{"Sprint","A"},{"Instant Stop","S"},
            {"No Slow","S"},{"No Slow","A"},{"Safe Walk","S"},{"Safe Walk","A"},
            {"Strafe","S"},{"Strafe","A"},{"Fast Accel","S"},{"Sneak","A"},
            {"Speed","S"},{"Speed","A"},{"Step","A"},{"No Web","A"},{"Fast Ladder","A"},
            {"Auto Walk","A"},{"Long Jump","A"},{"High Jump","A"},{"Jesus","A"},{"Parkour","A"}
        };
        addPairs(manager, ModuleCategory.MOVEMENT, movement);

        String[][] render = {
            {"Chams","S"},{"Chams","A"},{"ESP","A"},{"Anti Invisibles","A"},{"Free Look","S"},{"Free Look","A"},
            {"Mod Overlay","S"},{"No Hurt Cam","S"},{"Player ESP","S"},{"Trajectories","S"},
            {"Trajectories","A"},{"Block ESP","S"},{"Block ESP","A"},{"Chest ESP","S"},
            {"GUI","S"},{"Item ESP","S"},{"Item ESP","A"},{"Name Tags","S"},
            {"Name Tags","A"},{"Notifications","S"},{"Notifications","A"},{"FullBright","A"},
            {"Crosshair","A"},{"Keystrokes","A"},{"Coordinates","A"},{"ArrayList","A"},{"Ping","A"},
            {"Scoreboard","A"},{"Tab List","A"},{"Ambiance","A"},{"Anti Blind","A"},
            {"Anti Debuff","S"},{"Indicators","S"}
        };
        addPairs(manager, ModuleCategory.RENDER, render);

        String[][] world = {
            {"Fast Place","S"},{"Fast Place","A"},{"Fast Mine","S"},{"Bridge Assist","S"},{"AutoWater","A"},{"AutoEagle","A"},
            {"Clutch","S"},{"No Place Delay","A"},{"No Mining Trace","A"},{"Scaffold","A"},
            {"Ghost Hand","S"}
        };
        addPairs(manager, ModuleCategory.WORLD, world);
        manager.register(new SilentLavaModule());
        manager.register(new PlacerModule());

        String[][] player = {
            {"Auto Eat","S"},{"Auto Eat","A"},{"Auto Ender Pearl","S"},{"Auto Ender Pearl","A"},
            {"Auto Respawn","S"},{"Auto Respawn","A"},{"No Fall","S"},{"No Fall","A"},
            {"Auto Extinguish","S"},{"Auto Extinguish","A"},
            {"Refill","S"},{"Refill","A"},{"Inventory Manager","S"},{"Inventory Manager","A"},
            {"Auto Tool","S"},{"Auto Tool","A"},{"Fast Use","A"},{"No Screen Closing","A"},
            {"Auto Armor","S"},{"Auto Armor","A"},{"Auto Soup","S"},{"Auto Soup","A"},{"Auto Pot","S"},
            {"Auto Pot","A"},{"Chest Stealer","S"},{"Chest Stealer","A"}
        };
        addPairs(manager, ModuleCategory.PLAYER, player);
        manager.register(new SilentBootsModule());

        String[][] misc = {
            {"Friends","S"},{"Command Prefix","A"},{"Debug","S"},
            {"Debug","A"},{"Client Settings","A"},{"Panic","A"},{"Flag Detector","A"},
            {"Friend Finder","A"}
        };
        addPairs(manager, ModuleCategory.MISC, misc);
        String[][] fun = {
            {"Kill Effects","A"},{"Kill Message","A"},{"Shuffle Mode","A"},
            {"Auto Jump and Run","A"},{"Murderer Finder","A"}
        };
        addPairs(manager, ModuleCategory.FUN, fun);
        String[][] utility = {
            {"Alt Manager","CUSTOM"},{"Config Manager","CUSTOM"},{"Profiles","CUSTOM"},
            {"Keybind Manager","CUSTOM"},{"Module Settings","CUSTOM"},{"GUI Settings","CUSTOM"},
            {"Theme / Colors","CUSTOM"},{"Search Modules","CUSTOM"},{"Save / Load Settings","CUSTOM"},
            {"Friends Manager","CUSTOM"},{"Notifications Settings","CUSTOM"},{"Account Settings","CUSTOM"},
            {"Panic Key","CUSTOM"}
        };
        addPairs(manager, ModuleCategory.UTILITY, utility);
    }

    private static void addPairs(ModuleManager manager, ModuleCategory category, String[][] entries) {
        for (String[] entry : entries) {
            ModuleSource source = "CUSTOM".equals(entry[1])
                    ? ModuleSource.CUSTOM : ModuleSource.valueOf(entry[1]);
            if (category == ModuleCategory.RENDER && "FullBright".equals(entry[0])
                    && source == ModuleSource.A) {
                manager.register(new FullBrightModule());
            } else if (category == ModuleCategory.MOVEMENT && "Instant Stop".equals(entry[0])) {
                manager.register(new InstantStopModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "No Jump Delay".equals(entry[0])) {
                manager.register(new NoJumpDelayModule(source));
            } else if (category == ModuleCategory.PLAYER && "Auto Respawn".equals(entry[0])) {
                manager.register(new AutoRespawnModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Keep Sprint".equals(entry[0])
                    && (source == ModuleSource.S || source == ModuleSource.A || source == ModuleSource.V)) {
                manager.register(new KeepSprintModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Fast Ladder".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new FastLadderModule(source));
            } else if (category == ModuleCategory.WORLD && "No Mining Trace".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new NoMiningTraceModule(source));
            } else if (category == ModuleCategory.WORLD && "AutoEagle".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new SafeWalkModule("AutoEagle", ModuleCategory.WORLD, source));
            } else if (category == ModuleCategory.WORLD && "AutoWater".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new ClutchModule("AutoWater", source));
            } else if (category == ModuleCategory.WORLD && "Bridge Assist".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new BridgeAssistModule(source));
            } else if (category == ModuleCategory.WORLD && "Scaffold".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new ScaffoldModule(source));
            } else if (category == ModuleCategory.WORLD && "No Place Delay".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new NoPlaceDelayModule(source));
            } else if (category == ModuleCategory.WORLD && "Clutch".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new ClutchModule(source));
            } else if (category == ModuleCategory.WORLD && "Fast Place".equals(entry[0])) {
                manager.register(new FastPlaceModule(source));
            } else if (category == ModuleCategory.FUN && "Murderer Finder".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new MurdererFinderModule(source));
            } else if (category == ModuleCategory.FUN && "Kill Message".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new KillMessageModule(source));
            } else if (category == ModuleCategory.FUN && "Kill Effects".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new KillEffectsModule(source));
            } else if (category == ModuleCategory.FUN && "Auto Jump and Run".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new AutoJumpRunModule(source));
            } else if (category == ModuleCategory.UTILITY && ("Keybind Manager".equals(entry[0])
                    || "Module Settings".equals(entry[0]) || "GUI Settings".equals(entry[0])
                    || "Notifications Settings".equals(entry[0]) || "Friends Manager".equals(entry[0])
                    || "Account Settings".equals(entry[0]))) {
                manager.register(new GuiShortcutModule(entry[0],
                        "Opens the Click GUI for the related client settings.", source));
            } else if (category == ModuleCategory.MISC && "Client Settings".equals(entry[0])
                    && source == ModuleSource.A) {
                manager.register(new GuiShortcutModule(entry[0],
                        "Opens the Click GUI for client settings.", category, source));
            } else if (category == ModuleCategory.UTILITY && "Search Modules".equals(entry[0]) && source == ModuleSource.CUSTOM) {
                manager.register(new SearchModulesModule());
            } else if (category == ModuleCategory.UTILITY && "Theme / Colors".equals(entry[0]) && source == ModuleSource.CUSTOM) {
                manager.register(new ThemeModule());
            } else if (category == ModuleCategory.UTILITY && "Save / Load Settings".equals(entry[0]) && source == ModuleSource.CUSTOM) {
                manager.register(new ConfigManagerModule("Save / Load Settings"));
            } else if (category == ModuleCategory.UTILITY && "Profiles".equals(entry[0]) && source == ModuleSource.CUSTOM) {
                manager.register(new ProfilesModule());
            } else if (category == ModuleCategory.UTILITY && "Config Manager".equals(entry[0]) && source == ModuleSource.CUSTOM) {
                manager.register(new ConfigManagerModule());

            } else if (category == ModuleCategory.RENDER && "Scoreboard".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new ScoreboardModule(source));
            } else if (category == ModuleCategory.RENDER && "Tab List".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new TabListModule(source));
            } else if (category == ModuleCategory.RENDER && "Ambiance".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new AmbianceModule(source));
            } else if (category == ModuleCategory.RENDER && "Indicators".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new IndicatorsModule(source));
            } else if (category == ModuleCategory.FUN && "Auto Jump and Run".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new AutoJumpRunModule(source));
            } else if (category == ModuleCategory.MISC && "Flag Detector".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new FlagDetectorModule(source));
            } else if (category == ModuleCategory.MISC && "Command Prefix".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new CommandPrefixModule(source));
            } else if (category == ModuleCategory.MISC && "Friend Finder".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new FriendFinderModule(source));
            } else if (category == ModuleCategory.MISC && "Friends".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new FriendsModule(source));
            } else if (category == ModuleCategory.MISC && "Debug".equals(entry[0])) {
                manager.register(new DebugModule(source));
            } else if (category == ModuleCategory.RENDER && "Block ESP".equals(entry[0])) {
                manager.register(new BlockEspModule(source));
            } else if (category == ModuleCategory.RENDER && "Chest ESP".equals(entry[0])) {
                manager.register(new ChestEspModule(source));
            } else if (category == ModuleCategory.RENDER && "Name Tags".equals(entry[0])) {
                manager.register(new NameTagsModule(source));
            } else if (category == ModuleCategory.RENDER && "Anti Invisibles".equals(entry[0])) {
                manager.register(new AntiInvisiblesModule(source));
            } else if (category == ModuleCategory.RENDER && "Notifications".equals(entry[0])) {
                manager.register(new NotificationsModule(source));
            } else if (category == ModuleCategory.RENDER && "Anti Debuff".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new AntiDebuffModule(source));
            } else if (category == ModuleCategory.RENDER && "Anti Blind".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new AntiBlindModule(source));
            } else if (category == ModuleCategory.RENDER && "Mod Overlay".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new ModOverlayModule(source));
            } else if (category == ModuleCategory.RENDER && "No Hurt Cam".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new NoHurtCamModule(source));
            } else if (category == ModuleCategory.RENDER && "Coordinates".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new CoordinatesModule(source));
            } else if (category == ModuleCategory.RENDER && "ArrayList".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new ArrayListModule(source));
            } else if (category == ModuleCategory.RENDER && "Keystrokes".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new KeystrokesModule(source));
            } else if (category == ModuleCategory.RENDER && "GUI".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new GuiModule(source));
            } else if (category == ModuleCategory.RENDER && "Chams".equals(entry[0])) {
                manager.register(new ChamsModule(source));
            } else if (category == ModuleCategory.RENDER && "Free Look".equals(entry[0])) {
                manager.register(new FreeLookModule(source));
            } else if (category == ModuleCategory.RENDER && "Player ESP".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new PlayerEspModule(source));
            } else if (category == ModuleCategory.RENDER && "ESP".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new PlayerEspModule("ESP", source));
            } else if (category == ModuleCategory.RENDER && "Item ESP".equals(entry[0])) {
                manager.register(new ItemEspModule(source));
            } else if (category == ModuleCategory.RENDER && "Trajectories".equals(entry[0])) {
                manager.register(new TrajectoriesModule(source));
            } else if (category == ModuleCategory.RENDER && "Crosshair".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new CrosshairModule(source));
            } else if (category == ModuleCategory.RENDER && "Keystrokes".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new KeystrokesModule(source));
            } else if (category == ModuleCategory.RENDER && "Ping".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new PingModule(source));
            } else if (category == ModuleCategory.PLAYER && "Auto Pot".equals(entry[0])) {
                manager.register(new AutoPotModule(source));
            } else if (category == ModuleCategory.PLAYER && "Auto Armor".equals(entry[0])) {
                manager.register(new AutoArmorModule(source));
            } else if (category == ModuleCategory.PLAYER && "Refill".equals(entry[0])) {
                manager.register(new RefillModule(source));
            } else if (category == ModuleCategory.PLAYER && "Chest Stealer".equals(entry[0])) {
                manager.register(new ChestStealerModule(source));
            } else if (category == ModuleCategory.PLAYER && "Auto Soup".equals(entry[0])) {
                manager.register(new AutoSoupModule(source));
            } else if (category == ModuleCategory.PLAYER && "Inventory Manager".equals(entry[0])) {
                manager.register(new InventoryManagerModule(source));
            } else if (category == ModuleCategory.PLAYER && "Auto Tool".equals(entry[0])) {
                manager.register(new AutoToolModule(source));
            } else if (category == ModuleCategory.UTILITY && "Panic Key".equals(entry[0]) && source == ModuleSource.CUSTOM) {
                manager.register(new PanicModule("Panic Key", ModuleCategory.UTILITY, source));
            } else if (category == ModuleCategory.MISC && "Panic".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new PanicModule(source));
            } else if (category == ModuleCategory.PLAYER && "No Screen Closing".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new NoScreenClosingModule(source));
            } else if (category == ModuleCategory.PLAYER && "No Fall".equals(entry[0]) && (source == ModuleSource.S || source == ModuleSource.A)) {
                manager.register(new NoFallModule(source));
            } else if (category == ModuleCategory.PLAYER && "Auto Extinguish".equals(entry[0]) && (source == ModuleSource.S || source == ModuleSource.A)) {
                manager.register(new AutoExtinguishModule(source));
            } else if (category == ModuleCategory.PLAYER && "Auto Eat".equals(entry[0]) && (source == ModuleSource.S || source == ModuleSource.A)) {
                manager.register(new AutoEatModule(source));
            } else if (category == ModuleCategory.PLAYER && "Auto Respawn".equals(entry[0]) && (source == ModuleSource.S || source == ModuleSource.A)) {
                manager.register(new AutoRespawnModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Null Move".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new NullMoveModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Safe Walk".equals(entry[0])) {
                manager.register(new SafeWalkModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Parkour".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new ParkourModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Fast Ladder".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new FastLadderModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Fast Stop".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new InstantStopModule("Fast Stop", source));
            } else if (category == ModuleCategory.MOVEMENT && "Sneak".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new SneakModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Instant Stop".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new InstantStopModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Auto Walk".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new AutoWalkModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Long Jump".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new LongJumpModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "High Jump".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new HighJumpModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Speed".equals(entry[0])) {
                manager.register(new SpeedModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Sprint".equals(entry[0])) {
                manager.register(new SprintModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Step".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new StepModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Auto Jump".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new AutoJumpModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Fast Accel".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new FastAccelModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Strafe".equals(entry[0])) {
                manager.register(new StrafeModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Jesus".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new JesusModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "No Web".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new NoWebModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "No Jump Delay".equals(entry[0])) {
                manager.register(new NoJumpDelayModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "Null Move".equals(entry[0])) {
                manager.register(new NullMoveModule(source));
            } else if (category == ModuleCategory.MOVEMENT && "No Slow".equals(entry[0])) {
                manager.register(new NoSlowModule(source));
            } else if (category == ModuleCategory.MOVEMENT
                    && ("Inv Walk".equals(entry[0]) || "GUI Move".equals(entry[0]))) {
                manager.register(new InvWalkModule(entry[0], source));
            } else if (category == ModuleCategory.WORLD && "Fast Mine".equals(entry[0]) && source == ModuleSource.S) {
                manager.register(new FastMineModule(source));
            } else if (category == ModuleCategory.PLAYER && "Fast Use".equals(entry[0]) && source == ModuleSource.A) {
                manager.register(new FastUseModule(source));
            } else {
                add(manager, category, entry[0], "Catalogue placeholder — not implemented", source);
            }
        }
    }

    private static void addAction(ModuleManager manager, ModuleCategory category, String name, ModuleSource source) {
        ClientModule module = new ClientModule(name, "Action module — functionality pending", category, source) { };
        module.setBindType(ModuleBindType.ACTION);
        manager.register(module);
    }

    private static void add(ModuleManager manager, ModuleCategory category, String name,
                            String description, ModuleSource source) {
        if (category == ModuleCategory.COMBAT && "Target Area".equals(name) && source == ModuleSource.A) {
            manager.register(new TargetAreaModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && ("Timer Range".equals(name) || "Timer Range V2".equals(name))) {
            manager.register(new TimerRangeModule(name, source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Knockback Displace".equals(name) && source == ModuleSource.S) {
            manager.register(new KnockbackDisplaceModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Lag Range".equals(name)) {
            manager.register(new LagRangeModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Aim Assist".equals(name) && source == ModuleSource.A) {
            manager.register(new AugustusAimAssistModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "AutoClicker".equals(name) && source == ModuleSource.A) {
            manager.register(new AugustusAutoClickerModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Hitboxes".equals(name) && source == ModuleSource.A) {
            manager.register(new AugustusHitboxModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Auto Block".equals(name) && source == ModuleSource.A) {
            manager.register(new AugustusAutoBlockModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Velocity".equals(name) && source == ModuleSource.A) {
            manager.register(new AugustusVelocityModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Backtrack".equals(name)) {
            manager.register(new BacktrackModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "No Hit Delay".equals(name)
                && (source == ModuleSource.S || source == ModuleSource.A)) {
            manager.register(new NoHitDelayModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Knockback Delay".equals(name) && source == ModuleSource.S) {
            manager.register(new KnockbackDelayModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Hit Select".equals(name) && source == ModuleSource.S) {
            manager.register(new HitSelectModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Criticals".equals(name)) {
            manager.register(new CriticalsModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Anti Fireball".equals(name) && source == ModuleSource.A) {
            manager.register(new AntiFireballModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "More KB".equals(name) && source == ModuleSource.A) {
            manager.register(new MoreKBModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Bow Aimbot".equals(name) && source == ModuleSource.A) {
            manager.register(new BowAimbotModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Anti Bot".equals(name) && source == ModuleSource.A) {
            manager.register(new AntiBotModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Teams".equals(name) && source == ModuleSource.A) {
            manager.register(new TeamsModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "AutoRod New".equals(name) && source == ModuleSource.CUSTOM) {
            manager.register(new AutoRodModule("AutoRod New", source)); return;
        }
        if (category == ModuleCategory.COMBAT && "AutoRod".equals(name)
                && (source == ModuleSource.S || source == ModuleSource.A)) {
            manager.register(new AutoRodModule(source)); return;
        }
        if (category == ModuleCategory.PLAYER && "Auto Ender Pearl".equals(name) && (source == ModuleSource.S || source == ModuleSource.A)) {
            manager.register(new AutoEnderPearlModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Auto Gapple".equals(name) && (source == ModuleSource.S || source == ModuleSource.A)) {
            manager.register(new AutoGappleModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "AutoHeal".equals(name) && (source == ModuleSource.S || source == ModuleSource.A)) {
            manager.register(new AutoHealModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Anti Fireball".equals(name) && source == ModuleSource.A) {
            manager.register(new AntiFireballModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Aim Assist".equals(name) && source == ModuleSource.S) {
            manager.register(new AimAssistModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Weapons".equals(name) && source == ModuleSource.S) {
            manager.register(new WeaponsModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Auto Weapon".equals(name) && source == ModuleSource.S) {
            manager.register(new AutoWeaponModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "AutoClicker".equals(name) && source == ModuleSource.S) {
            manager.register(new AutoClickerModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Hitboxes".equals(name) && source == ModuleSource.S) {
            manager.register(new HitboxesModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Velocity".equals(name) && source == ModuleSource.S) {
            manager.register(new VelocityModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Sprint Reset".equals(name) 
                && (source == ModuleSource.S || source == ModuleSource.A)) {
            manager.register(new SprintResetModule(source)); return;
        }
        if (category == ModuleCategory.COMBAT && "Auto Block".equals(name) && source == ModuleSource.S) {
            manager.register(new AutoBlockModule(source)); return;
        }
        manager.register(new ClientModule(name, description, category, source) { });
    }
}
