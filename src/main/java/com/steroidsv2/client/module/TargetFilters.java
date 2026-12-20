package com.steroidsv2.client.module;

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
    private TargetFilters() { }
}
