package com.steroidsv2.client;

import com.steroidsv2.client.core.ClientCore;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = SteroidsV2.MOD_ID, name = SteroidsV2.NAME, version = SteroidsV2.VERSION,
     acceptedMinecraftVersions = "[1.8.9]", clientSideOnly = true)
public final class SteroidsV2 {
    public static final String MOD_ID = "steroidsv2";
    public static final String NAME = "SteroidsV2";
    public static final String VERSION = "0.1.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ClientCore.get().setConfigDirectory(event.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientCore.get().initialize();
    }
}
