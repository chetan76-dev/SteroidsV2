package com.steroidsv2.client.module;

public enum ModuleCategory {
    COMBAT("Combat"), MOVEMENT("Movement"), RENDER("Render"), WORLD("World"),
    PLAYER("Player"), MISC("Misc"), FUN("Fun"), UTILITY("Utility");

    private final String displayName;
    ModuleCategory(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
