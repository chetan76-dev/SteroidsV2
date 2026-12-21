package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Collections;
import java.util.Set;
import java.util.IdentityHashMap;

public final class TargetFilters {
    public static boolean ignoreBots;
    public static boolean ignoreTeams;
    public static boolean ignoreInvisible;
    public static boolean ignoreFriends;
    public static volatile Set<String> friends = Collections.emptySet();
    private static final Set<Object> botOwners = Collections.newSetFromMap(
            new IdentityHashMap<Object, Boolean>());
    private static final Set<Object> teamOwners = Collections.newSetFromMap(
            new IdentityHashMap<Object, Boolean>());
    private static final Set<Object> invisibleOwners = Collections.newSetFromMap(
            new IdentityHashMap<Object, Boolean>());

    public static synchronized void setBotFilter(Object owner, boolean enabled) {
        updateOwner(botOwners, owner, enabled);
        ignoreBots = !botOwners.isEmpty();
    }

    public static synchronized void setTeamFilter(Object owner, boolean enabled) {
        updateOwner(teamOwners, owner, enabled);
        ignoreTeams = !teamOwners.isEmpty();
    }

    public static synchronized void setInvisibleFilter(Object owner, boolean enabled) {
        updateOwner(invisibleOwners, owner, enabled);
        ignoreInvisible = !invisibleOwners.isEmpty();
    }

    private static void updateOwner(Set<Object> owners, Object owner, boolean enabled) {
        if (owner == null) return;
        if (enabled) owners.add(owner); else owners.remove(owner);
    }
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
