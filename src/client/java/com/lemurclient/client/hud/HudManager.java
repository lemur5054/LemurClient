
package com.lemurclient.client.hud;

import com.lemurclient.client.gui.HudEditorScreen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HudManager {

    private static final List<HudElement> ELEMENTS = new ArrayList<>();
    private static final int ELEMENT_GAP = 4;
    private static final int SEARCH_STEP = 8;
    private static final int SCREEN_MARGIN = 5;
    private static final int BOTTOM_MARGIN = 0;

    private record Placement(int x, int y, int width, int height) {}

    private HudManager() {}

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

    private static boolean overlaps(Placement candidate, List<Placement> placed) {
        for (Placement existing : placed) {
            boolean separated =
                    candidate.x() + candidate.width() + ELEMENT_GAP <= existing.x()
                            || existing.x() + existing.width() + ELEMENT_GAP <= candidate.x()
                            || candidate.y() + candidate.height() + ELEMENT_GAP <= existing.y()
                            || existing.y() + existing.height() + ELEMENT_GAP <= candidate.y();

            if (!separated) {
                return true;
            }
        }

        return false;
    }

    private static boolean isInsideScreen(
            int x,
            int y,
            int elementWidth,
            int elementHeight,
            int screenWidth,
            int screenHeight
    ) {
        return x >= SCREEN_MARGIN
                && y >= SCREEN_MARGIN
                && x + elementWidth <= screenWidth - SCREEN_MARGIN
                && y + elementHeight <= screenHeight - BOTTOM_MARGIN;
    }

    private static Placement findPosition(
            HudElement element,
            int screenWidth,
            int screenHeight,
            List<Placement> placed
    ) {
        int elementWidth = Math.max(1, element.getScaledWidth());
        int elementHeight = Math.max(1, element.getScaledHeight());

        int maxX = Math.max(SCREEN_MARGIN, screenWidth - SCREEN_MARGIN - elementWidth);
        int maxY = Math.max(BOTTOM_MARGIN, screenHeight - BOTTOM_MARGIN - elementHeight);

        int preferredX = Math.max(SCREEN_MARGIN,
                Math.min(maxX, element.getRenderX(screenWidth)));

        int preferredY = Math.max(SCREEN_MARGIN,
                Math.min(maxY, element.getRenderY(screenHeight)));

        Placement preferred = new Placement(
                preferredX,
                preferredY,
                elementWidth,
                elementHeight
        );

        if (isInsideScreen(
                preferredX,
                preferredY,
                elementWidth,
                elementHeight,
                screenWidth,
                screenHeight
        ) && !overlaps(preferred, placed)) {
            return preferred;
        }

        int maxRadius = screenWidth + screenHeight;

        for (int radius = SEARCH_STEP; radius <= maxRadius; radius += SEARCH_STEP) {
            for (int offsetX = -radius; offsetX <= radius; offsetX += SEARCH_STEP) {
                int offsetY = radius - Math.abs(offsetX);

                Placement candidate = new Placement(
                        preferredX + offsetX,
                        preferredY + offsetY,
                        elementWidth,
                        elementHeight
                );

                if (isInsideScreen(
                        candidate.x(),
                        candidate.y(),
                        elementWidth,
                        elementHeight,
                        screenWidth,
                        screenHeight
                ) && !overlaps(candidate, placed)) {
                    return candidate;
                }

                if (offsetY != 0) {
                    candidate = new Placement(
                            preferredX + offsetX,
                            preferredY - offsetY,
                            elementWidth,
                            elementHeight
                    );

                    if (isInsideScreen(
                            candidate.x(),
                            candidate.y(),
                            elementWidth,
                            elementHeight,
                            screenWidth,
                            screenHeight
                    ) && !overlaps(candidate, placed)) {
                        return candidate;
                    }
                }
            }
        }

        return preferred;
    }

    public static void renderAll(
            GuiGraphics graphics,
            int screenWidth,
            int screenHeight
    ) {
        if (Minecraft.getInstance().screen instanceof HudEditorScreen) {
            return;
        }

        List<Placement> placed = new ArrayList<>();

        for (HudElement element : ELEMENTS) {
            if (!element.getModule().isEnabled()) {
                continue;
            }

            Placement position = findPosition(
                    element,
                    screenWidth,
                    screenHeight,
                    placed
            );

            element.renderAt(graphics, position.x(), position.y());
            placed.add(position);
        }
    }
}
