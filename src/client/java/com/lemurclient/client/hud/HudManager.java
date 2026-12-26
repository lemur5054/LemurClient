
package com.lemurclient.client.hud;

import com.lemurclient.client.gui.HudEditorScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HudManager {

    private static final List<HudElement> ELEMENTS = new ArrayList<>();

    private HudManager() {
    }

    public static void register(HudElement element) {
        if (element == null) {
            throw new IllegalArgumentException("HUD element cannot be null");
        }

        if (ELEMENTS.stream().anyMatch(existing ->
                existing.getModule() == element.getModule())) {
            throw new IllegalArgumentException("HUD element already registered");
        }

        ELEMENTS.add(element);
    }

    public static List<HudElement> getElements() {
        return Collections.unmodifiableList(ELEMENTS);
    }

    public static void renderAll(
            GuiGraphics graphics,
            int screenWidth,
            int screenHeight
    ) {
        if (Minecraft.getInstance().screen instanceof HudEditorScreen) {
            return;
        }

        for (HudElement element : ELEMENTS) {
            if (!element.getModule().isEnabled()) {
                continue;
            }

            element.renderAt(
                    graphics,
                    element.getRenderX(screenWidth),
                    element.getRenderY(screenHeight)
            );
        }
    }
}
