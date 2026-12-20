package com.steroidsv2.client.module;

public final class ModuleCatalogue {

    private ModuleCatalogue() { }

    public static void register(ModuleManager manager) {

        // COMBAT
        add(manager, ModuleCategory.COMBAT, "Aim Assist", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Aim Assist", "Awaiting Augustus reference", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "AutoClicker", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "AutoClicker", "Awaiting Augustus reference", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Hit Select", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Backtrack", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Backtrack", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Knockback Delay", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Lag Range", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Lag Range", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Reach", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Timer Range", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Timer Range", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Timer Range V2", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Weapons", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Auto Block", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Criticals", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Criticals", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Hitboxes", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Hitboxes", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Knockback Displace", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Piercing", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Sprint Reset", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Sprint Reset", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Velocity", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "Velocity", "Awaiting Augustus reference", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "AutoRod", "Catalogue placeholder", ModuleSource.S);
        add(manager, ModuleCategory.COMBAT, "AutoRod", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Auto Gapple", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Bow Aimbot", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Anti Fireball", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "More KB", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Target Area", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "TP Aura", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Anti Bot", "Catalogue placeholder", ModuleSource.A);
        add(manager, ModuleCategory.COMBAT, "Teams", "Catalogue placeholder", ModuleSource.A);

        addAction(manager, ModuleCategory.COMBAT, "RodMacro", ModuleSource.CUSTOM);
        add(manager, ModuleCategory.COMBAT, "AutoRod New", "Catalogue placeholder", ModuleSource.CUSTOM);

        // MOVEMENT
        String[][] movement = {
            {"Keep Sprint", "S"}, {"Keep Sprint", "A"}, {"Keep Sprint", "V"},
            {"Inv Walk", "S"}, {"GUI Move", "A"},
            {"No Jump Delay", "S"}, {"No Jump Delay", "A"},
            {"Null Move", "S"}, {"Sprint", "S"}, {"Sprint", "A"},
            {"Instant Stop", "S"}, {"No Slow", "S"}, {"No Slow", "A"},
            {"Safe Walk", "S"}, {"Safe Walk", "A"},
            {"Strafe", "S"}, {"Strafe", "A"}, {"Fast Accel", "S"},
            {"Sneak", "A"}, {"Speed", "S"}, {"Speed", "A"},
            {"Step", "A"}, {"No Web", "A"}, {"Fast Ladder", "A"},
            {"Auto Walk", "A"}, {"Long Jump", "A"}, {"High Jump", "A"},
            {"Jesus", "A"}, {"Parkour", "A"}
        };
        addPairs(manager, ModuleCategory.MOVEMENT, movement);

        // RENDER
        String[][] render = {
            {"Chams","S"}, {"Chams","A"},
            {"Free Look","S"}, {"Free Look","A"},
            {"Mod Overlay","S"}, {"No Hurt Cam","S"},
            {"Player ESP","S"}, {"Trajectories","S"}, {"Trajectories","A"},
            {"Block ESP","S"}, {"Block ESP","A"},
            {"Chest ESP","S"}, {"GUI","S"},
            {"Item ESP","S"}, {"Item ESP","A"},
            {"Name Tags","S"}, {"Name Tags","A"},
            {"Notifications","S"}, {"Notifications","A"},
            {"FullBright","A"},
            {"Crosshair","A"}, {"Keystrokes","A"},
            {"Coordinates","A"}, {"ArrayList","A"},
            {"Scoreboard","A"}, {"Tab List","A"},
            {"Ambiance","A"}, {"Anti Blind","A"},
            {"Anti Debuff","S"}, {"Indicators","S"}
        };
        addPairs(manager, ModuleCategory.RENDER, render);

        // WORLD
        String[][] world = {
            {"Fast Place","S"}, {"Fast Place","A"},
            {"Fast Mine","S"}, {"Bridge Assist","S"},
            {"Clutch","S"}, {"No Place Delay","A"},
            {"No Mining Trace","A"}, {"Scaffold","A"},
            {"Ghost Hand","S"}
        };
        addPairs(manager, ModuleCategory.WORLD, world);

        addAction(manager, ModuleCategory.WORLD, "SilentLava", ModuleSource.CUSTOM);
        addAction(manager, ModuleCategory.WORLD, "Placer", ModuleSource.CUSTOM);

        // PLAYER
        String[][] player = {
            {"Auto Eat","A"}, {"Auto Ender Pearl","A"},
            {"Auto Respawn","A"}, {"Refill","S"}, {"Refill","A"},
            {"Inventory Manager","S"}, {"Inventory Manager","A"},
            {"Auto Tool","S"}, {"Auto Tool","A"},
            {"Fast Use","A"}, {"No Screen Closing","A"},
            {"Auto Armor","A"}, {"Auto Soup","S"}, {"Auto Soup","A"},
            {"Auto Pot","S"}, {"Auto Pot","A"},
            {"Chest Stealer","S"}, {"Chest Stealer","A"}
        };
        addPairs(manager, ModuleCategory.PLAYER, player);

        addAction(manager, ModuleCategory.PLAYER, "Silent Boots", ModuleSource.CUSTOM);

        // MISC
        String[][] misc = {
            {"Friends","S"}, {"Ping","A"},
            {"Command Prefix","A"}, {"Debug","S"},
            {"Debug","A"}, {"Client Settings","A"},
            {"Panic","A"}, {"Flag Detector","A"},
            {"Friend Finder","A"}
        };
        addPairs(manager, ModuleCategory.MISC, misc);

        // FUN
        String[][] fun = {
            {"Kill Effects","A"}, {"Kill Message","A"},
            {"Shuffle Mode","A"}, {"Auto Jump and Run","A"},
            {"Murderer Finder","A"}
        };
        addPairs(manager, ModuleCategory.FUN, fun);

        // UTILITY
        String[][] utility = {
            {"Alt Manager","CUSTOM"}, {"Config Manager","CUSTOM"},
            {"Profiles","CUSTOM"}, {"Keybind Manager","CUSTOM"},
            {"Module Settings","CUSTOM"}, {"GUI Settings","CUSTOM"},
            {"Theme / Colors","CUSTOM"}, {"Search Modules","CUSTOM"},
            {"Save / Load Settings","CUSTOM"}, {"Friends Manager","CUSTOM"},
            {"Notifications Settings","CUSTOM"}, {"Account Settings","CUSTOM"},
            {"Panic Key","CUSTOM"}
        };
        addPairs(manager, ModuleCategory.UTILITY, utility);
    }

    private static void addPairs(
            ModuleManager manager,
            ModuleCategory category,
            String[][] entries
    ) {
        for (String[] entry : entries) {
            ModuleSource source = "CUSTOM".equals(entry[1])
                    ? ModuleSource.CUSTOM
                    : ModuleSource.valueOf(entry[1]);

            // Register the real FullBright instead of an empty placeholder.
            if (category == ModuleCategory.RENDER
                    && "FullBright".equals(entry[0])
                    && source == ModuleSource.A) {
                manager.register(new FullBrightModule());
                continue;
            }

            add(manager, category, entry[0],
                    "Catalogue placeholder — not implemented", source);
        }
    }

    private static void addAction(
            ModuleManager manager,
            ModuleCategory category,
            String name,
            ModuleSource source
    ) {
        ClientModule module = new ClientModule(
                name,
                "Action module — functionality pending",
                category,
                source
        ) { };

        module.setBindType(ModuleBindType.ACTION);
        manager.register(module);
    }

    private static void add(
            ModuleManager manager,
            ModuleCategory category,
            String name,
            String description,
            ModuleSource source
    ) {
        // Slinky reference is being ported first. Do not label the S
        // implementation as an Augustus implementation.
        if (category == ModuleCategory.COMBAT
                && "Aim Assist".equals(name)
                && source == ModuleSource.S) {
            manager.register(new AimAssistModule(source));
            return;
        }

        if (category == ModuleCategory.COMBAT
                && "AutoClicker".equals(name)
                && source == ModuleSource.S) {
            manager.register(new AutoClickerModule(source));
            return;
        }

        if (category == ModuleCategory.COMBAT
                && "Hitboxes".equals(name)
                && source == ModuleSource.S) {
            manager.register(new HitboxesModule(source));
            return;
        }

        if (category == ModuleCategory.COMBAT
                && "Velocity".equals(name)
                && source == ModuleSource.S) {
            manager.register(new VelocityModule(source));
            return;
        }

        if (category == ModuleCategory.COMBAT
                && "Sprint Reset".equals(name)
                && source == ModuleSource.S) {
            manager.register(new SprintResetModule(source));
            return;
        }

        if (category == ModuleCategory.COMBAT
                && "Auto Block".equals(name)
                && source == ModuleSource.S) {
            manager.register(new AutoBlockModule(source));
            return;
        }

        ClientModule module =
                new ClientModule(name, description, category, source) { };

        manager.register(module);
    }
}
