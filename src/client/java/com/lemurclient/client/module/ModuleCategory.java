package com.lemurclient.client.module;

public enum ModuleCategory {
    HUD("HUD"),
    OVERLAYS("Overlays"),
    UTILITY("Utility"),
    PLAYER("Player");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}