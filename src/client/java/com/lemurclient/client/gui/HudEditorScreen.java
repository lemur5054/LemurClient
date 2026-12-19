
package com.lemurclient.client.gui;

import com.lemurclient.client.hud.HudAnchor;
import com.lemurclient.client.hud.HudElement;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.module.ClientModule;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public class HudEditorScreen extends Screen {

    private static final int ELEMENT_GAP = 5;
    private static final int SCREEN_MARGIN = 5;

    private final ClientModule targetModule;

    private HudElement selectedElement;
    private boolean dragging;

    private double grabOffsetX;
    private double grabOffsetY;

    private Map<HudElement, Placement> fixedPlacements = new IdentityHashMap<>();

    private record Placement(int x, int y, int width, int height) {
    }

    public HudEditorScreen() {
        this(null);
    }

    public HudEditorScreen(ClientModule targetModule) {
        super(Component.literal("Lemur Client HUD Editor"));
        this.targetModule = targetModule;
    }

    private boolean isVisible(HudElement element) {
        return element.getModule().isEnabled()
                && (targetModule == null
                || element.getModule() == targetModule);
    }

    private boolean overlaps(Placement candidate, List<Placement> placed) {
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

    private boolean isInsideScreen(Placement placement) {
        return placement.x() >= SCREEN_MARGIN
                && placement.y() >= SCREEN_MARGIN
                && placement.x() + placement.width() <= width - SCREEN_MARGIN
                && placement.y() + placement.height() <= height - SCREEN_MARGIN;
    }

    private int clampX(int x, int elementWidth) {
        int maxX = Math.max(
                SCREEN_MARGIN,
                width - SCREEN_MARGIN - elementWidth
        );

        return Math.max(SCREEN_MARGIN, Math.min(maxX, x));
    }

    private int clampY(int y, int elementHeight) {
        int maxY = Math.max(
                SCREEN_MARGIN,
                height - SCREEN_MARGIN - elementHeight
        );

        return Math.max(SCREEN_MARGIN, Math.min(maxY, y));
    }

    private Placement findFreePosition(
            HudElement element,
            List<Placement> placed
    ) {
        int elementWidth = Math.max(1, element.getScaledWidth());
        int elementHeight = Math.max(1, element.getScaledHeight());

        int preferredX = clampX(element.getRenderX(width), elementWidth);
        int preferredY = clampY(element.getRenderY(height), elementHeight);

        Placement preferred = new Placement(
                preferredX,
                preferredY,
                elementWidth,
                elementHeight
        );

        if (isInsideScreen(preferred) && !overlaps(preferred, placed)) {
            return preferred;
        }

        int maxRadius = width + height;

        for (int radius = 8; radius <= maxRadius; radius += 8) {
            for (int offsetX = -radius; offsetX <= radius; offsetX += 8) {
                int offsetY = radius - Math.abs(offsetX);

                Placement candidate = new Placement(
                        preferredX + offsetX,
                        preferredY + offsetY,
                        elementWidth,
                        elementHeight
                );

                if (isInsideScreen(candidate) && !overlaps(candidate, placed)) {
                    return candidate;
                }

                if (offsetY != 0) {
                    candidate = new Placement(
                            preferredX + offsetX,
                            preferredY - offsetY,
                            elementWidth,
                            elementHeight
                    );

                    if (isInsideScreen(candidate) && !overlaps(candidate, placed)) {
                        return candidate;
                    }
                }
            }
        }

        return preferred;
    }

    private Map<HudElement, Placement> calculateLayout() {
        Map<HudElement, Placement> positions = new IdentityHashMap<>();
        List<Placement> placed = new ArrayList<>();

        for (HudElement element : HudManager.getElements()) {
            if (!isVisible(element)) {
                continue;
            }

            Placement position = findFreePosition(element, placed);

            positions.put(element, position);
            placed.add(position);
        }

        return positions;
    }

    private void moveSelectedToMouse(double mouseX, double mouseY) {
        if (selectedElement == null) {
            return;
        }

        int elementWidth = selectedElement.getScaledWidth();
        int elementHeight = selectedElement.getScaledHeight();

        int x = (int) Math.round(mouseX - grabOffsetX);
        int y = (int) Math.round(mouseY - grabOffsetY);

        x = clampX(x, elementWidth);
        y = clampY(y, elementHeight);

        selectedElement.getConfig().setAnchor(HudAnchor.TOP_LEFT);
        selectedElement.getConfig().setOffsetX(x);
        selectedElement.getConfig().setOffsetY(y);
    }

    private Placement findNearestAvailablePosition(
            int desiredX,
            int desiredY,
            HudElement element,
            List<Placement> fixed
    ) {
        int elementWidth = Math.max(1, element.getScaledWidth());
        int elementHeight = Math.max(1, element.getScaledHeight());

        desiredX = clampX(desiredX, elementWidth);
        desiredY = clampY(desiredY, elementHeight);

        int maxX = clampX(width, elementWidth);
        int maxY = clampY(height, elementHeight);

        TreeSet<Integer> xPositions = new TreeSet<>();
        TreeSet<Integer> yPositions = new TreeSet<>();

        xPositions.add(SCREEN_MARGIN);
        xPositions.add(maxX);
        xPositions.add(desiredX);

        yPositions.add(SCREEN_MARGIN);
        yPositions.add(maxY);
        yPositions.add(desiredY);

        for (Placement obstacle : fixed) {
            xPositions.add(clampX(
                    obstacle.x() - elementWidth - ELEMENT_GAP,
                    elementWidth
            ));

            xPositions.add(clampX(
                    obstacle.x() + obstacle.width() + ELEMENT_GAP,
                    elementWidth
            ));

            yPositions.add(clampY(
                    obstacle.y() - elementHeight - ELEMENT_GAP,
                    elementHeight
            ));

            yPositions.add(clampY(
                    obstacle.y() + obstacle.height() + ELEMENT_GAP,
                    elementHeight
            ));
        }

        Placement best = null;
        long bestDistance = Long.MAX_VALUE;

        for (int x : xPositions) {
            for (int y : yPositions) {
                Placement candidate = new Placement(
                        x,
                        y,
                        elementWidth,
                        elementHeight
                );

                if (!isInsideScreen(candidate) || overlaps(candidate, fixed)) {
                    continue;
                }

                long dx = (long) x - desiredX;
                long dy = (long) y - desiredY;
                long distance = dx * dx + dy * dy;

                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = candidate;
                }
            }
        }

        if (best != null) {
            return best;
        }

        return new Placement(
                desiredX,
                desiredY,
                elementWidth,
                elementHeight
        );
    }

    private List<Placement> getFixedPlacements() {
        return new ArrayList<>(fixedPlacements.values());
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        graphics.fill(0, 0, width, height, 0x30000000);

        Map<HudElement, Placement> positions;

        if (dragging && selectedElement != null) {
            positions = new IdentityHashMap<>(fixedPlacements);

            positions.put(
                    selectedElement,
                    new Placement(
                            selectedElement.getRenderX(width),
                            selectedElement.getRenderY(height),
                            selectedElement.getScaledWidth(),
                            selectedElement.getScaledHeight()
                    )
            );
        } else {
            positions = calculateLayout();
        }

        for (HudElement element : HudManager.getElements()) {
            if (!isVisible(element)) {
                continue;
            }

            Placement position = positions.get(element);

            if (position != null) {
                element.renderAt(graphics, position.x(), position.y());
            }
        }

        if (selectedElement != null && isVisible(selectedElement)) {
            Placement position = positions.get(selectedElement);

            if (position != null) {
                int x = position.x();
                int y = position.y();
                int w = position.width();
                int h = position.height();

                graphics.fill(x - 1, y - 1, x + w + 1, y, 0xFFFFFFFF);
                graphics.fill(x - 1, y + h, x + w + 1, y + h + 1, 0xFFFFFFFF);
                graphics.fill(x - 1, y, x, y + h, 0xFFFFFFFF);
                graphics.fill(x + w, y, x + w + 1, y + h, 0xFFFFFFFF);
            }
        }

        graphics.drawCenteredString(
                font,
                targetModule == null
                        ? "HUD EDITOR - Drag elements to move them"
                        : targetModule.getName() + " - Drag to move",
                width / 2,
                12,
                0xFFFFFFFF
        );

        graphics.drawCenteredString(
                font,
                "Press ESC to close",
                width / 2,
                height - 20,
                0xFFAAAAAA
        );

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
        if (click.button() == 0) {
            double mouseX = click.x();
            double mouseY = click.y();

            Map<HudElement, Placement> positions = calculateLayout();

            for (int i = HudManager.getElements().size() - 1; i >= 0; i--) {
                HudElement element = HudManager.getElements().get(i);

                if (!isVisible(element)) {
                    continue;
                }

                Placement position = positions.get(element);

                if (position == null) {
                    continue;
                }

                int x = position.x();
                int y = position.y();
                int w = position.width();
                int h = position.height();

                if (mouseX >= x && mouseX <= x + w
                        && mouseY >= y && mouseY <= y + h) {

                    selectedElement = element;

                    grabOffsetX = mouseX - x;
                    grabOffsetY = mouseY - y;

                    element.getConfig().setAnchor(HudAnchor.TOP_LEFT);
                    element.getConfig().setOffsetX(x);
                    element.getConfig().setOffsetY(y);

                    fixedPlacements = new IdentityHashMap<>();

                    for (Map.Entry<HudElement, Placement> entry : positions.entrySet()) {
                        if (entry.getKey() != selectedElement) {
                            fixedPlacements.put(entry.getKey(), entry.getValue());
                        }
                    }

                    dragging = true;

                    return true;
                }
            }

            selectedElement = null;
            fixedPlacements.clear();
        }

        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(
            MouseButtonEvent click,
            double dragX,
            double dragY
    ) {
        if (dragging && selectedElement != null) {
            moveSelectedToMouse(click.x(), click.y());
            return true;
        }

        return super.mouseDragged(click, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        if (click.button() == 0 && dragging && selectedElement != null) {
            moveSelectedToMouse(click.x(), click.y());

            Placement snapped = findNearestAvailablePosition(
                    selectedElement.getRenderX(width),
                    selectedElement.getRenderY(height),
                    selectedElement,
                    getFixedPlacements()
            );

            selectedElement.getConfig().setAnchor(HudAnchor.TOP_LEFT);
            selectedElement.getConfig().setOffsetX(snapped.x());
            selectedElement.getConfig().setOffsetY(snapped.y());

            dragging = false;
            fixedPlacements.clear();

            return true;
        }

        dragging = false;

        return super.mouseReleased(click);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
