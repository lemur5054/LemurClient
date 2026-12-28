
package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class CoordinatesModule extends ClientModule {

    private boolean showX = true;
    private boolean showY = true;
    private boolean showZ = true;

    public CoordinatesModule() {
        super(
                "Coordinates",
                "Display your X, Y and Z coordinates",
                ModuleCategory.HUD
        );
    }

    public boolean isShowX() {
        return showX;
    }

    public void setShowX(boolean showX) {
        this.showX = showX;
    }

    public boolean isShowY() {
        return showY;
    }

    public void setShowY(boolean showY) {
        this.showY = showY;
    }

    public boolean isShowZ() {
        return showZ;
    }

    public void setShowZ(boolean showZ) {
        this.showZ = showZ;
    }

    public void resetOptions() {
        showX = true;
        showY = true;
        showZ = true;
    }
}
