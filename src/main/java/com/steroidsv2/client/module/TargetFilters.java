package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Collections;
import java.util.Set;

public final class TargetFilters {
    public static boolean ignoreBots;
    public static boolean ignoreTeams;
    public static boolean ignoreInvisible;
    public static boolean ignoreFriends;
    public static volatile Set<String> friends = Collections.emptySet();
    public static boolean isFriend(String name) {
        return ignoreFriends && name != null && friends.contains(name.toLowerCase(java.util.Locale.ROOT));
    }

    public static boolean isTeammate(EntityPlayer target) {
        Minecraft mc = Minecraft.getMinecraft();
        return ignoreTeams && mc.thePlayer != null && target != null
                && target != mc.thePlayer && mc.thePlayer.isOnSameTeam(target);
    }

    public static boolean isBot(EntityPlayer target) {
        Minecraft mc = Minecraft.getMinecraft();
        return ignoreBots && target != null && (mc.getNetHandler() == null
                || mc.getNetHandler().getPlayerInfo(target.getUniqueID()) == null);
    }

    private TargetFilters() { }
}
