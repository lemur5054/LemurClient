package com.lemurclient.client.module;

public class ClientModule {

    private final String name;
    private final String description;
    private final ModuleCategory category;

    private boolean enabled = false;
    private boolean toggleable = true;

    public ClientModule(
            String name,
            String description,
            ModuleCategory category
    ) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ModuleCategory getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isToggleable() {
        return toggleable;
    }

    protected void setToggleable(boolean toggleable) {
        this.toggleable = toggleable;

        if (!toggleable) {
            setEnabled(false);
        }
    }

    public void setEnabled(boolean enabled) {
        if (!toggleable && enabled) {
            return;
        }

        if (this.enabled == enabled) {
            return;
        }

        this.enabled = enabled;

        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        if (!toggleable) {
            return;
        }

        setEnabled(!enabled);
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }
}