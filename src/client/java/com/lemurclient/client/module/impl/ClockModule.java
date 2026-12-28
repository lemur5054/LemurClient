
package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class ClockModule extends ClientModule {

    private boolean showRealTime = true;
    private boolean showMinecraftTime = true;
    private boolean showVillagerStatus = true;
    private boolean use24HourTime = true;

    public ClockModule() {
        super(
                "Clock",
                "Display real-world time, Minecraft time and villager activity",
                ModuleCategory.HUD
        );
    }

    public boolean isShowRealTime() {
        return showRealTime;
    }

    public void setShowRealTime(boolean showRealTime) {
        this.showRealTime = showRealTime;
    }

    public boolean isShowMinecraftTime() {
        return showMinecraftTime;
    }

    public void setShowMinecraftTime(boolean showMinecraftTime) {
        this.showMinecraftTime = showMinecraftTime;
    }

    public boolean isShowVillagerStatus() {
        return showVillagerStatus;
    }

    public void setShowVillagerStatus(boolean showVillagerStatus) {
        this.showVillagerStatus = showVillagerStatus;
    }

    public boolean isUse24HourTime() {
        return use24HourTime;
    }

    public void setUse24HourTime(boolean use24HourTime) {
        this.use24HourTime = use24HourTime;
    }
}
