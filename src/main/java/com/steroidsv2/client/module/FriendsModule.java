package com.steroidsv2.client.module;

import com.steroidsv2.client.setting.BooleanSetting;
import com.steroidsv2.client.setting.StringSetting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class FriendsModule extends ClientModule {
    private final StringSetting names = addSetting(new StringSetting("Friend names", ""));
    private final BooleanSetting ignore = addSetting(new BooleanSetting("Ignore friends", true));

    public FriendsModule(ModuleSource source) {
        super("Friends", "Maintains a friend list and filters friends from targeting modules.",
                ModuleCategory.MISC, source);
    }

    @Override public void onEnable() {
        TargetFilters.friends = parseNames();
        TargetFilters.ignoreFriends = ignore.getValue();
        MinecraftForge.EVENT_BUS.register(this);
    }
    @Override public void onDisable() {
        MinecraftForge.EVENT_BUS.unregister(this);
        TargetFilters.ignoreFriends = false;
        TargetFilters.friends = Collections.emptySet();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        TargetFilters.ignoreFriends = ignore.getValue();
        TargetFilters.friends = parseNames();
    }

    private Set<String> parseNames() {
        Set<String> result = new HashSet<String>();
        String value = names.getValue();
        if (value != null) {
            for (String name : value.split(",")) {
                String normalized = name.trim().toLowerCase(java.util.Locale.ROOT);
                if (!normalized.isEmpty()) result.add(normalized);
            }
        }
        return Collections.unmodifiableSet(result);
    }
}
