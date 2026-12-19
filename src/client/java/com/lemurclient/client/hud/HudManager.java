
package com.lemurclient.client.hud;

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
        for (HudElement element : ELEMENTS) {
            element.render(graphics, screenWidth, screenHeight);
        }
    }
}
