package com.steroidsv2.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class TargetFilters {
    public static boolean ignoreBots;
    public static boolean ignoreTeams;
    public static boolean ignoreInvisible;
    public static volatile boolean ignoreFriends;
    public static volatile Set<String> friends = Collections.emptySet();

    private static final Set<Object> botOwners = Collections.newSetFromMap(
            new IdentityHashMap<Object, Boolean>());
    private static final Set<Object> teamOwners = Collections.newSetFromMap(
            new IdentityHashMap<Object, Boolean>());
    private static final Set<Object> invisibleOwners = Collections.newSetFromMap(
            new IdentityHashMap<Object, Boolean>());
    private static final Set<Object> friendFilterOwners = Collections.newSetFromMap(
            new IdentityHashMap<Object, Boolean>());
    private static final Set<Object> friendIgnoreOwners = Collections.newSetFromMap(
            new IdentityHashMap<Object, Boolean>());
    private static final Map<Object, Set<String>> friendLists =
            new IdentityHashMap<Object, Set<String>>();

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

    public static synchronized void setFriendFilter(Object owner, Set<String> names,
            boolean active, boolean ignore) {
        if (owner == null) return;
        if (active) {
            friendLists.put(owner, names == null ? Collections.<String>emptySet()
                    : new HashSet<String>(names));
            friendFilterOwners.add(owner);
            if (ignore) friendIgnoreOwners.add(owner); else friendIgnoreOwners.remove(owner);
        } else {
            friendLists.remove(owner);
            friendFilterOwners.remove(owner);
            friendIgnoreOwners.remove(owner);
        }
        refreshFriends();
    }

    private static void refreshFriends() {
        Set<String> merged = new HashSet<String>();
        for (Set<String> list : friendLists.values()) merged.addAll(list);
        friends = Collections.unmodifiableSet(merged);
        ignoreFriends = !friendIgnoreOwners.isEmpty();
    }

    private static void updateOwner(Set<Object> owners, Object owner, boolean enabled) {
        if (owner == null) return;
        if (enabled) owners.add(owner); else owners.remove(owner);
    }

    public static boolean isFriend(String name) {
        return ignoreFriends && name != null
                && friends.contains(name.toLowerCase(java.util.Locale.ROOT));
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
