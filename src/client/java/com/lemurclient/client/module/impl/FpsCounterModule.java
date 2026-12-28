package com.lemurclient.client.module.impl;

import com.lemurclient.client.module.ClientModule;
import com.lemurclient.client.module.ModuleCategory;

public class FpsCounterModule extends ClientModule {

    private boolean showAverageFps = false;
    private boolean showOnePercentLow = false;
    private boolean showHalfPercentLow = false;

    public FpsCounterModule() {
        super(
                "FPS Counter",
                "Show FPS stats",
                ModuleCategory.HUD
        );
    }

    public boolean isShowAverageFps() {
        return showAverageFps;
    }

    public void setShowAverageFps(boolean showAverageFps) {
        this.showAverageFps = showAverageFps;
    }

    public boolean isShowOnePercentLow() {
        return showOnePercentLow;
    }

    public void setShowOnePercentLow(boolean showOnePercentLow) {
        this.showOnePercentLow = showOnePercentLow;
    }

    public boolean isShowHalfPercentLow() {
        return showHalfPercentLow;
    }

    public void setShowHalfPercentLow(boolean showHalfPercentLow) {
        this.showHalfPercentLow = showHalfPercentLow;
    }

    public void resetOptions() {
        showAverageFps = false;
        showOnePercentLow = false;
        showHalfPercentLow = false;
    }
}