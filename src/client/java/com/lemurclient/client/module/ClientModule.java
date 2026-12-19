
package com.lemurclient.client.module;

public class ClientModule {

    private final String name;
    private final String description;
    private final ModuleCategory category;

    private boolean enabled = false;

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

    public void setEnabled(boolean enabled) {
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
        setEnabled(!enabled);
    }

    /**
     * Called when this module is enabled.
     * Override this in individual modules.
     */
    protected void onEnable() {
    }

    /**
     * Called when this module is disabled.
     * Override this in individual modules.
     */
    protected void onDisable() {
    }
}
